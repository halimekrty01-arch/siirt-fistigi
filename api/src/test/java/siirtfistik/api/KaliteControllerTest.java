package siirtfistik.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Kalite uç noktaları HTTP üzerinden. TASLAK: 4 sınıf; fiş #2, #3, #4 analizli;
 * fiş #1 (Gİ-05 örneği) bekliyor.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class KaliteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static String govde(long fisId, String sinif, String nem, String ym) {
        return """
                {"fisId":%d,"kaliteSinifiKodu":"%s","nemOrani":"%s","yabanciMaddeOrani":"%s"}
                """.formatted(fisId, sinif, nem, ym);
    }

    @Test
    void parametreler_siniflarVeAcikCarpan() throws Exception {
        mockMvc.perform(get("/api/parametreler/kalite-siniflari"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].ad").value("1. Sınıf Ana Çıtlak"))
                .andExpect(jsonPath("$[0].fiyatCarpani").value("ACIK"));
    }

    @Test
    void kabulOrnegi_gi05_ucundanUca() throws Exception {
        mockMvc.perform(post("/api/kalite-analizleri/onizleme").contentType(MediaType.APPLICATION_JSON)
                        .content(govde(1, "", "12,50", "2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tartimNeti").value("1234.567"))
                .andExpect(jsonPath("$.net").value("1055.555"));

        mockMvc.perform(post("/api/kalite-analizleri").contentType(MediaType.APPLICATION_JSON)
                        .content(govde(1, "ANA_CITLAK_1", "12,50", "2")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.analiz.nemDusumu").value("154.321"))
                .andExpect(jsonPath("$.analiz.yabanciMaddeDusumu").value("24.691"))
                .andExpect(jsonPath("$.analiz.net").value("1055.555"))
                .andExpect(jsonPath("$.fisDurumu").value("KALITE_BELIRLENDI"));

        mockMvc.perform(get("/api/kantar-fisleri/1"))
                .andExpect(jsonPath("$.durum").value("KALITE_BELIRLENDI"));
    }

    @Test
    void analizliFiseIkinciAnaliz422() throws Exception {
        mockMvc.perform(post("/api/kalite-analizleri").contentType(MediaType.APPLICATION_JSON)
                        .content(govde(2, "SINIF_2", "5", "1")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("FIS_KALITE_BEKLEMIYOR"))
                .andExpect(jsonPath("$.alan").value("fisId"));
    }

    @Test
    void bilinmeyenSinif422_vesinirDisiOran400() throws Exception {
        mockMvc.perform(post("/api/kalite-analizleri").contentType(MediaType.APPLICATION_JSON)
                        .content(govde(1, "A_PLUS", "5", "1")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.alan").value("kaliteSinifiKodu"));
        mockMvc.perform(post("/api/kalite-analizleri").contentType(MediaType.APPLICATION_JSON)
                        .content(govde(1, "SINIF_2", "120", "1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.alan").value("nemOrani"));
        mockMvc.perform(get("/api/kalite-analizleri")).andExpect(jsonPath("$.length()").value(3));
    }
}
