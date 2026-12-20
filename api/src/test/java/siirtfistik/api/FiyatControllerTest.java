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
 * Fiyat uç noktaları HTTP üzerinden. TASLAK: son 3 günün fiyatları (dünün
 * Kavlak fiyatı yok); fiş #2 fiyatlandı, #3 bekliyor, #4'ün fiyatı yok.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class FiyatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /** Uygulamanın saati (K7): "bugün" testte de onun bugünü. */
    @Autowired
    private Clock saat;

    private String bugun(int gunOnce) {
        return LocalDate.now(saat).minusDays(gunOnce).toString();
    }

    private static String fiyatGovdesi(String tarih, String sinif, String fiyat) {
        return """
                {"tarih":"%s","kaliteSinifiKodu":"%s","birimFiyat":"%s"}
                """.formatted(tarih, sinif, fiyat);
    }

    @Test
    void fiyatGir_virgulluKabul_ikinciFiyatReddedilir() throws Exception {
        mockMvc.perform(post("/api/gunluk-fiyatlar").contentType(MediaType.APPLICATION_JSON)
                        .content(fiyatGovdesi(bugun(0), "ANA_CITLAK_1", "287,25")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fiyat.birimFiyat").value("287.25"))
                .andExpect(jsonPath("$.islem.model").value("GunlukFiyat"));

        mockMvc.perform(post("/api/gunluk-fiyatlar").contentType(MediaType.APPLICATION_JSON)
                        .content(fiyatGovdesi(bugun(0), "ANA_CITLAK_1", "290")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("FIYAT_ZATEN_GIRILMIS"))
                .andExpect(jsonPath("$.alan").value("tarih"));

        mockMvc.perform(get("/api/gunluk-fiyatlar").param("tarih", bugun(0)))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].birimFiyat").value("287.25"));
    }

    @Test
    void gi09_fiyatBicimi_400AlaninaDoner() throws Exception {
        for (String hatali : new String[] {"0", "-0,01", "285,505", "1.250,50", ""}) {
            mockMvc.perform(post("/api/gunluk-fiyatlar").contentType(MediaType.APPLICATION_JSON)
                            .content(fiyatGovdesi(bugun(0), "ANA_CITLAK_1", hatali)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.alan").value("birimFiyat"));
        }
        mockMvc.perform(post("/api/gunluk-fiyatlar").contentType(MediaType.APPLICATION_JSON)
                        .content(fiyatGovdesi("18.12.2026", "ANA_CITLAK_1", "285,50")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.alan").value("tarih"));
    }

    @Test
    void bekleyenler_onizlemeVeFiyatYok() throws Exception {
        mockMvc.perform(get("/api/fis-fiyatlari/bekleyenler"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].fisId").value(3))
                .andExpect(jsonPath("$[0].onizleme.birimFiyat").value("250.50"))
                .andExpect(jsonPath("$[0].hata").doesNotExist())
                .andExpect(jsonPath("$[1].fisId").value(4))
                .andExpect(jsonPath("$[1].onizleme").doesNotExist())
                .andExpect(jsonPath("$[1].hata.kod").value("FIYAT_BULUNAMADI"));
    }

    @Test
    void fiyatlandir_ucundanUca_sonraFiyatGirilinceFis4() throws Exception {
        mockMvc.perform(post("/api/fis-fiyatlari").contentType(MediaType.APPLICATION_JSON).content("{\"fisId\":3}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fiyat.fiyatTarihi").value(bugun(2)))
                .andExpect(jsonPath("$.fisDurumu").value("FIYATLANDI"))
                .andExpect(jsonPath("$.islem.model").value("FisFiyati"));
        mockMvc.perform(get("/api/kantar-fisleri/3")).andExpect(jsonPath("$.durum").value("FIYATLANDI"));

        mockMvc.perform(post("/api/fis-fiyatlari").contentType(MediaType.APPLICATION_JSON).content("{\"fisId\":3}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("FIS_FIYAT_BEKLEMIYOR"));

        mockMvc.perform(post("/api/fis-fiyatlari").contentType(MediaType.APPLICATION_JSON).content("{\"fisId\":4}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("FIYAT_BULUNAMADI"))
                .andExpect(jsonPath("$.alan").value("fisId"));

        mockMvc.perform(post("/api/gunluk-fiyatlar").contentType(MediaType.APPLICATION_JSON)
                .content(fiyatGovdesi(bugun(1), "KAVLAK", "211,00"))).andExpect(status().isCreated());
        mockMvc.perform(post("/api/fis-fiyatlari").contentType(MediaType.APPLICATION_JSON).content("{\"fisId\":4}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fiyat.birimFiyat").value("211.00"));

        mockMvc.perform(get("/api/fis-fiyatlari")).andExpect(jsonPath("$.length()").value(3));
        mockMvc.perform(get("/api/fis-fiyatlari/bekleyenler")).andExpect(jsonPath("$.length()").value(0));
    }
}
