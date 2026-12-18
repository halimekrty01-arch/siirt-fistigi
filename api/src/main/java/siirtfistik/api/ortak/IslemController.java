package siirtfistik.api.ortak;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** İşlem Günlüğü: GET /api/islemler, en yeni başta. */
@RestController
class IslemController {

    private final IslemGunlugu gunluk;

    IslemController(IslemGunlugu gunluk) {
        this.gunluk = gunluk;
    }

    @GetMapping("/api/islemler")
    List<IslemOzeti> liste() {
        return gunluk.hepsi();
    }
}
