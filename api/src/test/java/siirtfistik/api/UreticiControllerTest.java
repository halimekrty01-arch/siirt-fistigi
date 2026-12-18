package siirtfistik.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

    // --- Gİ-02: PUT /api/ureticiler/{id} (K47) ---

    private static String guncelleme(String ad, String iban) {
        return """
                {"adSoyad":"%s","kayitTuru":"ORTAK","telefon":"0533 000 00 02","koyBolge":"Baykan","iban":%s}
                """.formatted(ad, iban == null ? "null" : "\"" + iban + "\"");
    }

    @Test
    void gi02_guncellemeKaydedilirVeEskiYeniOzetDoner() throws Exception {
        mockMvc.perform(put("/api/ureticiler/1").contentType(MediaType.APPLICATION_JSON)
                        .content(guncelleme("Ahmet Yılmaz Kaya", "TR199999900000000000001002")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uretici.adSoyad").value("Ahmet Yılmaz Kaya"))
                .andExpect(jsonPath("$.uretici.kimlikNoMaskeli").value("100******46"))
                .andExpect(jsonPath("$.uretici.ibanMaskeli").value("TR19 **** 1002"))
                .andExpect(jsonPath("$.islem.islem").value("GUNCELLENDI"))
                .andExpect(jsonPath("$.islem.alanlar[0].alan").value("adSoyad"))
                .andExpect(jsonPath("$.islem.alanlar[0].deger").value("Ahmet Yılmaz → Ahmet Yılmaz Kaya"));

        mockMvc.perform(get("/api/ureticiler/1"))
                .andExpect(jsonPath("$.adSoyad").value("Ahmet Yılmaz Kaya"))
                .andExpect(jsonPath("$.kayitTuru").value("ORTAK"));
    }

    @Test
    void gi02_ibanGonderilmezseDegismez_bosGonderilirseSilinir() throws Exception {
        mockMvc.perform(put("/api/ureticiler/1").contentType(MediaType.APPLICATION_JSON)
                        .content(guncelleme("Ahmet Yılmaz", null)))
                .andExpect(jsonPath("$.uretici.ibanMaskeli").value("TR46 **** 1001"));
        mockMvc.perform(put("/api/ureticiler/1").contentType(MediaType.APPLICATION_JSON)
                        .content(guncelleme("Ahmet Yılmaz", "")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uretici.ibanMaskeli").doesNotExist());
    }

    @Test
    void gi02_olmayanUretici404_kuralIhlali422_kimlikNo400() throws Exception {
        mockMvc.perform(put("/api/ureticiler/999").contentType(MediaType.APPLICATION_JSON)
                        .content(guncelleme("Biri", null)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.kod").value("URETICI_BULUNAMADI"));
        mockMvc.perform(put("/api/ureticiler/1").contentType(MediaType.APPLICATION_JSON)
                        .content(guncelleme("Ahmet", "TR479999900000000000001001")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.alan").value("iban"));
        mockMvc.perform(put("/api/ureticiler/1").contentType(MediaType.APPLICATION_JSON)
                        .content(guncelleme("Ahmet", null).replace("{", "{\"kimlikNo\":\"10000000528\",")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.kod").value("GECERSIZ_ISTEK"))
                .andExpect(jsonPath("$.alan").value("kimlikNo"));

        mockMvc.perform(get("/api/ureticiler/1"))   // hiçbir şey değişmedi
                .andExpect(jsonPath("$.adSoyad").value("Ahmet Yılmaz"));
    }

    /** Sözleşmenin "Dokunulmayanlar" satırı: üretici 1'in güncellenmesi diğer üreticileri değiştirmez. */
    @Test
    void gi02_guncellemeBaskaUreticilereDokunmaz() throws Exception {
        String[] digerleri = {"/api/ureticiler/2", "/api/ureticiler/3", "/api/ureticiler/4", "/api/ureticiler/5"};
        java.util.List<String> once = new java.util.ArrayList<>();
        for (String url : digerleri) {
            once.add(mockMvc.perform(get(url)).andReturn().getResponse().getContentAsString());
        }

        mockMvc.perform(put("/api/ureticiler/1").contentType(MediaType.APPLICATION_JSON)
                        .content(guncelleme("Ahmet Yılmaz Kaya", "")))
                .andExpect(status().isOk());

        for (int i = 0; i < digerleri.length; i++) {
            org.junit.jupiter.api.Assertions.assertEquals(once.get(i),
                    mockMvc.perform(get(digerleri[i])).andReturn().getResponse().getContentAsString(), digerleri[i]);
        }
    }
}
