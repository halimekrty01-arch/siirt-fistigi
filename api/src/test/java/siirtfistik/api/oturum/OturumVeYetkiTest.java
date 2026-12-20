package siirtfistik.api.oturum;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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

/**
 * Oturum ve yetki (K54), yetki denetimi AÇIK iken (paketlenmiş uygulamadaki gibi).
 * Örnek hesaplarda parola kullanıcı adıyla aynıdır (TaslakKullanicilar).
 */
@SpringBootTest(properties = "siirtfistik.yetki-denetimi=true")
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class OturumVeYetkiTest {

    private static final String TARTIM = """
            {"ureticiId":1,"brut":"1000","dara":"10"}""";
    private static final String FIYAT = """
            {"tarih":"2026-09-10","kaliteSinifiKodu":"ANA_CITLAK_1","birimFiyat":"280"}""";

    @Autowired
    private MockMvc mockMvc;

    private Cookie giris(String ad) throws Exception {
        return giris(ad, ad);
    }

    private Cookie giris(String ad, String parola) throws Exception {
        String cerez = mockMvc.perform(post("/api/oturum").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kullaniciAdi\":\"" + ad + "\",\"parola\":\"" + parola + "\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string("Set-Cookie", containsString("HttpOnly")))
                .andExpect(header().string("Set-Cookie", containsString("SameSite=Strict")))
                .andReturn().getResponse().getCookie(YetkiDenetimi.CEREZ).getValue();
        assertNotNull(cerez);
        return new Cookie(YetkiDenetimi.CEREZ, cerez);
    }

    @Test
    void oturumsuz_durumVeGirisAcik_digerleri401() throws Exception {
        mockMvc.perform(get("/api/durum")).andExpect(status().isOk());
        mockMvc.perform(get("/api/oturum")).andExpect(status().isOk())
                .andExpect(jsonPath("$.kullanici").doesNotExist())
                .andExpect(jsonPath("$.denetim").value(true));
        mockMvc.perform(get("/api/ureticiler")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.kod").value("OTURUM_GEREKLI"));
        mockMvc.perform(post("/api/kantar-fisleri").contentType(MediaType.APPLICATION_JSON).content(TARTIM))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void yanlisParola_401_GirisBasarisiz() throws Exception {
        mockMvc.perform(post("/api/oturum").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kullaniciAdi\":\"muhasebe\",\"parola\":\"yanlis\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.kod").value("GIRIS_BASARISIZ"))
                .andExpect(jsonPath("$.alan").value("parola"));
        mockMvc.perform(post("/api/oturum").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kullaniciAdi\":\"yok\",\"parola\":\"yok\"}"))
                .andExpect(jsonPath("$.kod").value("GIRIS_BASARISIZ"));
    }

    @Test
    void bosParola_400() throws Exception {
        mockMvc.perform(post("/api/oturum").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kullaniciAdi\":\"muhasebe\",\"parola\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.alan").value("parola"));
    }

    @Test
    void girisYapan_kimOldugunuVeYetkileriniGorur() throws Exception {
        Cookie c = giris("kantar");
        mockMvc.perform(get("/api/oturum").cookie(c))
                .andExpect(jsonPath("$.kullanici.kullaniciAdi").value("kantar"))
                .andExpect(jsonPath("$.kullanici.rolAdi").value("Kantar görevlisi"))
                .andExpect(jsonPath("$.yetkiler").value(hasItem("KANTAR_TARTIMI")))
                .andExpect(jsonPath("$.yetkiler").value(not(hasItem("FIYAT_GIRISI"))))
                .andExpect(jsonPath("$.islemler[?(@.kod=='FIYAT_GIRISI')].roller[0]").value("Muhasebe"));
    }

    @Test
    void kantarGorevlisi_tartarAmaFiyatGiremez_403() throws Exception {
        Cookie c = giris("kantar");
        mockMvc.perform(post("/api/kantar-fisleri").cookie(c).contentType(MediaType.APPLICATION_JSON).content(TARTIM))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.islem.yapan").value("kantar"));
        mockMvc.perform(post("/api/gunluk-fiyatlar").cookie(c).contentType(MediaType.APPLICATION_JSON).content(FIYAT))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.kod").value("YETKI_YOK"))
                .andExpect(jsonPath("$.mesaj").value(containsString("Muhasebe")));
    }

    @Test
    void depoSorumlusu_okurAmaYazamaz() throws Exception {
        Cookie c = giris("depo");
        mockMvc.perform(get("/api/depo/stok").cookie(c)).andExpect(status().isOk());
        mockMvc.perform(post("/api/kantar-fisleri").cookie(c).contentType(MediaType.APPLICATION_JSON).content(TARTIM))
                .andExpect(status().isForbidden());
    }

    @Test
    void yonetici_herSeyiYapar_kullaniciAdiBuyukHarfleDeOlur() throws Exception {
        Cookie c = giris("YONETICI", "yonetici");
        mockMvc.perform(post("/api/kantar-fisleri").cookie(c).contentType(MediaType.APPLICATION_JSON).content(TARTIM))
                .andExpect(status().isCreated());
    }

    @Test
    void cikistanSonra_oturumGecersiz() throws Exception {
        Cookie c = giris("muhasebe");
        mockMvc.perform(delete("/api/oturum").cookie(c)).andExpect(status().isOk())
                .andExpect(header().string("Set-Cookie", containsString("Max-Age=0")));
        mockMvc.perform(get("/api/ureticiler").cookie(c)).andExpect(status().isUnauthorized());
    }

    @Test
    void ornekHesaplar_besRol_parolaYok() throws Exception {
        mockMvc.perform(get("/api/oturum/ornek-hesaplar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].kullaniciAdi").value("kantar"))
                .andExpect(jsonPath("$[0].parola").doesNotExist());
    }
}
