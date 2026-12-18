package siirtfistik.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Hata yanıtları tek biçimde: {@code {kod, mesaj, alan}} (K33, K46). Bu testler
 * API sözleşmesinde "bilinen tutarsızlık" diye ölçülen durumların giderildiğini
 * gösterir.
 */
@SpringBootTest
@AutoConfigureMockMvc
class HataYanitlariTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void eksikSorguParametresi_400_alanParametreAdi() throws Exception {
        mockMvc.perform(get("/api/odemeler/onizleme"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.kod").value("GECERSIZ_ISTEK"))
                .andExpect(jsonPath("$.alan").value("ureticiId"));
    }

    @Test
    void sayiOlmayanParametre_400_alanParametreAdi() throws Exception {
        mockMvc.perform(get("/api/odemeler/onizleme?ureticiId=abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.kod").value("GECERSIZ_ISTEK"))
                .andExpect(jsonPath("$.alan").value("ureticiId"));
        mockMvc.perform(get("/api/ureticiler/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.kod").value("GECERSIZ_ISTEK"))
                .andExpect(jsonPath("$.alan").value("id"));
    }

    /** Adresteki kayıt yok: 404, ama gövdede kod var (S31, A seçeneği). */
    @Test
    void detaydaOlmayanKayit_404_koduyla() throws Exception {
        mockMvc.perform(get("/api/ureticiler/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.kod").value("URETICI_BULUNAMADI"))
                .andExpect(jsonPath("$.alan").doesNotExist());
        mockMvc.perform(get("/api/kantar-fisleri/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.kod").value("FIS_BULUNAMADI"));
    }

    /** Olmayan üretici için hesap yapılmaz: "0 TL" ya da boş liste değil, 422. */
    @Test
    void olmayanUreticiIcinHesap_422() throws Exception {
        mockMvc.perform(get("/api/ureticiler/999/avans-durumu"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("URETICI_BULUNAMADI"));
        mockMvc.perform(get("/api/odemeler/bekleyen-fisler?ureticiId=999"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.kod").value("URETICI_BULUNAMADI"));
    }

    /** Liste süzgeci değişmedi: "bu üreticinin fişleri" boş olabilir (K46). */
    @Test
    void listeSuzgeci_olmayanUreticiIcinBosListe() throws Exception {
        mockMvc.perform(get("/api/kantar-fisleri?ureticiId=999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
