package siirtfistik.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Tarihe bağlı kabul kriterleri, yalnızca HTTP üzerinden (docs/KABUL_KRITERLERI.md).
 * Uygulamanın saati {@link AyarlanabilirSaat}: 10 Eylül 2026'da başlar, test
 * içinde 11 Eylül'e alınır. Böylece "teslim günü ≠ analiz/ödeme günü" durumları
 * gerçek akışla denenir.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(ZamanaBagliKabulTest.TestSaati.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ZamanaBagliKabulTest {

    @TestConfiguration
    static class TestSaati {
        @Bean
        @Primary
        AyarlanabilirSaat ayarlanabilirSaat() {
            return new AyarlanabilirSaat(LocalDateTime.of(2026, 9, 10, 10, 0));
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AyarlanabilirSaat saat;

    @Autowired
    private Clock uygulamaninSaati;

    private ResultActions postJson(String url, String govde) throws Exception {
        return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(govde));
    }

    private String getir(String url) throws Exception {
        return mockMvc.perform(get(url)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    @Test
    void uygulamaTestSaatiniKullanir() {
        assertEquals(saat, uygulamaninSaati);
    }

    /**
     * Teslim 10 Eylül, analiz/fiyatlandırma/ödeme 11 Eylül:
     * <ul>
     * <li>Gİ-19.3: depo girişinin tarihi analiz günü (11) değil teslim günü (10).</li>
     * <li>Gİ-10.1: 10 Eylül 280,00, 11 Eylül 300,00 TL/kg → teslim gününün fiyatı
     *     uygulanır: 1.000 kg × 280,00 = 280.000,00 TL.</li>
     * <li>Gİ-14.2: "Test fonu" 1–10 Eylül %1, 11 Eylül'den itibaren %2 → ödeme
     *     gününün oranı: 280.000,00 × %2 = 5.600,00 TL.</li>
     * </ul>
     */
    @Test
    void teslim10Eylul_islemler11Eylul_tarihKurallari() throws Exception {
        String y = postJson("/api/ureticiler", "{\"adSoyad\":\"Zaman Testi\",\"kimlikNo\":\"23456789138\",\"kayitTuru\":\"URETICI\"}")
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int u = JsonPath.read(y, "$.uretici.id");
        y = postJson("/api/kantar-fisleri", "{\"ureticiId\":" + u + ",\"brut\":\"1010\",\"dara\":\"10\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fis.tartimZamani").value(org.hamcrest.Matchers.startsWith("2026-09-10T")))
                .andReturn().getResponse().getContentAsString();
        int fisId = JsonPath.read(y, "$.fis.id");

        saat.ayarla(LocalDateTime.of(2026, 9, 11, 9, 0));

        postJson("/api/kalite-analizleri", "{\"fisId\":" + fisId
                + ",\"kaliteSinifiKodu\":\"ANA_CITLAK_1\",\"nemOrani\":\"0\",\"yabanciMaddeOrani\":\"0\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.analiz.zaman").value(org.hamcrest.Matchers.startsWith("2026-09-11T")));
        mockMvc.perform(get("/api/depo/girisler?fisId=" + fisId))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].tarih").value("2026-09-10"))
                .andExpect(jsonPath("$[0].miktar").value("1000.000"));

        postJson("/api/gunluk-fiyatlar", "{\"tarih\":\"2026-09-10\",\"kaliteSinifiKodu\":\"ANA_CITLAK_1\",\"birimFiyat\":\"280.00\"}")
                .andExpect(status().isCreated());
        postJson("/api/gunluk-fiyatlar", "{\"tarih\":\"2026-09-11\",\"kaliteSinifiKodu\":\"ANA_CITLAK_1\",\"birimFiyat\":\"300.00\"}")
                .andExpect(status().isCreated());
        postJson("/api/fis-fiyatlari", "{\"fisId\":" + fisId + "}").andExpect(status().isCreated())
                .andExpect(jsonPath("$.fiyat.fiyatTarihi").value("2026-09-10"))
                .andExpect(jsonPath("$.fiyat.tutar").value("280000.00"));

        postJson("/api/parametreler/kesintiler", "{\"tur\":\"Test fonu\",\"oran\":\"1\",\"baslangic\":\"2026-09-01\",\"bitis\":\"2026-09-10\"}")
                .andExpect(status().isCreated());
        postJson("/api/parametreler/kesintiler", "{\"tur\":\"Test fonu\",\"oran\":\"2\",\"baslangic\":\"2026-09-11\",\"bitis\":null}")
                .andExpect(status().isCreated());
        String on = getir("/api/odemeler/onizleme?ureticiId=" + u);
        assertEquals("2026-09-11", JsonPath.read(on, "$.odemeTarihi"));
        assertEquals("280000.00", JsonPath.read(on, "$.odemeBrutu"));
        assertEquals(List.of("2.00"), JsonPath.read(on, "$.kesintiler[?(@.tur == 'Test fonu')].oran"));
        assertEquals(List.of("5600.00"), JsonPath.read(on, "$.kesintiler[?(@.tur == 'Test fonu')].tutar"));
    }

    // ----------------------------------------------- TASLAK'tan önceki boş bir gün

    /** Saat TASLAK verilerinden yıllar önceye alınır: o günün deposu ve raporu boştur. */
    private int bosGundeUretici() throws Exception {
        saat.ayarla(LocalDateTime.of(2020, 3, 10, 9, 0));
        String y = postJson("/api/ureticiler", "{\"adSoyad\":\"Boş Gün\",\"kimlikNo\":\"23456789138\",\"kayitTuru\":\"URETICI\"}")
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(y, "$.uretici.id");
    }

    private int tart(int u, String brut, String dara) throws Exception {
        String y = postJson("/api/kantar-fisleri", "{\"ureticiId\":" + u + ",\"brut\":\"" + brut + "\",\"dara\":\"" + dara + "\"}")
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(y, "$.fis.id");
    }

    private void analiz(int fisId, String nem, String yabanciMadde) throws Exception {
        postJson("/api/kalite-analizleri", "{\"fisId\":" + fisId + ",\"kaliteSinifiKodu\":\"ANA_CITLAK_1\",\"nemOrani\":\""
                + nem + "\",\"yabanciMaddeOrani\":\"" + yabanciMadde + "\"}").andExpect(status().isCreated());
    }

    /**
     * Gİ-19.1 kabul örneği: stok 0 iken tartım neti 1.234,567 kg, nem %12,50,
     * yabancı madde %2 → stoka 1.055,555 kg girer (1.234,567 − 154,321 − 24,691).
     */
    @Test
    void gi19_kabulOrnegi_bosStoga1055_555kgGirer() throws Exception {
        int u = bosGundeUretici();
        mockMvc.perform(get("/api/depo/stok?tarih=2020-03-10"))   // TASLAK'ın kantarda bekleyen fişleri 2026'da: o gün sayılmaz
                .andExpect(jsonPath("$.toplam").value("0.000")).andExpect(jsonPath("$.girisSayisi").value(0))
                .andExpect(jsonPath("$.kantardaBekleyen").value("0.000")).andExpect(jsonPath("$.bekleyenFisSayisi").value(0));
        int fisId = tart(u, "1244.567", "10");
        analiz(fisId, "12.50", "2");
        mockMvc.perform(get("/api/depo/stok?tarih=2020-03-10"))
                .andExpect(jsonPath("$.toplam").value("1055.555"))
                .andExpect(jsonPath("$.girisSayisi").value(1))
                .andExpect(jsonPath("$.siniflar[?(@.kod == 'ANA_CITLAK_1')].miktar").value("1055.555"));
    }

    /** Gİ-04 (S15): "aynı gün önceki tartım sayısı" yalnızca o günü sayar; dünkü fiş girmez. */
    @Test
    void gi04_ayniGunTartimSayisiYalnizOGunu() throws Exception {
        int u = bosGundeUretici();
        saat.ayarla(LocalDateTime.of(2020, 3, 9, 9, 0));
        postJson("/api/kantar-fisleri", "{\"ureticiId\":" + u + ",\"brut\":\"20\",\"dara\":\"10\"}")
                .andExpect(jsonPath("$.ayniGunOncekiTartimSayisi").value(0));
        saat.ayarla(LocalDateTime.of(2020, 3, 10, 9, 0));
        postJson("/api/kantar-fisleri", "{\"ureticiId\":" + u + ",\"brut\":\"20\",\"dara\":\"10\"}")
                .andExpect(jsonPath("$.ayniGunOncekiTartimSayisi").value(0));
        postJson("/api/kantar-fisleri", "{\"ureticiId\":" + u + ",\"brut\":\"20\",\"dara\":\"10\"}")
                .andExpect(jsonPath("$.ayniGunOncekiTartimSayisi").value(1));
    }

    /**
     * Gİ-21.2: aynı gün 3 fiş — biri fiyatlı, biri yalnız kaliteli, biri kalitesiz.
     * Değeri olmayan fiş toplama 0 olarak girmez, ayrı sayılır.
     */
    @Test
    void gi21_degeriOlmayanFisToplamaSifirOlarakGirmez() throws Exception {
        int u = bosGundeUretici();
        int a = tart(u, "110", "10");     // 100 kg → kesin 90; fiyatlı
        int b = tart(u, "60", "10");      // 50 kg → kesin 45; fiyatsız
        tart(u, "20", "10");              // 10 kg; kalitesiz
        analiz(a, "10", "0");
        analiz(b, "10", "0");
        postJson("/api/gunluk-fiyatlar", "{\"tarih\":\"2020-03-10\",\"kaliteSinifiKodu\":\"ANA_CITLAK_1\",\"birimFiyat\":\"22.22\"}")
                .andExpect(status().isCreated());
        postJson("/api/fis-fiyatlari", "{\"fisId\":" + a + "}").andExpect(status().isCreated());

        mockMvc.perform(get("/api/raporlar/gunluk-alim?baslangic=2020-03-10&bitis=2020-03-10"))
                .andExpect(jsonPath("$.toplam.fisSayisi").value(3))
                .andExpect(jsonPath("$.toplam.tartimNeti").value("160.000"))
                .andExpect(jsonPath("$.toplam.kaliteliFisSayisi").value(2))
                .andExpect(jsonPath("$.toplam.kesinNet").value("135.000"))
                .andExpect(jsonPath("$.toplam.fiyatliFisSayisi").value(1))
                .andExpect(jsonPath("$.toplam.tutar").value("1999.80"));
    }
}
