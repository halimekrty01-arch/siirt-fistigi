package siirtfistik.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Clock;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Depo stoku HTTP üzerinden (K40). TASLAK: fiş #2, #3, #4 kalite analizinden
 * geçti (3 giriş, 3 sınıf); #1, #5, #6, #7 kantarda bekliyor. Fiş #1 Gİ-05
 * örneğidir: tartım neti 1.234,567 kg, %12,50 nem + %2 yabancı madde → 1.055,555 kg.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class DepoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /** Uygulamanın saati (K7): "bugün" testte de onun bugünü. */
    @Autowired
    private Clock saat;

    private String getir(String url) throws Exception {
        return mockMvc.perform(get(url)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private static BigDecimal sayi(String json, String yol) {
        return new BigDecimal(JsonPath.<String>read(json, yol));
    }

    @Test
    void kabulOrnegi_gi19_kaliteAnaliziKesinNetiDepoyaEkler() throws Exception {
        String once = getir("/api/depo/stok");
        assertEquals(3, JsonPath.<Integer>read(once, "$.girisSayisi"));
        assertEquals(4, JsonPath.<Integer>read(once, "$.bekleyenFisSayisi"));

        mockMvc.perform(post("/api/kalite-analizleri").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fisId\":1,\"kaliteSinifiKodu\":\"ANA_CITLAK_1\",\"nemOrani\":\"12,50\",\"yabanciMaddeOrani\":\"2\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.islem.alanlar[?(@.alan == 'DepoGirisi.miktar')].deger").value("1055.555 kg"));

        String sonra = getir("/api/depo/stok");
        assertEquals(sayi(once, "$.toplam").add(new BigDecimal("1055.555")), sayi(sonra, "$.toplam"));
        assertEquals(sayi(once, "$.kantardaBekleyen").subtract(new BigDecimal("1234.567")), sayi(sonra, "$.kantardaBekleyen"));
        assertEquals(3, JsonPath.<Integer>read(sonra, "$.bekleyenFisSayisi"));

        mockMvc.perform(get("/api/depo/girisler?fisId=1"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].miktar").value("1055.555"))
                .andExpect(jsonPath("$[0].ureticiId").value(1))
                .andExpect(jsonPath("$[0].tarih").value(LocalDate.now(saat).minusDays(3).toString()));
    }

    @Test
    void gecmisTarihtekiStok_veSinifSuzgeci() throws Exception {
        String gun = LocalDate.now(saat).minusDays(3).toString();
        mockMvc.perform(get("/api/depo/stok?tarih=" + gun))
                .andExpect(jsonPath("$.girisSayisi").value(1))
                .andExpect(jsonPath("$.siniflar[0].kod").value("ANA_CITLAK_1"))
                .andExpect(jsonPath("$.siniflar[0].ad").value("1. Sınıf Ana Çıtlak"))
                .andExpect(jsonPath("$.bekleyenFisSayisi").value(1));
        mockMvc.perform(get("/api/depo/girisler?sinif=KAVLAK"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].fisId").value(4));
    }

    @Test
    void gecersizTarih_400() throws Exception {
        mockMvc.perform(get("/api/depo/stok?tarih=2026-13-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.alan").value("tarih"));
    }
}
