package siirtfistik.cekirdek.model;

import java.time.LocalDate;
import java.util.Objects;
import siirtfistik.cekirdek.degerler.BirimFiyat;

/**
 * Bir gün ve kalite sınıfı için birim fiyat (Gİ-09). İngilizce: DailyPrice.
 *
 * <p>VARSAYIM (DOĞRULANMALI) — S6: fiyat kalite sınıfına bağlıdır
 * (tarih + sınıf → fiyat). Saat yok: günde tek fiyat (S7); gün içi değişim AÇIK (S16).
 */
public record GunlukFiyat(LocalDate tarih, String kaliteSinifiKodu, BirimFiyat birimFiyat) {

    public GunlukFiyat {
        Objects.requireNonNull(tarih, "tarih");
        Objects.requireNonNull(kaliteSinifiKodu, "kaliteSinifiKodu");
        Objects.requireNonNull(birimFiyat, "birimFiyat");
    }
}
