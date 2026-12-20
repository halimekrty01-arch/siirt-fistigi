package siirtfistik.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Kara kutu sınır testleri: kuralların sınır değerleri ve API sözleri, yalnızca
 * HTTP üzerinden. "Hatalı bir sürümü koda bakmadan fark eder miyiz?" sorusu
 * için yazıldı: kural bozma taramasının kara kutu kipinde
 * (araclar/kural_bozma_taramasi.py kara-kutu) HTTP testlerinin kaçırdığı,
 * ama dışarıdan görülebilen bozmaların her biri burada bir testle yakalanır
 * (docs/SAVUNMA_REHBERI.md §3).
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class KaraKutuSinirTest {

    @Autowired
    private MockMvc mockMvc;

    private ResultActions postJson(String url, String govde) throws Exception {
        return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(govde));
    }

    private String yanit(ResultActions r) throws Exception {
        return r.andReturn().getResponse().getContentAsString();
    }

    private String getir(String url) throws Exception {
        return yanit(mockMvc.perform(get(url)).andExpect(status().isOk()));
    }

    private ResultActions uretici(String kimlikNo, String iban) throws Exception {
        return postJson("/api/ureticiler", "{\"adSoyad\":\"Sınır Testi\",\"kimlikNo\":\"" + kimlikNo
                + "\",\"kayitTuru\":\"URETICI\",\"iban\":" + (iban == null ? "null" : "\"" + iban + "\"") + "}");
    }

    private int fis(int ureticiId, String brut, String dara) throws Exception {
        return JsonPath.read(yanit(postJson("/api/kantar-fisleri", "{\"ureticiId\":" + ureticiId + ",\"brut\":\"" + brut
                + "\",\"dara\":\"" + dara + "\"}").andExpect(status().isCreated())), "$.fis.id");
    }

    private ResultActions analiz(int fisId, String sinif, String nem, String yabanciMadde) throws Exception {
        return postJson("/api/kalite-analizleri", "{\"fisId\":" + fisId + ",\"kaliteSinifiKodu\":\"" + sinif
                + "\",\"nemOrani\":\"" + nem + "\",\"yabanciMaddeOrani\":\"" + yabanciMadde + "\"}");
    }

    private String bugun() throws Exception {
        int id = fis(1, "2", "1");
        return JsonPath.<String>read(getir("/api/kantar-fisleri/" + id), "$.tartimZamani").substring(0, 10);
    }

    private ResultActions kesinti(String tur, String oran, String baslangic, String bitis) throws Exception {
        return postJson("/api/parametreler/kesintiler", "{\"tur\":\"" + tur + "\",\"oran\":\"" + oran + "\",\"baslangic\":\""
                + baslangic + "\",\"bitis\":" + (bitis == null ? "null" : "\"" + bitis + "\"") + "}");
    }

    private ResultActions kesintiOnizleme(String brut, String tarih) throws Exception {
        return postJson("/api/kesintiler/onizleme", "{\"brut\":\"" + brut + "\",\"tarih\":\"" + tarih + "\"}");
    }

    // ------------------------------------------------------------ Gİ-01, Gİ-02

    /** Gİ-01: TC'nin 10. hanesi de denetlenir; 0 ile başlayan TC geçersizdir; geçerli TC kabul. */
    @Test
    void gi01_tcKimlikSinirlari() throws Exception {
        uretici("34567891249", null).andExpect(status().isUnprocessableContent())   // 10. hane yanlış, 11. hane tutarlı
                .andExpect(jsonPath("$.kod").value("TC_KIMLIK_NO_GECERSIZ"));
        uretici("01234567840", null).andExpect(status().isUnprocessableContent())   // hane hesabı tutar, ama 0 ile başlar
                .andExpect(jsonPath("$.kod").value("TC_KIMLIK_NO_GECERSIZ"));
        uretici("34567891238", null).andExpect(status().isCreated());
    }

    /** Gİ-01, K34: kimlik no ve IBAN dışarıya hiçbir yanıtta açık verilmez. */
    @Test
    void gi01_kimlikVeIbanMaskeli() throws Exception {
        String y = yanit(uretici("34567891238", "TR469999900000000000001001").andExpect(status().isCreated()));
        int id = JsonPath.read(y, "$.uretici.id");
        for (String govde : List.of(y, getir("/api/ureticiler/" + id), getir("/api/ureticiler"))) {
            assertEquals(-1, govde.indexOf("34567891238"), "kimlik no açık verildi");
            assertEquals(-1, govde.indexOf("TR469999900000000000001001"), "IBAN açık verildi");
        }
        assertEquals("345******38", JsonPath.read(y, "$.uretici.kimlikNoMaskeli"));
        assertEquals("TR46 **** 1001", JsonPath.read(y, "$.uretici.ibanMaskeli"));
    }

    /** Gİ-02 (K47): kimlik no değiştirilemez (400); IBAN gönderilmezse değişmez; olmayan üretici 404. */
    @Test
    void gi02_guncellemeSozleri() throws Exception {
        int id = JsonPath.read(yanit(uretici("34567891238", "TR469999900000000000001001")), "$.uretici.id");
        String govde = "{\"adSoyad\":\"Yeni Ad\",\"kayitTuru\":\"URETICI\"%s}";
        mockMvc.perform(put("/api/ureticiler/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(govde.formatted(",\"kimlikNo\":\"10000000146\"")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.kod").value("GECERSIZ_ISTEK"));
        mockMvc.perform(put("/api/ureticiler/" + id).contentType(MediaType.APPLICATION_JSON).content(govde.formatted("")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/ureticiler/" + id))
                .andExpect(jsonPath("$.adSoyad").value("Yeni Ad"))
                .andExpect(jsonPath("$.kimlikNoMaskeli").value("345******38"))
                .andExpect(jsonPath("$.ibanMaskeli").value("TR46 **** 1001"));
        mockMvc.perform(put("/api/ureticiler/999").contentType(MediaType.APPLICATION_JSON).content(govde.formatted("")))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.kod").value("URETICI_BULUNAMADI"));
    }

    /** K33, K46: olmayan kayıt 404 + kod; okunamayan gövde 400 GECERSIZ_ISTEK. */
    @Test
    void hataBicimleri_404ve400() throws Exception {
        mockMvc.perform(get("/api/ureticiler/999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.kod").value("URETICI_BULUNAMADI"));
        postJson("/api/ureticiler", "{\"adSoyad\": ").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.kod").value("GECERSIZ_ISTEK"));
    }

    // ------------------------------------------------------------ Gİ-04, Gİ-05

    /** Gİ-04: dara 0 geçerlidir (çuvalsız teslim); fiş listesi en yeni başta. */
    @Test
    void gi04_dara0Kabul_listeEnYeniBasta() throws Exception {
        String y = yanit(postJson("/api/kantar-fisleri", "{\"ureticiId\":1,\"brut\":\"100\",\"dara\":\"0\"}")
                .andExpect(status().isCreated()).andExpect(jsonPath("$.fis.tartimNeti").value("100.000")));
        int id = JsonPath.read(y, "$.fis.id");
        assertEquals(id, (int) JsonPath.read(getir("/api/kantar-fisleri"), "$[0].id"));
    }

    /** Gİ-05: düşümler sonrası net 0 olamaz (422), fiş kalite beklemeye devam eder; ikinci analiz reddedilir. */
    @Test
    void gi05_netSifirReddedilir_ikinciAnalizReddedilir() throws Exception {
        int id = fis(1, "110", "10");
        analiz(id, "ANA_CITLAK_1", "60", "40").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("NET_AGIRLIK_SIFIR_VEYA_EKSI"));
        mockMvc.perform(get("/api/kantar-fisleri/" + id)).andExpect(jsonPath("$.durum").value("KALITE_BEKLIYOR"));
        analiz(id, "ANA_CITLAK_1", "0", "0").andExpect(status().isCreated());
        analiz(id, "ANA_CITLAK_1", "0", "0").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("FIS_KALITE_BEKLEMIYOR"));
    }

    /**
     * K21, K28 yuvarlama (yarım yukarı, HALF_UP): nem düşümü 100,100 × %12,50 =
     * 12,5125 → 12,513 kg; fiş tutarı 1,250 kg × 10,10 = 12,625 → 12,63 TL.
     * (Banker yuvarlaması 12,512 ve 12,62 verirdi.)
     */
    @Test
    void yuvarlama_yarimYukari_agirlikVeTutar() throws Exception {
        analiz(fis(1, "110.1", "10"), "ANA_CITLAK_1", "12.50", "0")
                .andExpect(jsonPath("$.analiz.nemDusumu").value("12.513"));
        int id = fis(1, "11.25", "10");
        analiz(id, "ANA_CITLAK_1", "0", "0").andExpect(status().isCreated());
        postJson("/api/gunluk-fiyatlar", "{\"tarih\":\"" + bugun() + "\",\"kaliteSinifiKodu\":\"ANA_CITLAK_1\",\"birimFiyat\":\"10.10\"}")
                .andExpect(status().isCreated());
        postJson("/api/fis-fiyatlari", "{\"fisId\":" + id + "}").andExpect(status().isCreated())
                .andExpect(jsonPath("$.fiyat.tutar").value("12.63"));
        postJson("/api/fis-fiyatlari", "{\"fisId\":" + id + "}").andExpect(status().isUnprocessableContent())   // bir kez
                .andExpect(jsonPath("$.kod").value("FIS_FIYAT_BEKLEMIYOR"));
    }

    /** Gİ-10: fişin sınıfının fiyatı yoksa başka sınıfın fiyatı kullanılmaz. */
    @Test
    void gi10_baskaSinifinFiyatiKullanilmaz() throws Exception {
        int id = fis(1, "110", "10");
        analiz(id, "ANA_CITLAK_1", "0", "0").andExpect(status().isCreated());
        postJson("/api/gunluk-fiyatlar", "{\"tarih\":\"" + bugun() + "\",\"kaliteSinifiKodu\":\"SINIF_2\",\"birimFiyat\":\"250.00\"}")
                .andExpect(status().isCreated());
        postJson("/api/fis-fiyatlari", "{\"fisId\":" + id + "}").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("FIYAT_BULUNAMADI"));
    }

    // ------------------------------------------------------------ Gİ-12, Gİ-13, Gİ-14

    /** Gİ-12: avans 0 TL olamaz; bugünün tarihi geçerli; yarının tarihi reddedilir. */
    @Test
    void gi12_avansSinirlari() throws Exception {
        LocalDate gun = LocalDate.parse(bugun());
        String sablon = "{\"ureticiId\":1,\"verilisTarihi\":\"%s\",\"tutar\":\"%s\"}";
        postJson("/api/avanslar", sablon.formatted(gun, "0")).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("AVANS_TUTARI_GECERSIZ"));
        postJson("/api/avanslar", sablon.formatted(gun, "0.01")).andExpect(status().isCreated());
        postJson("/api/avanslar", sablon.formatted(gun.plusDays(1), "100")).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("AVANS_TARIHI_GELECEKTE"));
    }

    /**
     * Gİ-13 parametre kuralları (2099'da, TASLAK oranlarına dokunmadan): tek günlük
     * aralık geçerli; tür adı büyük/küçük harf duyarsız; uç gün ortaksa çakışır;
     * oran %100 geçerli.
     */
    @Test
    void gi13_kesintiParametresiSinirlari() throws Exception {
        kesinti("Tek Gün", "1", "2099-01-01", "2099-01-01").andExpect(status().isCreated());
        kesinti("Test Fonu", "1", "2099-02-01", "2099-02-10").andExpect(status().isCreated());
        kesinti("TEST FONU", "2", "2099-02-05", null).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("KESINTI_TARIH_CAKISMASI"));
        kesinti("Test Fonu", "2", "2099-02-10", null).andExpect(status().isUnprocessableContent())   // uç gün ortak
                .andExpect(jsonPath("$.kod").value("KESINTI_TARIH_CAKISMASI"));
        kesinti("Test Fonu", "2", "2099-02-11", null).andExpect(status().isCreated());
        kesinti("Yüzde Yüz", "100", "2099-05-01", "2099-05-01").andExpect(status().isCreated());
    }

    /**
     * Gİ-14: oranın bitiş günü dahildir; kesintiler brüte eşit olabilir (kalan 0),
     * aşamaz (422). TASLAK oranları bugün ve sonrası için toplam %3,30.
     */
    @Test
    void gi14_bitisGunuDahil_kesintiBruteEsitOlabilirAsamaz() throws Exception {
        kesinti("Test Fonu", "1", "2099-02-01", "2099-02-10").andExpect(status().isCreated());
        assertEquals(List.of("10.00"), JsonPath.read(yanit(kesintiOnizleme("1000", "2099-02-10")),
                "$.satirlar[?(@.tur == 'Test Fonu')].tutar"));
        assertEquals(List.of(), JsonPath.read(yanit(kesintiOnizleme("1000", "2099-02-11")),
                "$.satirlar[?(@.tur == 'Test Fonu')].tutar"));

        kesinti("Tam Kalan", "96.70", "2099-03-01", "2099-03-01").andExpect(status().isCreated());
        kesintiOnizleme("1000", "2099-03-01").andExpect(status().isOk())
                .andExpect(jsonPath("$.toplam").value("1000.00")).andExpect(jsonPath("$.kalan").value("0.00"));
        kesinti("Fazla", "96.71", "2099-04-01", "2099-04-01").andExpect(status().isCreated());
        kesintiOnizleme("1000", "2099-04-01").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("KESINTI_TOPLAMI_BRUTU_ASIYOR"));
    }

    // ------------------------------------------------------------ Gİ-21

    /** Gİ-21: rapor dönemi ters verilirse hesap yok, 422. */
    @Test
    void gi21_raporTersTarih422() throws Exception {
        mockMvc.perform(get("/api/raporlar/gunluk-alim?baslangic=2026-09-10&bitis=2026-09-09"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("RAPOR_TARIHLERI_GECERSIZ"));
    }
}
