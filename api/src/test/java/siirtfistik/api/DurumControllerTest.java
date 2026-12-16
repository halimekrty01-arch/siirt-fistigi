package siirtfistik.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** /api/durum uç noktasının HTTP üzerinden yanıt verdiğini doğrular (MockMvc). */
@SpringBootTest
@AutoConfigureMockMvc
class DurumControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void durum_calisiyorDoner() throws Exception {
        mockMvc.perform(get("/api/durum"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.durum").value("calisiyor"));
    }
}
