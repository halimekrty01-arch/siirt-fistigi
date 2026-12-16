package siirtfistik.api;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API'nin ayakta olduğunu bildiren uç nokta. Arayüzdeki panonun "API çalışıyor"
 * göstergesi bunu çağırır; tek komutla çalıştırmanın (K31) iki sunucuyu da
 * gerçekten bağladığını gösterir. İş kuralı içermez (K9).
 */
@RestController
class DurumController {

    @GetMapping("/api/durum")
    Map<String, String> durum() {
        return Map.of("durum", "calisiyor");
    }
}
