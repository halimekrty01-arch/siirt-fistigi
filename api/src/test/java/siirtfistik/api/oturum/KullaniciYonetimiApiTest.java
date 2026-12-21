package siirtfistik.api.oturum;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Kullanıcı yönetimi, parola değiştirme, giriş denemesi sınırı ve kalıcı
 * İşlem Günlüğü süzgeci (K55). Yetki denetimi ayarı KAPALI (varsayılan):
 * kullanıcı yönetimi yine de oturum ve Yönetici ister ({@code herZaman}).
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class KullaniciYonetimiApiTest {

    @Autowired
    private MockMvc mockMvc;

    private ResultActions girisDene(String ad, String parola) throws Exception {
        return mockMvc.perform(post("/api/oturum").contentType(MediaType.APPLICATION_JSON)
                .content("{\"kullaniciAdi\":\"" + ad + "\",\"parola\":\"" + parola + "\"}"));
    }

    private Cookie giris(String ad, String parola) throws Exception {
        String deger = girisDene(ad, parola).andExpect(status().isOk())
                .andReturn().getResponse().getCookie(YetkiDenetimi.CEREZ).getValue();
        return new Cookie(YetkiDenetimi.CEREZ, deger);
    }

    private ResultActions json(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder istek,
            Cookie c, String govde) throws Exception {
        return mockMvc.perform(istek.cookie(c).contentType(MediaType.APPLICATION_JSON).content(govde));
    }

    private static final String YENI = """
            {"kullaniciAdi":"Ali.Veli","adSoyad":"Ali Veli","rol":"MUHASEBE","parola":"guclu-parola"}""";

    @Test
    void ayarKapaliykenDe_oturumsuz401_yoneticiOlmayan403() throws Exception {
        mockMvc.perform(get("/api/kullanicilar")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.kod").value("OTURUM_GEREKLI"));
        Cookie kantar = giris("kantar", "kantar");
        mockMvc.perform(get("/api/kullanicilar").cookie(kantar)).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.kod").value("YETKI_YOK"));
        json(post("/api/kullanicilar"), kantar, YENI).andExpect(status().isForbidden());
    }

    @Test
    void yonetici_listeler_ekler_yeniKullaniciGirer() throws Exception {
        Cookie y = giris("yonetici", "yonetici");
        mockMvc.perform(get("/api/kullanicilar").cookie(y)).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[*].aktif", everyItem(is(true))))
                .andExpect(content().string(not(containsString("parola"))));
        json(post("/api/kullanicilar"), y, YENI).andExpect(status().isCreated())
                .andExpect(jsonPath("$.kullanici.kullaniciAdi").value("ali.veli"))
                .andExpect(jsonPath("$.kullanici.rolAdi").value("Muhasebe"))
                .andExpect(jsonPath("$.islem.model").value("Kullanici"))
                .andExpect(jsonPath("$.islem.yapan").value("yonetici"))
                .andExpect(content().string(not(containsString("guclu-parola"))));
        giris("ali.veli", "guclu-parola");
        json(post("/api/kullanicilar"), y, YENI).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("KULLANICI_ADI_ZATEN_KAYITLI"))
                .andExpect(jsonPath("$.alan").value("kullaniciAdi"));
    }

    @Test
    void ekle_kurallar422_rol400() throws Exception {
        Cookie y = giris("yonetici", "yonetici");
        json(post("/api/kullanicilar"), y, """
                {"kullaniciAdi":"ali","adSoyad":"Ali","rol":"MUHASEBE","parola":"kisa"}""")
                .andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.kod").value("PAROLA_ZAYIF"))
                .andExpect(jsonPath("$.alan").value("parola"));
        json(post("/api/kullanicilar"), y, """
                {"kullaniciAdi":"a b","adSoyad":"Ali","rol":"MUHASEBE","parola":"12345678"}""")
                .andExpect(jsonPath("$.kod").value("KULLANICI_ADI_GECERSIZ"));
        json(post("/api/kullanicilar"), y, """
                {"kullaniciAdi":"ali","adSoyad":"Ali","rol":"PATRON","parola":"12345678"}""")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.alan").value("rol"));
    }

    @Test
    void pasiflestirme_oturumuDusurur_girisEngellenir_sonYoneticiKorunur() throws Exception {
        Cookie y = giris("yonetici", "yonetici");
        Cookie depo = giris("depo", "depo");
        json(put("/api/kullanicilar/depo"), y, """
                {"adSoyad":"Murat Çelik","rol":"DEPO_SORUMLUSU","aktif":false}""")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kullanici.aktif").value(false))
                .andExpect(jsonPath("$.islem.alanlar[1].deger").value("evet → hayır"));
        mockMvc.perform(get("/api/oturum").cookie(depo)).andExpect(jsonPath("$.kullanici").doesNotExist());
        girisDene("depo", "depo").andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/oturum/ornek-hesaplar")).andExpect(jsonPath("$.length()").value(4));

        json(put("/api/kullanicilar/yonetici"), y, """
                {"adSoyad":"Halime Kurtay","rol":"MUHASEBE","aktif":true}""")
                .andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.kod").value("SON_YONETICI"));
        json(put("/api/kullanicilar/olmayan"), y, """
                {"adSoyad":"X","rol":"MUHASEBE","aktif":true}""")
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.kod").value("KULLANICI_BULUNAMADI"));
    }

    @Test
    void parolaSifirlama_eskiOturumKapanir() throws Exception {
        Cookie y = giris("yonetici", "yonetici");
        Cookie kalite = giris("kalite", "kalite");
        json(post("/api/kullanicilar/kalite/parola"), y, "{\"parola\":\"yeni-parola-1\"}").andExpect(status().isOk())
                .andExpect(content().string(not(containsString("yeni-parola-1"))));
        mockMvc.perform(get("/api/oturum").cookie(kalite)).andExpect(jsonPath("$.kullanici").doesNotExist());
        girisDene("kalite", "kalite").andExpect(status().isUnauthorized());
        giris("kalite", "yeni-parola-1");
    }

    @Test
    void kendiParolasiniDegistirir_eskiYanlissa422_oturumsuz401() throws Exception {
        mockMvc.perform(post("/api/oturum/parola").contentType(MediaType.APPLICATION_JSON)
                .content("{\"eskiParola\":\"x\",\"parola\":\"12345678\"}")).andExpect(status().isUnauthorized());
        Cookie m = giris("muhasebe", "muhasebe");
        Cookie baskaTarayici = giris("muhasebe", "muhasebe");
        json(post("/api/oturum/parola"), m, "{\"eskiParola\":\"yanlis\",\"parola\":\"yeni-parola-9\"}")
                .andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.alan").value("eskiParola"));
        json(post("/api/oturum/parola"), m, "{\"eskiParola\":\"muhasebe\",\"parola\":\"yeni-parola-9\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.islem.islem").value("PAROLA_DEGISTI"));
        mockMvc.perform(get("/api/oturum").cookie(m)).andExpect(jsonPath("$.kullanici.kullaniciAdi").value("muhasebe"));
        mockMvc.perform(get("/api/oturum").cookie(baskaTarayici)).andExpect(jsonPath("$.kullanici").doesNotExist());
        giris("muhasebe", "yeni-parola-9");
    }

    @Test
    void besYanlisDeneme_429_dogruParolaDaBeklemeli() throws Exception {
        for (int i = 0; i < GirisDenemeleri.EN_COK_HATA; i++) {
            girisDene("kantar", "yanlis").andExpect(status().isUnauthorized());
        }
        girisDene("KANTAR", "kantar").andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.kod").value("COK_FAZLA_DENEME"));
        giris("kalite", "kalite");   // başka kullanıcı etkilenmez
    }

    @Test
    void islemGunlugu_yapanaGoreSuzulur_sinirDenetlenir() throws Exception {
        Cookie k = giris("kantar", "kantar");
        json(post("/api/kantar-fisleri"), k, "{\"ureticiId\":1,\"brut\":\"100\",\"dara\":\"1\"}").andExpect(status().isCreated());
        mockMvc.perform(post("/api/kantar-fisleri").contentType(MediaType.APPLICATION_JSON)
                .content("{\"ureticiId\":1,\"brut\":\"90\",\"dara\":\"1\"}")).andExpect(status().isCreated());
        mockMvc.perform(get("/api/islemler?yapan=kantar")).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].yapan").value("kantar"));
        mockMvc.perform(get("/api/islemler?model=KantarFisi&enFazla=1")).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].yapan").doesNotExist());
        mockMvc.perform(get("/api/islemler?enFazla=0")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.alan").value("enFazla"));
    }
}
