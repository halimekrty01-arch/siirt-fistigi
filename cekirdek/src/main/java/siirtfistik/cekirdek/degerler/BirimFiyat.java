package siirtfistik.cekirdek.degerler;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Kilogram başına TL cinsinden fiyat (K15, K21, K28).
 *
 * <p>Kurallar:
 * <ul>
 *   <li>En fazla 2 ondalık (285,50 TL/kg). VARSAYIM (DOĞRULANMALI) — S9.</li>
 *   <li>Sıfırdan büyük. VARSAYIM (DOĞRULANMALI): sıfır/eksi fiyat neredeyse kesin
 *       yanlış giriştir ve sessizce 0 TL ödeme üretir.</li>
 *   <li>Fiyat hesapla üretilmez, hep dışarıdan gelir (günlük fiyat girişi):
 *       yalnızca KATI kapı vardır.</li>
 * </ul>
 * C# sürümündeki "default(BirimFiyat) = 0 TL/kg" sınırı Java'da yoktur:
 * nesne yalnızca kapılardan oluşur, null ise her yerde reddedilir.
 */
public final class BirimFiyat {

    private static final int ONDALIK_BASAMAK = 2;

    /** TL/kg değeri; ölçek hep 2. */
    private final BigDecimal tlKgDegeri;

    private BirimFiyat(BigDecimal tlKg) {
        this.tlKgDegeri = tlKg.setScale(ONDALIK_BASAMAK, RoundingMode.UNNECESSARY);
    }

    /**
     * Dışarıdan gelen bir fiyatı BirimFiyat'a çevirir; kurala aykırıysa hata verir.
     *
     * @throws NullPointerException     tlKg null ise
     * @throws IllegalArgumentException 2'den fazla ondalık varsa ya da fiyat sıfır/eksiyse
     */
    public static BirimFiyat tlKg(BigDecimal tlKg) {
        Objects.requireNonNull(tlKg, "tlKg");
        if (tlKg.stripTrailingZeros().scale() > ONDALIK_BASAMAK) {
            throw new IllegalArgumentException(
                    "Birim fiyat en fazla " + ONDALIK_BASAMAK + " ondalıklı olabilir: " + tlKg.toPlainString());
        }
        if (tlKg.signum() <= 0) {
            throw new IllegalArgumentException("Birim fiyat sıfırdan büyük olmalıdır: " + tlKg.toPlainString());
        }
        return new BirimFiyat(tlKg);
    }

    /** Veritabanındaki kuruş/kg değerinden BirimFiyat oluşturur; aynı kurallardan geçer. */
    public static BirimFiyat kurusKgdan(long kurusKg) {
        return tlKg(BigDecimal.valueOf(kurusKg, ONDALIK_BASAMAK));
    }

    public BigDecimal tlKgDegeri() {
        return tlKgDegeri;
    }

    /** Veritabanı değeri: kuruş/kg. 285,50 TL/kg → 28550. */
    public long kurusKg() {
        return tlKgDegeri.movePointRight(ONDALIK_BASAMAK).longValueExact();
    }

    /**
     * Fiş tutarı: ağırlık × birim fiyat, kuruşa BİR KEZ yuvarlanmış (K15, K16).
     * Ara sonuç (ör. 123,456 × 285,50 = 35.246,688) yalnızca bu satırda yaşar.
     * (C#'taki {@code agirlik * fiyat} operatörünün karşılığı.)
     */
    public Para tutar(Agirlik agirlik) {
        return Para.yuvarla(Objects.requireNonNull(agirlik, "agirlik").kilogram().multiply(tlKgDegeri));
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof BirimFiyat diger && tlKgDegeri.equals(diger.tlKgDegeri);
    }

    @Override
    public int hashCode() {
        return tlKgDegeri.hashCode();
    }

    /** Kültürden bağımsız gösterim: "285.50 TL/kg". */
    @Override
    public String toString() {
        return tlKgDegeri.toPlainString() + " TL/kg";
    }
}
