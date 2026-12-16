package siirtfistik.cekirdek.model;

import java.util.Objects;

/**
 * Kalite sınıfı (Gİ-07). İngilizce: QualityGrade.
 *
 * <p>AÇIK (S6): sınıf sayısı, adları ve sınıfı belirleyen ölçütler. Örnek veride
 * görünen sınıflar TASLAK VERİ'dir.
 */
public record KaliteSinifi(String kod, String ad) {

    public KaliteSinifi {
        Objects.requireNonNull(kod, "kod");
        Objects.requireNonNull(ad, "ad");
    }
}
