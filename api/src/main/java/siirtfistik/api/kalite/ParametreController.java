package siirtfistik.api.kalite;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import siirtfistik.cekirdek.kayitlar.IKaliteSinifiKayitlari;

/**
 * "Kurallar / Parametreler": kalite sınıfı listesi (K36). Şimdilik yalnızca
 * okunur; düzenleme ekranı ayrı adım.
 *
 * <p>fiyatCarpani ve sinifaOzguFire her zaman "ACIK" döner: bu kurallar
 * bilinmiyor (S6) ve hiçbir hesapta kullanılmıyor. Alanı göstermek, sorunun
 * açık olduğunu ekranda görünür kılar (K26).
 */
@RestController
class ParametreController {

    record KaliteSinifiYaniti(String kod, String ad, boolean aktif, String fiyatCarpani, String sinifaOzguFire) {
    }

    private final IKaliteSinifiKayitlari siniflar;

    ParametreController(IKaliteSinifiKayitlari siniflar) {
        this.siniflar = siniflar;
    }

    @GetMapping("/api/parametreler/kalite-siniflari")
    List<KaliteSinifiYaniti> kaliteSiniflari() {
        return siniflar.hepsi().stream()
                .map(s -> new KaliteSinifiYaniti(s.kod(), s.ad(), s.aktif(), "ACIK", "ACIK"))
                .toList();
    }
}
