package siirtfistik.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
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

/**
 * Uygulama gece 00:30'da açılırsa da TASLAK'taki "bugünkü iki fiş" bugündür.
 * Önceden bu fişler "açılıştan 2 ve 1 saat önce" yazılıyordu ve gece 02:00'den
 * önce açılışta düne düşüyordu; günün saatine göre kırılan testler buradan
 * çıktı (2026-12-20, gece yarısından sonra başlayan tam derleme).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(GeceYarisiTaslakTest.GeceSaati.class)
@DirtiesContext
class GeceYarisiTaslakTest {

    @TestConfiguration
    static class GeceSaati {
        @Bean
        @Primary
        AyarlanabilirSaat geceSaati() {
            return new AyarlanabilirSaat(LocalDateTime.of(2026, 9, 10, 0, 30));
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void gece0030Acilista_bugunkuIkiFisBugundur() throws Exception {
        mockMvc.perform(post("/api/kantar-fisleri").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ureticiId\":2,\"brut\":\"100\",\"dara\":\"1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ayniGunOncekiTartimSayisi").value(2));
    }
}
