package siirtfistik.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Kalıcılık (K43): aynı veritabanı dosyasıyla uygulama iki kez açılır (her
 * testten sonra bağlam kapanır). İlk açılışta TASLAK yüklenir ve bir üretici
 * eklenir; ikinci açılışta o üretici durur ve TASLAK ikinci kez yüklenmez.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class KaliciVeritabaniTest {

    private static final Path DOSYA = geciciDosya();

    @Autowired
    private MockMvc mockMvc;

    private static Path geciciDosya() {
        try {
            Path klasor = Files.createTempDirectory("siirtfistik-kalici");
            klasor.toFile().deleteOnExit();
            return klasor.resolve("deneme.db");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @DynamicPropertySource
    static void veritabani(DynamicPropertyRegistry ayar) {
        ayar.add("siirtfistik.veritabani", DOSYA::toString);
    }

    @Test
    @Order(1)
    void ilkAcilis_taslakYuklenir_ureticiEklenir() throws Exception {
        mockMvc.perform(get("/api/ureticiler")).andExpect(jsonPath("$.length()").value(5));
        mockMvc.perform(post("/api/ureticiler").contentType(MediaType.APPLICATION_JSON).content("""
                {"adSoyad":"Kalıcı Üretici","kimlikNo":"10000000528","kayitTuru":"URETICI",
                 "telefon":null,"koyBolge":null,"iban":null}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.uretici.id").value(6));
    }

    @Test
    @Order(2)
    void ikinciAcilis_kayitDurur_taslakTekrarYuklenmez() throws Exception {
        mockMvc.perform(get("/api/ureticiler"))
                .andExpect(jsonPath("$.length()").value(6))
                .andExpect(jsonPath("$[5].adSoyad").value("Kalıcı Üretici"));
        mockMvc.perform(get("/api/kantar-fisleri")).andExpect(jsonPath("$.length()").value(7));
    }
}
