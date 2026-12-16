package siirtfistik.cekirdek.degerler;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Kilogram cinsinden bir ağırlık (K13, K21, K28).
 *
 * <p><b>Değişmez kural:</b> bir {@code Agirlik} her zaman EN FAZLA 3 ondalıklıdır
 * (gram). {@link Para} ile aynı kalıp; iki kapı:
 * <ul>
 *   <li>{@link #kg(BigDecimal)} — katı; kantardan / dışarıdan gelen değerler için.</li>
 *   <li>{@link #yuvarla(BigDecimal)} — hesap sonuçları (düşümler) için; ağırlık
 *       yuvarlamasının TEK yeri.</li>
 * </ul>
 *
 * <p>Negatif ağırlığa izin verilir (stok farkı, ara sonuç). "Dara brütten büyük
 * olamaz", "net ağırlık eksi olamaz" iş kuralıdır; NetAgirlikHesaplayici'de durur.
 */
public final class Agirlik implements Comparable<Agirlik> {

    private static final int ONDALIK_BASAMAK = 3;

    /**
     * VARSAYIM (DOĞRULANMALI) — K16, S4, S5: yarım gram sıfırdan uzağa yuvarlanır.
     * Para'nın kuralından bağımsızdır; S4 ve S9'a farklı cevap gelebilir.
     */
    private static final RoundingMode YUVARLAMA_KURALI = RoundingMode.HALF_UP;

    /** Sıfır kg. */
    public static final Agirlik SIFIR = new Agirlik(BigDecimal.ZERO);

    /** Kilogram değeri; ölçeği her zaman tam 3'tür (1.5 → 1.500). */
    private final BigDecimal kilogram;

    private Agirlik(BigDecimal kilogram) {
        this.kilogram = kilogram.setScale(ONDALIK_BASAMAK, RoundingMode.UNNECESSARY);
    }

    /**
     * Dışarıdan gelen bir ağırlığı Agirlik'e çevirir. 3'ten fazla ondalık varsa
     * sessizce yuvarlamaz, hata verir.
     *
     * @throws NullPointerException     kilogram null ise
     * @throws IllegalArgumentException 3'ten fazla ondalık varsa
     */
    public static Agirlik kg(BigDecimal kilogram) {
        Objects.requireNonNull(kilogram, "kilogram");
        if (kilogram.stripTrailingZeros().scale() > ONDALIK_BASAMAK) {
            throw new IllegalArgumentException(
                    "Ağırlık en fazla " + ONDALIK_BASAMAK + " ondalıklı (gram) olabilir: "
                            + kilogram.toPlainString());
        }
        return new Agirlik(kilogram);
    }

    /** Bir hesap sonucunu grama yuvarlayarak Agirlik'e çevirir. */
    public static Agirlik yuvarla(BigDecimal kilogram) {
        Objects.requireNonNull(kilogram, "kilogram");
        return new Agirlik(kilogram.setScale(ONDALIK_BASAMAK, YUVARLAMA_KURALI));
    }

    /** Gram cinsinden tam sayıdan Agirlik oluşturur (veritabanından okuma). */
    public static Agirlik gramdan(long gram) {
        return new Agirlik(BigDecimal.valueOf(gram, ONDALIK_BASAMAK));
    }

    /** Ağırlıkları toplar; boş listenin toplamı {@link #SIFIR}'dır. */
    public static Agirlik hepsiniTopla(Iterable<Agirlik> agirliklar) {
        Objects.requireNonNull(agirliklar, "agirliklar");
        BigDecimal toplam = BigDecimal.ZERO;
        for (Agirlik agirlik : agirliklar) {
            toplam = toplam.add(Objects.requireNonNull(agirlik, "listedeki ağırlık").kilogram);
        }
        return new Agirlik(toplam);
    }

    public BigDecimal kilogram() {
        return kilogram;
    }

    /** Gram cinsinden değer. Veritabanı converter'ı (K13) bunu kullanır. */
    public long gram() {
        return kilogram.movePointRight(ONDALIK_BASAMAK).longValueExact();
    }

    /**
     * Bu ağırlığın verilen oran kadarı, grama yuvarlanmış. Düşümler (nem,
     * yabancı madde) bununla hesaplanır: tartimNeti.yuzdesi(nemOrani).
     * Ara sonuç (ör. 154,320875 kg) yalnızca bu satırda yaşar.
     */
    public Agirlik yuzdesi(Oran oran) {
        return yuvarla(kilogram.multiply(Objects.requireNonNull(oran, "oran").kesir()));
    }

    // Üç ondalıklı iki sayının toplamı/farkı da üç ondalıklıdır: kural korunur.

    public Agirlik topla(Agirlik diger) {
        return new Agirlik(kilogram.add(Objects.requireNonNull(diger, "diger").kilogram));
    }

    public Agirlik cikar(Agirlik diger) {
        return new Agirlik(kilogram.subtract(Objects.requireNonNull(diger, "diger").kilogram));
    }

    public Agirlik negatif() {
        return new Agirlik(kilogram.negate());
    }

    public boolean kucuktur(Agirlik diger) {
        return compareTo(diger) < 0;
    }

    public boolean kucukVeyaEsittir(Agirlik diger) {
        return compareTo(diger) <= 0;
    }

    public boolean buyuktur(Agirlik diger) {
        return compareTo(diger) > 0;
    }

    public boolean buyukVeyaEsittir(Agirlik diger) {
        return compareTo(diger) >= 0;
    }

    @Override
    public int compareTo(Agirlik diger) {
        return kilogram.compareTo(Objects.requireNonNull(diger, "diger").kilogram);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Agirlik diger && kilogram.equals(diger.kilogram);
    }

    @Override
    public int hashCode() {
        return kilogram.hashCode();
    }

    /** Kültürden bağımsız gösterim: "1234.567 kg". */
    @Override
    public String toString() {
        return kilogram.toPlainString() + " kg";
    }
}
