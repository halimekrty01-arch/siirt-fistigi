package siirtfistik.cekirdek.isakislari;

import java.time.LocalDate;
import java.util.Objects;
import siirtfistik.cekirdek.degerler.BirimFiyat;

/** "Günlük fiyat gir" iş akışının girdisi. Fiyatın biçimi (> 0, ≤ 2 ondalık) {@link BirimFiyat}'ta denetlenir. */
public record YeniGunlukFiyat(LocalDate tarih, String kaliteSinifiKodu, BirimFiyat birimFiyat) {

    public YeniGunlukFiyat {
        Objects.requireNonNull(tarih, "tarih");
        Objects.requireNonNull(birimFiyat, "birimFiyat");
    }
}
