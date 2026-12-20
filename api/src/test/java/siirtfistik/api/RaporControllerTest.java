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
 * Raporlar HTTP üzerinden (K41). TASLAK: 7 fiş (son 3 gün + bugün); fiş #2
 * fiyatlandı; üretici 3'ün 2500,50 TL avansı (10 gün önce).
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class RaporControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /** Uygulamanın saati (K7): "bugün" testte de onun bugünü. */
    @Autowired
    private Clock saat;

    private String gun(int gunOnce) {
        return LocalDate.now(saat).minusDays(gunOnce).toString();
    }

    @Test
    void gunlukAlim_teslimGunlerine_kalitesizFisKesinNeteGirmez() throws Exception {
        mockMvc.perform(get("/api/raporlar/gunluk-alim?baslangic=" + gun(3) + "&bitis=" + gun(0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gunler.length()").value(4))
                .andExpect(jsonPath("$.gunler[0].gun").value(gun(3)))
                .andExpect(jsonPath("$.gunler[0].toplam.fisSayisi").value(2))
                .andExpect(jsonPath("$.gunler[0].toplam.kaliteliFisSayisi").value(1))
                .andExpect(jsonPath("$.gunler[0].toplam.fiyatliFisSayisi").value(1))
                .andExpect(jsonPath("$.toplam.fisSayisi").value(7))
                .andExpect(jsonPath("$.toplam.kaliteliFisSayisi").value(3));
    }

    @Test
    void ureticiDokumu_ve_kesintiOzeti_odemedenSonra() throws Exception {
        mockMvc.perform(post("/api/fis-fiyatlari").contentType(MediaType.APPLICATION_JSON).content("{\"fisId\":3}"))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/odemeler").contentType(MediaType.APPLICATION_JSON).content("{\"ureticiId\":3}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/raporlar/uretici-dokumu?ureticiId=3&baslangic=" + gun(30) + "&bitis=" + gun(0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teslimatlar.length()").value(1))
                .andExpect(jsonPath("$.teslimatlar[0].durum").value("ODEMEYE_HAZIR"))
                .andExpect(jsonPath("$.avansToplami").value("2500.50"))
                .andExpect(jsonPath("$.odemeler.length()").value(1))
                .andExpect(jsonPath("$.mahsupToplami").value("2500.50"));

        mockMvc.perform(get("/api/raporlar/kesinti-ozeti?baslangic=" + gun(0) + "&bitis=" + gun(0)))
                .andExpect(jsonPath("$.odemeSayisi").value(1))
                .andExpect(jsonPath("$.turler.length()").value(3))
                .andExpect(jsonPath("$.turler[0].odemeSayisi").value(1));
        mockMvc.perform(get("/api/raporlar/kesinti-ozeti?baslangic=" + gun(5) + "&bitis=" + gun(1)))
                .andExpect(jsonPath("$.odemeSayisi").value(0))
                .andExpect(jsonPath("$.kesintiToplami").value("0.00"));
    }

    @Test
    void donemTersse_422_bitisAlaninda_olmayanUretici422() throws Exception {
        mockMvc.perform(get("/api/raporlar/gunluk-alim?baslangic=" + gun(0) + "&bitis=" + gun(1)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("RAPOR_TARIHLERI_GECERSIZ"))
                .andExpect(jsonPath("$.alan").value("bitis"));
        mockMvc.perform(get("/api/raporlar/uretici-dokumu?ureticiId=99"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("URETICI_BULUNAMADI"));
    }
}
