package siirtfistik.api.ortak;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/** Yedek uç noktaları (K56): yalnız Yönetici, ayar kapalıyken de; indirme günlüğe yazılır. */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class YedekApiTest {

    private static final String CEREZ = "SIIRTFISTIK_OTURUM";

    @Autowired
    private MockMvc mockMvc;

    private Cookie giris(String ad) throws Exception {
        String deger = mockMvc.perform(post("/api/oturum").contentType(MediaType.APPLICATION_JSON)
                .content("{\"kullaniciAdi\":\"" + ad + "\",\"parola\":\"" + ad + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getCookie(CEREZ).getValue();
        return new Cookie(CEREZ, deger);
    }

    @Test
    void oturumsuz401_yoneticiOlmayan403() throws Exception {
        mockMvc.perform(get("/api/yedekler")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.kod").value("OTURUM_GEREKLI"));
        mockMvc.perform(get("/api/yedekler/simdi").cookie(giris("muhasebe"))).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.kod").value("YETKI_YOK"));
    }

    @Test
    void yonetici_anlikYedekIndirir_sqliteDosyasi_gunlugeYazilir() throws Exception {
        Cookie y = giris("yonetici");
        mockMvc.perform(get("/api/yedekler").cookie(y)).andExpect(status().isOk())
                .andExpect(jsonPath("$.otomatik").value(false))
                .andExpect(jsonPath("$.yedekler.length()").value(0));
        byte[] icerik = mockMvc.perform(get("/api/yedekler/simdi").cookie(y))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/vnd.sqlite3"))
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.startsWith("attachment; filename=\"siirtfistik-")))
                .andReturn().getResponse().getContentAsByteArray();
        assertEquals("SQLite format 3", new String(Arrays.copyOf(icerik, 15), StandardCharsets.US_ASCII));
        mockMvc.perform(get("/api/islemler?model=Yedek").cookie(y)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].islem").value("ANLIK_YEDEK_INDIRILDI"))
                .andExpect(jsonPath("$[0].yapan").value("yonetici"));
    }

    @Test
    void olmayanYedek404() throws Exception {
        mockMvc.perform(get("/api/yedekler/siirtfistik-2020-01-01.db").cookie(giris("yonetici")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.kod").value("YEDEK_BULUNAMADI"))
                .andExpect(jsonPath("$.alan").doesNotExist());
    }
}
