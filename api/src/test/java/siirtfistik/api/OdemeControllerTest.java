package siirtfistik.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Ödeme uç noktaları HTTP üzerinden (K39). TASLAK: fiş #2 (üretici 2) fiyatlandı;
 * fiş #3 (üretici 3) kalite belirlendi, fiyat bekliyor; üretici 3'ün 2500,50 TL
 * avansı var; bugünkü kesintiler: stopaj %2, borsa %0,30, Bağ-Kur %1.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class OdemeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private String getir(String url) throws Exception {
        return mockMvc.perform(get(url)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    private static BigDecimal sayi(String json, String yol) {
        return new BigDecimal(JsonPath.<String>read(json, yol));
    }

    @Test
    void onizleme_kaydetmez_dokumSatirlariNetOdemeyeEsit() throws Exception {
        String fiyat = getir("/api/fis-fiyatlari?fisId=2");
        String d = getir("/api/odemeler/onizleme?ureticiId=2");

        assertEquals(sayi(fiyat, "$[0].tutar"), sayi(d, "$.odemeBrutu"));
        assertEquals(3, JsonPath.<Integer>read(d, "$.kesintiler.length()"));
        assertEquals(0, JsonPath.<Integer>read(d, "$.avansMahsuplari.length()"));
        assertEquals(sayi(d, "$.netOdeme"),
                sayi(d, "$.odemeBrutu").subtract(sayi(d, "$.kesintiToplami")).subtract(sayi(d, "$.mahsupToplami")));

        mockMvc.perform(get("/api/odemeler")).andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/api/odemeler/bekleyen-fisler?ureticiId=2"))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].neden").value("Kalite analizi yapılmadı (Kalite ekranı)"));
    }

    @Test
    void odeme_avansMahsupEdilir_fisKapanir_ikinciKezOdenmez() throws Exception {
        mockMvc.perform(get("/api/ureticiler/3/hesap-ozeti"))
                .andExpect(jsonPath("$.odenecekFisSayisi").value(0))
                .andExpect(jsonPath("$.bekleyenFisSayisi").value(1))
                .andExpect(jsonPath("$.netOdeme").doesNotExist());
        mockMvc.perform(post("/api/fis-fiyatlari").contentType(MediaType.APPLICATION_JSON).content("{\"fisId\":3}"))
                .andExpect(status().isCreated());

        String y = mockMvc.perform(post("/api/odemeler").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ureticiId\":3}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.odeme.durum").value("HESAPLANDI"))
                .andExpect(jsonPath("$.odeme.fisler[0].fisId").value(3))
                .andExpect(jsonPath("$.odeme.avansMahsuplari[0].tutar").value("2500.50"))
                .andExpect(jsonPath("$.islem.model").value("Odeme"))
                .andReturn().getResponse().getContentAsString();
        assertEquals(0, sayi(y, "$.odeme.netOdeme").compareTo(sayi(y, "$.odeme.odemeBrutu")
                .subtract(JsonPath.<List<String>>read(y, "$.odeme.kesintiler[*].tutar").stream()
                        .map(BigDecimal::new).reduce(BigDecimal.ZERO, BigDecimal::add))
                .subtract(new BigDecimal("2500.50"))));

        mockMvc.perform(get("/api/ureticiler/3/avans-durumu"))
                .andExpect(jsonPath("$.acikAvansToplami").value("0.00"))
                .andExpect(jsonPath("$.mahsupEdilen").value("2500.50"));
        mockMvc.perform(post("/api/odemeler").contentType(MediaType.APPLICATION_JSON).content("{\"ureticiId\":3}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("ODENECEK_FIS_YOK"))
                .andExpect(jsonPath("$.alan").value("ureticiId"));
        mockMvc.perform(get("/api/odemeler?ureticiId=3")).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void ureticisizIstek_400() throws Exception {
        mockMvc.perform(post("/api/odemeler").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.alan").value("ureticiId"));
    }

    /** Sözleşmenin "Dokunulmayanlar" satırı: üretici 2'ye ödeme, üretici 3'ün hiçbir kaydına dokunmaz. */
    @Test
    void odeme_baskaUreticininKayitlarinaDokunmaz() throws Exception {
        String[] baskasi = {"/api/kantar-fisleri?ureticiId=3", "/api/ureticiler/3/avans-durumu",
            "/api/ureticiler/3/hesap-ozeti", "/api/odemeler/bekleyen-fisler?ureticiId=3", "/api/ureticiler/3"};
        List<String> once = new java.util.ArrayList<>();
        for (String url : baskasi) {
            once.add(getir(url));
        }

        mockMvc.perform(post("/api/odemeler").contentType(MediaType.APPLICATION_JSON).content("{\"ureticiId\":2}"))
                .andExpect(status().isCreated());

        for (int i = 0; i < baskasi.length; i++) {
            assertEquals(once.get(i), getir(baskasi[i]), baskasi[i]);
        }
    }
}
