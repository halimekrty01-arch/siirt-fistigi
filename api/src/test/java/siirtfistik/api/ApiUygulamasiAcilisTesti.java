package siirtfistik.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Duman testi: Spring uygulama bağlamı hatasız ayağa kalkıyor mu?
 * Yapılandırma hatalarını (eksik bağımlılık, çakışan bean) gizli kabul
 * testlerinden önce burada yakalar.
 */
@SpringBootTest
class ApiUygulamasiAcilisTesti {

    @Test
    void uygulamaBaglamiAcilir() {
        // Bağlam açılamazsa Spring testi zaten başarısız sayar; gövde boş.
    }
}
