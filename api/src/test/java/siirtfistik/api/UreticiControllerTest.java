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
 * Üretici uç noktaları HTTP üzerinden. Her test temiz bağlamla başlar
 * (DirtiesContext): bellekteki kayıtlar testler arasında taşınmasın.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class UreticiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static String govde(String kimlik, String iban) {
        return """
                {"adSoyad":"Test Üretici","kimlikNo":"%s","kayitTuru":"URETICI",
                 "telefon":"0532 111 22 33","koyBolge":"Şirvan","iban":%s}
                """.formatted(kimlik, iban == null ? "null" : "\"" + iban + "\"");
    }

    @Test
    void taslakUreticilerYuklenirVeMaskeliListelenir() throws Exception {
        mockMvc.perform(get("/api/ureticiler"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].kimlikNoMaskeli").value("100******46"))
                .andExpect(jsonPath("$[0].ibanMaskeli").value("TR46 **** 1001"));
    }

    @Test
    void gecerliUreticiEklenirVeIslemOzetiDoner() throws Exception {
        mockMvc.perform(post("/api/ureticiler").contentType(MediaType.APPLICATION_JSON)
                        .content(govde("10000000528", null)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.uretici.id").value(6))
                .andExpect(jsonPath("$.uretici.telefon").value("0532 111 22 33"))
                .andExpect(jsonPath("$.islem.model").value("Uretici"))
                .andExpect(jsonPath("$.islem.islem").value("EKLENDI"));

        mockMvc.perform(get("/api/islemler"))
                .andExpect(jsonPath("$[0].kayitId").value(6));
    }

    @Test
    void hataliTcAlanAdiyla422Doner() throws Exception {
        mockMvc.perform(post("/api/ureticiler").contentType(MediaType.APPLICATION_JSON)
                        .content(govde("10000000147", null)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("TC_KIMLIK_NO_GECERSIZ"))
                .andExpect(jsonPath("$.alan").value("kimlikNo"));
    }

    @Test
    void kayitliKimlikIkinciKezEklenemez() throws Exception {
        mockMvc.perform(post("/api/ureticiler").contentType(MediaType.APPLICATION_JSON)
                        .content(govde("10000000146", null)))   // taslak Ahmet Yılmaz
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("KIMLIK_NO_ZATEN_KAYITLI"));
    }

    @Test
    void bilinmeyenKayitTuru400Doner() throws Exception {
        mockMvc.perform(post("/api/ureticiler").contentType(MediaType.APPLICATION_JSON)
                        .content(govde("10000000528", null).replace("URETICI", "KOMISYONCU")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.alan").value("kayitTuru"));
    }

    @Test
    void olmayanUretici404Doner() throws Exception {
        mockMvc.perform(get("/api/ureticiler/999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.kod").value("URETICI_BULUNAMADI"));
    }
}
