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

/** Kantar uç noktaları HTTP üzerinden; her test temiz bağlamla (TASLAK: 7 fiş). */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class KantarControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static String govde(Object ureticiId, String brut, String dara) {
        return """
                {"ureticiId":%s,"brut":"%s","dara":"%s","plakaVeyaPartiNo":"56 ZZ 999"}
                """.formatted(ureticiId, brut, dara);
    }

    @Test
    void kabulOrnegi_fisKaliteBekliyorOlarakKaydedilir() throws Exception {
        mockMvc.perform(post("/api/kantar-fisleri").contentType(MediaType.APPLICATION_JSON)
                        .content(govde(1, "1250,500", "15.933")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fis.id").value(8))
                .andExpect(jsonPath("$.fis.tartimNeti").value("1234.567"))
                .andExpect(jsonPath("$.fis.durum").value("KALITE_BEKLIYOR"))
                .andExpect(jsonPath("$.fis.durumGecmisi.length()").value(2))
                .andExpect(jsonPath("$.islem.model").value("KantarFisi"));

        mockMvc.perform(get("/api/kantar-fisleri").param("ureticiId", "1"))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(8));   // en yeni başta
    }

    @Test
    void ayniGunUcuncuTartimSayilir() throws Exception {
        // TASLAK: Fatma Kaya'nın (2) bugün iki fişi var.
        mockMvc.perform(post("/api/kantar-fisleri").contentType(MediaType.APPLICATION_JSON)
                        .content(govde(2, "100", "1")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ayniGunOncekiTartimSayisi").value(2));
    }

    @Test
    void gi22_daraBruttenBuyukse422VeFisEklenmez() throws Exception {
        mockMvc.perform(post("/api/kantar-fisleri").contentType(MediaType.APPLICATION_JSON)
                        .content(govde(1, "100", "150")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("DARA_BRUTTEN_BUYUK_VEYA_ESIT"))
                .andExpect(jsonPath("$.alan").value("dara"));

        mockMvc.perform(get("/api/kantar-fisleri")).andExpect(jsonPath("$.length()").value(7));
    }

    @Test
    void kayitsizUretici422() throws Exception {
        mockMvc.perform(post("/api/kantar-fisleri").contentType(MediaType.APPLICATION_JSON)
                        .content(govde(99, "100", "1")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.alan").value("ureticiId"));
    }

    @Test
    void onizlemeHesaplarAmaKaydetmez() throws Exception {
        mockMvc.perform(post("/api/kantar-fisleri/onizleme").contentType(MediaType.APPLICATION_JSON)
                        .content(govde(2, "1250.5", "15.933")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tartimNeti").value("1234.567"))
                .andExpect(jsonPath("$.bugunkuTartimSayisi").value(2));

        mockMvc.perform(get("/api/kantar-fisleri")).andExpect(jsonPath("$.length()").value(7));
    }

    @Test
    void onizleme_agirlikBossaYalnizBugunkuSayi() throws Exception {
        mockMvc.perform(post("/api/kantar-fisleri/onizleme").contentType(MediaType.APPLICATION_JSON)
                        .content(govde(2, "", "")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tartimNeti").doesNotExist())
                .andExpect(jsonPath("$.bugunkuTartimSayisi").value(2));
    }

    @Test
    void sayiOlmayanAgirlik400() throws Exception {
        mockMvc.perform(post("/api/kantar-fisleri").contentType(MediaType.APPLICATION_JSON)
                        .content(govde(1, "1.250,5", "10")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.alan").value("brut"));
        mockMvc.perform(post("/api/kantar-fisleri").contentType(MediaType.APPLICATION_JSON)
                        .content(govde(1, "100.1234", "10")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.alan").value("brut"));
    }
}
