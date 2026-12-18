package siirtfistik.cekirdek.model;

import java.util.Objects;

/**
 * Kalite sınıfı (Gİ-07). İngilizce: QualityGrade.
 *
 * <p>K36: sınıf listesi koda yazılmaz; bir parametre kaydıdır ("Kurallar /
 * Parametreler"). {@code aktif} false olan sınıf yeni analizde seçilemez ama
 * eski analizlerde görünmeye devam eder (silinmez).
 *
 * <p>Bilerek eksik — AÇIK (S6): sınıfı belirleyen ölçütler (randıman, iri/ufak,
 * çürük oranı …), fiyat çarpanı ve sınıfa özgü fire. Bilinmeyen bir kurala
 * alan açılmaz. Örnek sınıflar TASLAK VERİ'dir.
 */
public record KaliteSinifi(String kod, String ad, boolean aktif) {

    public KaliteSinifi {
        Objects.requireNonNull(kod, "kod");
        Objects.requireNonNull(ad, "ad");
    }
}
