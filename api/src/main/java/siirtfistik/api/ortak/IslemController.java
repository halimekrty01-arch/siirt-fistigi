package siirtfistik.api.ortak;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * İşlem Günlüğü: {@code GET /api/islemler}, en yeni başta (K55: kalıcı).
 * İsteğe bağlı süzgeçler {@code yapan}, {@code model}; {@code enFazla}
 * 1–{@value IslemGunlugu#EN_COK} (varsayılan {@value IslemGunlugu#VARSAYILAN_SINIR}).
 */
@RestController
class IslemController {

    private final IslemGunlugu gunluk;

    IslemController(IslemGunlugu gunluk) {
        this.gunluk = gunluk;
    }

    @GetMapping("/api/islemler")
    List<IslemOzeti> liste(@RequestParam(required = false) String yapan, @RequestParam(required = false) String model,
            @RequestParam(required = false) String enFazla) {
        int sinir = IslemGunlugu.VARSAYILAN_SINIR;
        if (enFazla != null) {
            try {
                sinir = Integer.parseInt(enFazla.strip());
            } catch (NumberFormatException e) {
                throw new GecersizIstek("enFazla", "enFazla bir tam sayı olmalı.");
            }
            if (sinir < 1 || sinir > IslemGunlugu.EN_COK) {
                throw new GecersizIstek("enFazla", "enFazla 1 ile " + IslemGunlugu.EN_COK + " arasında olmalı.");
            }
        }
        return gunluk.sorgula(yapan, model, sinir);
    }
}
