package siirtfistik.cekirdek.model;

import java.util.Objects;
import java.util.Optional;
import siirtfistik.cekirdek.degerler.Iban;
import siirtfistik.cekirdek.degerler.KimlikNo;
import siirtfistik.cekirdek.degerler.Telefon;

/**
 * Fıstık getiren üretici (Gİ-01). İngilizce: Producer.
 *
 * <p>{@code id} sistemin verdiği teknik numaradır. Üreticiyi iş anlamında
 * {@code kimlikNo} tanımlar ve benzersizdir — VARSAYIM (DOĞRULANMALI), S3.
 *
 * <p>VARSAYIM (DOĞRULANMALI) — S21: telefon, köy/bölge ve IBAN isteğe bağlıdır
 * (nakit ödeme alan üreticinin IBAN'ı olmayabilir). Kimin hangi alanı
 * görebileceği AÇIK; listelerde kimlik ve IBAN maskelenir.
 */
public record Uretici(
        long id,
        String adSoyad,
        KimlikNo kimlikNo,
        KayitTuru kayitTuru,
        Optional<Telefon> telefon,
        Optional<String> koyBolge,
        Optional<Iban> iban) {

    public Uretici {
        Objects.requireNonNull(adSoyad, "adSoyad");
        Objects.requireNonNull(kimlikNo, "kimlikNo");
        Objects.requireNonNull(kayitTuru, "kayitTuru");
        Objects.requireNonNull(telefon, "telefon (yoksa Optional.empty())");
        Objects.requireNonNull(koyBolge, "koyBolge (yoksa Optional.empty())");
        Objects.requireNonNull(iban, "iban (yoksa Optional.empty())");
    }
}
