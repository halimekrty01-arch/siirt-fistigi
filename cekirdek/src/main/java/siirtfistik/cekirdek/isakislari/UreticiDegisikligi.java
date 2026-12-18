package siirtfistik.cekirdek.isakislari;

import java.util.Objects;
import siirtfistik.cekirdek.model.KayitTuru;

/**
 * Üretici düzenleme formundan gelen ham girdi (Gİ-02, K47). Kimlik no yoktur:
 * üreticiyi o tanımlar, değiştirilemez — VARSAYIM (DOĞRULANMALI), S3.
 *
 * <p>Ad-soyad, kayıt türü, telefon ve köy/bölge formdaki hâliyle yeni değerdir
 * (boş = sil). IBAN dışarıya maskeli verildiği için form onu dolduramaz; bu
 * yüzden {@code ibanDegisir} açıkça söyler: {@code false} → IBAN aynen kalır;
 * {@code true} ve boş → silinir; {@code true} ve dolu → yeni IBAN.
 */
public record UreticiDegisikligi(
        String adSoyad, KayitTuru kayitTuru, String telefon, String koyBolge, boolean ibanDegisir, String iban) {

    public UreticiDegisikligi {
        Objects.requireNonNull(kayitTuru, "kayitTuru");
    }
}
