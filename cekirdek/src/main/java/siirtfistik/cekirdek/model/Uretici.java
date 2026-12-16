package siirtfistik.cekirdek.model;

import java.util.Objects;

/**
 * Fıstık getiren üretici (Gİ-01). İngilizce: Producer.
 *
 * <p>{@code id} sistemin verdiği teknik numaradır; üreticiyi iş anlamında neyin
 * tanımladığı değildir.
 *
 * <p>Bilerek eksik — AÇIK:
 * <ul>
 *   <li>TC kimlik no / üretici no, ortak bahçe (S3)</li>
 *   <li>telefon, adres, IBAN ve kim görebilir (S21)</li>
 * </ul>
 */
public record Uretici(long id, String adSoyad) {

    public Uretici {
        Objects.requireNonNull(adSoyad, "adSoyad");
    }
}
