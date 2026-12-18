package siirtfistik.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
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
}
