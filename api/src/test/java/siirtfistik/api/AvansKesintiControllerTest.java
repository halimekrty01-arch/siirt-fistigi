package siirtfistik.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
 * Avans ve kesinti uç noktaları HTTP üzerinden. TASLAK: stopaj %2, Bağ-Kur %1,
 * borsa tescil %0,20 → 30 gün önce %0,30; avanslar: üretici 1 (6000 + 4000),
 * üretici 3 (2500,50).
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AvansKesintiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /** Uygulamanın saati (K7): "bugün" testte de onun bugünü. */
    @Autowired
    private Clock saat;

    private String gun(int gunOnce) {
        return LocalDate.now(saat).minusDays(gunOnce).toString();
    }

    private static String json(String... ciftler) {
        StringBuilder s = new StringBuilder("{");
        for (int i = 0; i < ciftler.length; i += 2) {
            s.append(i == 0 ? "" : ",").append('"').append(ciftler[i]).append("\":").append(ciftler[i + 1]);
        }
        return s.append('}').toString();
    }

    @Test
    void avans_kaydedilir_acikToplamArtar_kurallar422ve400() throws Exception {
        mockMvc.perform(get("/api/ureticiler/1/avans-durumu"))
                .andExpect(jsonPath("$.acikAvansToplami").value("10000.00"));

        mockMvc.perform(post("/api/avanslar").contentType(MediaType.APPLICATION_JSON)
                        .content(json("ureticiId", "1", "verilisTarihi", "\"" + gun(0) + "\"", "tutar", "\"1500,25\"")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.avans.tutar").value("1500.25"))
                .andExpect(jsonPath("$.islem.model").value("Avans"));
        mockMvc.perform(get("/api/ureticiler/1/avans-durumu"))
                .andExpect(jsonPath("$.acikAvansToplami").value("11500.25"))
                .andExpect(jsonPath("$.avansSayisi").value(3));

        mockMvc.perform(post("/api/avanslar").contentType(MediaType.APPLICATION_JSON)
                        .content(json("ureticiId", "1", "verilisTarihi", "\"" + gun(-1) + "\"", "tutar", "\"100\"")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("AVANS_TARIHI_GELECEKTE"))
                .andExpect(jsonPath("$.alan").value("verilisTarihi"));
        mockMvc.perform(post("/api/avanslar").contentType(MediaType.APPLICATION_JSON)
                        .content(json("ureticiId", "1", "verilisTarihi", "\"" + gun(0) + "\"", "tutar", "\"0\"")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.alan").value("tutar"));
        mockMvc.perform(post("/api/avanslar").contentType(MediaType.APPLICATION_JSON)
                        .content(json("ureticiId", "1", "verilisTarihi", "\"" + gun(0) + "\"", "tutar", "\"10,505\"")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.alan").value("tutar"));
    }

    @Test
    void kabulOrnegi_gi14_onizleme_brutUzerindenVeOdemeGunuOrani() throws Exception {
        // Bugün: stopaj %2 + borsa %0,30 + Bağ-Kur %1 = 2.000 + 300 + 1.000
        mockMvc.perform(post("/api/kesintiler/onizleme").contentType(MediaType.APPLICATION_JSON)
                        .content(json("brut", "\"100000\"", "tarih", "\"" + gun(0) + "\"")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.satirlar.length()").value(3))
                .andExpect(jsonPath("$.satirlar[1].tur").value("Borsa tescil ücreti"))
                .andExpect(jsonPath("$.satirlar[1].tutar").value("300.00"))
                .andExpect(jsonPath("$.toplam").value("3300.00"))
                .andExpect(jsonPath("$.kalan").value("96700.00"));
        // Değişimden önceki gün: borsa %0,20
        mockMvc.perform(post("/api/kesintiler/onizleme").contentType(MediaType.APPLICATION_JSON)
                        .content(json("brut", "\"100000\"", "tarih", "\"" + gun(31) + "\"")))
                .andExpect(jsonPath("$.satirlar[1].tutar").value("200.00"));
        mockMvc.perform(post("/api/kesintiler/onizleme").contentType(MediaType.APPLICATION_JSON)
                        .content(json("brut", "\"-1\"", "tarih", "\"" + gun(0) + "\"")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.alan").value("brut"));
    }

    @Test
    void kabulOrnegi_gi13_cakismaReddedilir_bitirSonraYeniOran() throws Exception {
        mockMvc.perform(post("/api/parametreler/kesintiler").contentType(MediaType.APPLICATION_JSON)
                        .content(json("tur", "\"bağ-kur\"", "oran", "\"1,5\"", "baslangic", "\"" + gun(0) + "\"", "bitis", "\"\"")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("KESINTI_TARIH_CAKISMASI"))
                .andExpect(jsonPath("$.alan").value("baslangic"));

        mockMvc.perform(post("/api/parametreler/kesintiler/4/bitir").contentType(MediaType.APPLICATION_JSON)
                        .content(json("bitis", "\"" + gun(1) + "\"")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.parametre.bitis").value(gun(1)))
                .andExpect(jsonPath("$.islem.islem").value("GUNCELLENDI"));
        mockMvc.perform(post("/api/parametreler/kesintiler/4/bitir").contentType(MediaType.APPLICATION_JSON)
                        .content(json("bitis", "\"" + gun(0) + "\"")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("KESINTI_ZATEN_BITMIS"));

        mockMvc.perform(post("/api/parametreler/kesintiler").contentType(MediaType.APPLICATION_JSON)
                        .content(json("tur", "\"Bağ-Kur\"", "oran", "\"1,5\"", "baslangic", "\"" + gun(0) + "\"", "bitis", "null")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.parametre.oran").value("1.50"))
                .andExpect(jsonPath("$.parametre.bitis").doesNotExist());

        mockMvc.perform(get("/api/parametreler/kesintiler")).andExpect(jsonPath("$.length()").value(5));
        mockMvc.perform(post("/api/kesintiler/onizleme").contentType(MediaType.APPLICATION_JSON)
                        .content(json("brut", "\"1000\"", "tarih", "\"" + gun(0) + "\"")))
                .andExpect(jsonPath("$.toplam").value("38.00"));
    }
}
