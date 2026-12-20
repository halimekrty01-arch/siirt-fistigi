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
 * Kara kutu kabul testleri (docs/KABUL_KRITERLERI.md): sistem yalnızca HTTP
 * sözleşmesi üzerinden çağrılır; sonuç yalnızca yanıttan ve başka GET'lerden
 * okunur. Daha önce yalnızca cekirdek'te sınanan kriterlerin API karşılıkları.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class KaraKutuKabulTest {

    @Autowired
    private MockMvc mockMvc;

    private ResultActions postJson(String url, String govde) throws Exception {
        return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(govde));
    }

    private String getir(String url) throws Exception {
        return mockMvc.perform(get(url)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private static String fis(String brut, String dara) {
        return "{\"ureticiId\":1,\"brut\":\"" + brut + "\",\"dara\":\"" + dara + "\"}";
    }

    /** Gİ-04, Gİ-22: tartım kurallarının üç ihlali; her birinde fiş sayısı değişmez. */
    @Test
    void gi04_gi22_tartimKurallari_422VeFisEklenmez() throws Exception {
        int once = JsonPath.<Integer>read(getir("/api/kantar-fisleri"), "$.length()");

        postJson("/api/kantar-fisleri", fis("0", "0")).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("BRUT_SIFIR_VEYA_EKSI")).andExpect(jsonPath("$.alan").value("brut"));
        postJson("/api/kantar-fisleri", fis("100", "-1")).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("DARA_EKSI")).andExpect(jsonPath("$.alan").value("dara"));
        postJson("/api/kantar-fisleri", fis("100", "100")).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("DARA_BRUTTEN_BUYUK_VEYA_ESIT")).andExpect(jsonPath("$.alan").value("dara"));
        postJson("/api/kantar-fisleri", fis("100", "99.999")).andExpect(status().isCreated())   // sınırın geçerli yanı
                .andExpect(jsonPath("$.fis.tartimNeti").value("0.001"));

        assertEquals(once + 1, JsonPath.<Integer>read(getir("/api/kantar-fisleri"), "$.length()"));
    }

    /** Gİ-01: IBAN mod-97 ve cep telefonu kuralları API'den de; hiçbir üretici eklenmez. */
    @Test
    void gi01_bozukIbanVeSabitTelefon_422AlanAdiyla() throws Exception {
        String sablon = "{\"adSoyad\":\"Test\",\"kimlikNo\":\"10000000528\",\"kayitTuru\":\"URETICI\",\"telefon\":%s,\"iban\":%s}";
        postJson("/api/ureticiler", sablon.formatted("null", "\"TR479999900000000000001001\""))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("IBAN_GECERSIZ")).andExpect(jsonPath("$.alan").value("iban"));
        postJson("/api/ureticiler", sablon.formatted("\"0212 000 00 00\"", "null"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("TELEFON_GECERSIZ")).andExpect(jsonPath("$.alan").value("telefon"));

        mockMvc.perform(get("/api/ureticiler")).andExpect(jsonPath("$.length()").value(5));
    }

    /** Gİ-02: güncellenen bilgi sonraki işlemlerde kullanılır; geçmiş fişler ve fiyatları değişmez. */
    @Test
    void gi02_guncellemeGecmisFisVeFiyatlariDegistirmez() throws Exception {
        String fislerOnce = getir("/api/kantar-fisleri?ureticiId=2");
        String fiyatlarOnce = getir("/api/fis-fiyatlari");

        mockMvc.perform(put("/api/ureticiler/2").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"adSoyad\":\"Fatma Kaya Demir\",\"kayitTuru\":\"URETICI\",\"telefon\":\"\",\"koyBolge\":\"Pervari\",\"iban\":\"\"}"))
                .andExpect(status().isOk());

        assertEquals(fislerOnce, getir("/api/kantar-fisleri?ureticiId=2"));
        assertEquals(fiyatlarOnce, getir("/api/fis-fiyatlari"));
        postJson("/api/kantar-fisleri", "{\"ureticiId\":2,\"brut\":\"100\",\"dara\":\"1\"}")   // sonraki işlem
                .andExpect(status().isCreated()).andExpect(jsonPath("$.fis.ureticiId").value(2));
    }

    /**
     * Gİ-05 → Gİ-10 → Gİ-11 uçtan uca, yalnızca HTTP: 133,456 − 10 = 123,456 kg; nem ve
     * yabancı madde %0; teslim gününe 285,50 TL/kg → tutar 35.246,69 TL (kuruşa bir kez).
     */
    @Test
    void gi11_ucundanUca_123_456kg_x_285_50_35246_69() throws Exception {
        String y = postJson("/api/kantar-fisleri", fis("133.456", "10")).andExpect(status().isCreated())
                .andExpect(jsonPath("$.fis.tartimNeti").value("123.456"))
                .andExpect(jsonPath("$.fis.durum").value("KALITE_BEKLIYOR"))
                .andReturn().getResponse().getContentAsString();
        int fisId = JsonPath.read(y, "$.fis.id");
        String teslimGunu = JsonPath.<String>read(y, "$.fis.tartimZamani").substring(0, 10);

        postJson("/api/kalite-analizleri", "{\"fisId\":" + fisId
                        + ",\"kaliteSinifiKodu\":\"ANA_CITLAK_1\",\"nemOrani\":\"0\",\"yabanciMaddeOrani\":\"0\"}")
                .andExpect(status().isCreated()).andExpect(jsonPath("$.analiz.net").value("123.456"));
        postJson("/api/fis-fiyatlari", "{\"fisId\":" + fisId + "}")   // fiyat henüz yok → hesap yok
                .andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.kod").value("FIYAT_BULUNAMADI"));
        postJson("/api/gunluk-fiyatlar", "{\"tarih\":\"" + teslimGunu
                        + "\",\"kaliteSinifiKodu\":\"ANA_CITLAK_1\",\"birimFiyat\":\"285.50\"}")
                .andExpect(status().isCreated());

        postJson("/api/fis-fiyatlari", "{\"fisId\":" + fisId + "}").andExpect(status().isCreated())
                .andExpect(jsonPath("$.fiyat.fiyatTarihi").value(teslimGunu))
                .andExpect(jsonPath("$.fiyat.tutar").value("35246.69"))
                .andExpect(jsonPath("$.fisDurumu").value("FIYATLANDI"));
    }

    // ------------------------------------------------ ödeme zinciri, yalnızca HTTP

    /** Yeni üretici açar; TASLAK fiş ve avansı olmadığı için hesap yalnızca bu testin kayıtlarıyla yapılır. */
    private int yeniUretici() throws Exception {
        String y = postJson("/api/ureticiler", "{\"adSoyad\":\"Kara Kutu Üretici\",\"kimlikNo\":\"23456789138\","
                + "\"kayitTuru\":\"URETICI\"}").andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(y, "$.uretici.id");
    }

    /** Tartım → kalite (%0, %0) → fiyatlandırma; teslim gününü döner. */
    private String fiyatlanmisFis(int ureticiId, String brut, String dara, String birimFiyat) throws Exception {
        String y = postJson("/api/kantar-fisleri", "{\"ureticiId\":" + ureticiId + ",\"brut\":\"" + brut
                + "\",\"dara\":\"" + dara + "\"}").andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int fisId = JsonPath.read(y, "$.fis.id");
        String gun = JsonPath.<String>read(y, "$.fis.tartimZamani").substring(0, 10);
        postJson("/api/kalite-analizleri", "{\"fisId\":" + fisId
                + ",\"kaliteSinifiKodu\":\"ANA_CITLAK_1\",\"nemOrani\":\"0\",\"yabanciMaddeOrani\":\"0\"}")
                .andExpect(status().isCreated());
        if (birimFiyat != null) {
            postJson("/api/gunluk-fiyatlar", "{\"tarih\":\"" + gun + "\",\"kaliteSinifiKodu\":\"ANA_CITLAK_1\",\"birimFiyat\":\""
                    + birimFiyat + "\"}").andExpect(status().isCreated());
        }
        postJson("/api/fis-fiyatlari", "{\"fisId\":" + fisId + "}").andExpect(status().isCreated())
                .andExpect(jsonPath("$.fisDurumu").value("FIYATLANDI"));
        return gun;
    }

    private int avans(int ureticiId, LocalDate tarih, String tutar) throws Exception {
        String y = postJson("/api/avanslar", "{\"ureticiId\":" + ureticiId + ",\"verilisTarihi\":\"" + tarih
                + "\",\"tutar\":\"" + tutar + "\"}").andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(y, "$.avans.id");
    }

    /**
     * Gİ-14, Gİ-15, Gİ-16, Gİ-17 uçtan uca, yalnızca HTTP. Geçerli TASLAK kesintileri
     * (bugün): stopaj %2, borsa tescil %0,30, Bağ-Kur %1.
     * <ol>
     * <li>1.000 kg × 99,99 = 99.990,00 TL. Her kesinti brütten (zincirleme değil):
     *     1.999,80 + 299,97 + 999,90 = 3.299,67 → net alacak 96.690,33.</li>
     * <li>Avanslar: eski 10.000 (10 gün önce), yeni 90.000 (5 gün önce). En eski
     *     önce (tutara göre değil): eskiden 10.000, yeniden 86.690,33 → net 0,00;
     *     yeni avanstan 3.309,67 açık kalır.</li>
     * <li>Ödenen fiş ikinci kez ödenmez: yeni fiş yokken ikinci ödeme 422.</li>
     * <li>İkinci fiş 100 kg × 99,99 = 9.999,00; kesinti 199,98 + 30,00 (29,997)
     *     + 99,99 = 329,97; kalan 9.669,03 − açık avans 3.309,67 = 6.359,36.</li>
     * </ol>
     */
    @Test
    void gi14_gi17_odemeZinciri_kesintiBruttenAvansEnEskidenIkinciOdemedeKalanAvans() throws Exception {
        int u = yeniUretici();
        String gun = fiyatlanmisFis(u, "1010", "10", "99.99");
        LocalDate bugun = LocalDate.parse(gun);
        int eski = avans(u, bugun.minusDays(10), "10000");
        int yeni = avans(u, bugun.minusDays(5), "90000");

        String on = getir("/api/odemeler/onizleme?ureticiId=" + u);
        assertEquals("99990.00", JsonPath.read(on, "$.odemeBrutu"));
        assertEquals(List.of("1999.80"), JsonPath.read(on, "$.kesintiler[?(@.oran == '2.00')].tutar"));
        assertEquals(List.of("299.97"), JsonPath.read(on, "$.kesintiler[?(@.oran == '0.30')].tutar"));
        assertEquals(List.of("999.90"), JsonPath.read(on, "$.kesintiler[?(@.oran == '1.00')].tutar"));
        assertEquals("3299.67", JsonPath.read(on, "$.kesintiToplami"));
        assertEquals("96690.33", JsonPath.read(on, "$.netAlacak"));

        postJson("/api/odemeler", "{\"ureticiId\":" + u + "}").andExpect(status().isCreated())
                .andExpect(jsonPath("$.odeme.avansMahsuplari[0].avansId").value(eski))
                .andExpect(jsonPath("$.odeme.avansMahsuplari[0].tutar").value("10000.00"))
                .andExpect(jsonPath("$.odeme.avansMahsuplari[1].avansId").value(yeni))
                .andExpect(jsonPath("$.odeme.avansMahsuplari[1].tutar").value("86690.33"))
                .andExpect(jsonPath("$.odeme.avansMahsuplari.length()").value(2))
                .andExpect(jsonPath("$.odeme.netOdeme").value("0.00"));
        mockMvc.perform(get("/api/ureticiler/" + u + "/avans-durumu"))
                .andExpect(jsonPath("$.acikAvansToplami").value("3309.67"));

        postJson("/api/odemeler", "{\"ureticiId\":" + u + "}")   // ödenen fiş bir daha ödenmez
                .andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.kod").value("ODENECEK_FIS_YOK"));

        fiyatlanmisFis(u, "110", "10", null);   // aynı günün fiyatı zaten girili
        postJson("/api/odemeler", "{\"ureticiId\":" + u + "}").andExpect(status().isCreated())
                .andExpect(jsonPath("$.odeme.odemeBrutu").value("9999.00"))
                .andExpect(jsonPath("$.odeme.kesintiler[?(@.oran == '0.30')].tutar").value("30.00"))
                .andExpect(jsonPath("$.odeme.avansMahsuplari.length()").value(1))
                .andExpect(jsonPath("$.odeme.avansMahsuplari[0].avansId").value(yeni))
                .andExpect(jsonPath("$.odeme.avansMahsuplari[0].tutar").value("3309.67"))
                .andExpect(jsonPath("$.odeme.netOdeme").value("6359.36"));
        mockMvc.perform(get("/api/ureticiler/" + u + "/avans-durumu"))
                .andExpect(jsonPath("$.acikAvansToplami").value("0.00"));
        String odemeler = getir("/api/odemeler?ureticiId=" + u);
        assertEquals(2, (int) JsonPath.read(odemeler, "$.length()"));
        assertEquals(List.of("0.00", "6359.36"), JsonPath.<List<String>>read(odemeler, "$[*].netOdeme").stream().sorted().toList());
    }

    /** Gİ-05.2: nem ve yabancı madde aynı tabandan (tartım neti) düşülür: 1.000 − 100 − 50 = 850 (zincirleme 855 olurdu). */
    @Test
    void gi05_dusumlerZincirlemeDegil_850kg() throws Exception {
        String y = postJson("/api/kantar-fisleri", fis("1010", "10")).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int fisId = JsonPath.read(y, "$.fis.id");
        postJson("/api/kalite-analizleri", "{\"fisId\":" + fisId
                + ",\"kaliteSinifiKodu\":\"ANA_CITLAK_1\",\"nemOrani\":\"10\",\"yabanciMaddeOrani\":\"5\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.analiz.nemDusumu").value("100.000"))
                .andExpect(jsonPath("$.analiz.yabanciMaddeDusumu").value("50.000"))
                .andExpect(jsonPath("$.analiz.net").value("850.000"));
    }

    /** Gİ-13.4: bitiş başlangıçtan önce olamaz; parametre eklenmez. */
    @Test
    void gi13_bitisBaslangictanOnce_422VeEklenmez() throws Exception {
        int once = JsonPath.<Integer>read(getir("/api/parametreler/kesintiler"), "$.length()");
        postJson("/api/parametreler/kesintiler", "{\"tur\":\"Test fonu\",\"oran\":\"1\",\"baslangic\":\"2026-09-10\",\"bitis\":\"2026-09-09\"}")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("KESINTI_TARIHLERI_GECERSIZ"));
        assertEquals(once, JsonPath.<Integer>read(getir("/api/parametreler/kesintiler"), "$.length()"));
    }

    /**
     * Gİ-16.4: aynı gün verilen avanslarda küçük numara önce (tutara göre değil).
     * Net alacak 96.690,33; önce 50.000 (küçük no), sonra 90.000'den 46.690,33.
     */
    @Test
    void gi16_ayniGunAvanslar_kucukNumaraOnce() throws Exception {
        int u = yeniUretici();
        String gun = fiyatlanmisFis(u, "1010", "10", "99.99");
        LocalDate dun = LocalDate.parse(gun).minusDays(1);
        int kucuk = avans(u, dun, "50000");
        int buyuk = avans(u, dun, "90000");
        postJson("/api/odemeler", "{\"ureticiId\":" + u + "}").andExpect(status().isCreated())
                .andExpect(jsonPath("$.odeme.avansMahsuplari[0].avansId").value(kucuk))
                .andExpect(jsonPath("$.odeme.avansMahsuplari[0].tutar").value("50000.00"))
                .andExpect(jsonPath("$.odeme.avansMahsuplari[1].avansId").value(buyuk))
                .andExpect(jsonPath("$.odeme.avansMahsuplari[1].tutar").value("46690.33"))
                .andExpect(jsonPath("$.odeme.netOdeme").value("0.00"));
    }

    /** Gİ-19.5: kalitesi belirlenmemiş fiş stoka girmez; "kantarda bekleyen" tartım netiyle artar. */
    @Test
    void gi19_kalitesizFisStokaGirmez_kantardaBekleyenArtar() throws Exception {
        String once = getir("/api/depo/stok");
        postJson("/api/kantar-fisleri", fis("1010", "10")).andExpect(status().isCreated());
        String sonra = getir("/api/depo/stok");
        assertEquals(JsonPath.<String>read(once, "$.toplam"), JsonPath.read(sonra, "$.toplam"));
        assertEquals(JsonPath.<Integer>read(once, "$.girisSayisi"), JsonPath.<Integer>read(sonra, "$.girisSayisi"));
        assertEquals(new java.math.BigDecimal(JsonPath.<String>read(once, "$.kantardaBekleyen")).add(new java.math.BigDecimal("1000")),
                new java.math.BigDecimal(JsonPath.<String>read(sonra, "$.kantardaBekleyen")));
        assertEquals(JsonPath.<Integer>read(once, "$.bekleyenFisSayisi") + 1, JsonPath.<Integer>read(sonra, "$.bekleyenFisSayisi"));
    }

    /** Gİ-01.2: kontrol hanesi tutmayan TC → 422, alan kimlikNo; hiçbir üretici eklenmez. */
    @Test
    void gi01_kontrolHanesiTutmayanTc_422VeEklenmez() throws Exception {
        postJson("/api/ureticiler", "{\"adSoyad\":\"Test\",\"kimlikNo\":\"10000000147\",\"kayitTuru\":\"URETICI\"}")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("TC_KIMLIK_NO_GECERSIZ")).andExpect(jsonPath("$.alan").value("kimlikNo"));
        mockMvc.perform(get("/api/ureticiler")).andExpect(jsonPath("$.length()").value(5));
    }

    /**
     * Gİ-14.1 kabul örneği uçtan uca: iki fiş 1 kg × 10,25 = 10,25 TL; ödeme brütü
     * 20,50; stopaj %2 brütten bir kez → 0,41 TL (fiş başına 0,21 + 0,21 = 0,42 olurdu).
     */
    @Test
    void gi14_kabulOrnegi_ikiFis10_25_stopaj0_41() throws Exception {
        int u = yeniUretici();
        fiyatlanmisFis(u, "11", "10", "10.25");
        fiyatlanmisFis(u, "11", "10", null);
        String on = getir("/api/odemeler/onizleme?ureticiId=" + u);
        assertEquals(List.of("10.25", "10.25"), JsonPath.read(on, "$.fisler[*].tutar"));
        assertEquals("20.50", JsonPath.read(on, "$.odemeBrutu"));
        assertEquals(List.of("0.41"), JsonPath.read(on, "$.kesintiler[?(@.oran == '2.00')].tutar"));
    }
}
