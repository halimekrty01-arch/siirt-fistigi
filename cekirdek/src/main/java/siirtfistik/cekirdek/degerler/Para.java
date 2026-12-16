package siirtfistik.cekirdek.degerler;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Türk lirası cinsinden bir para tutarı (K10, K20, K28).
 *
 * <p><b>Değişmez kural:</b> bir {@code Para} her zaman EN FAZLA 2 ondalıklıdır
 * (kuruş). Sistemde 12,345 TL diye bir Para var olamaz. Bir değer Para'ya
 * yalnızca iki kapıdan girer:
 * <ul>
 *   <li>{@link #tl(BigDecimal)} — katı; dışarıdan gelen tutarlar için.</li>
 *   <li>{@link #yuvarla(BigDecimal)} — hesap sonuçları için; yuvarlama
 *       kuralının TEK yeri.</li>
 * </ul>
 * Ara hesaplar (ör. ağırlık × fiyat = 35.246,688) Para değil, düz
 * {@link BigDecimal} kalır.
 *
 * <p>Negatif tutara izin verilir; "net ödeme eksi olamaz" gibi kurallar iş
 * kuralıdır ve hesaplayıcılarda durur.
 *
 * <p><b>Neden {@code record} değil?</b> Java'da record'un yapıcısı gizlenemez;
 * herkes {@code new Para(...)} yazıp kapıları atlayabilirdi. Bu yüzden
 * {@code private} yapıcılı bir {@code final class} kullanılır.
 */
public final class Para implements Comparable<Para> {

    private static final int ONDALIK_BASAMAK = 2;

    /**
     * VARSAYIM (DOĞRULANMALI) — K5, S9: yarım kuruş sıfırdan uzağa yuvarlanır
     * (0,005 → 0,01; -0,005 → -0,01). Java'da bunun adı HALF_UP'tır.
     * Kural değişirse (ör. banker yuvarlaması = HALF_EVEN) yalnızca bu satır değişir.
     */
    private static final RoundingMode YUVARLAMA_KURALI = RoundingMode.HALF_UP;

    /** Sıfır TL. */
    public static final Para SIFIR = new Para(BigDecimal.ZERO);

    /** TL cinsinden tutar; ölçeği her zaman tam 2'dir (1.5 → 1.50). */
    private final BigDecimal tutar;

    // Yapıcı gizli: Para yalnızca tl, yuvarla ve kurustan kapılarından oluşur.
    // Çağıranlar en fazla 2 ondalık garanti eder; UNNECESSARY bu garantiyi
    // denetler: fazla ondalık gelirse sessizce yuvarlamak yerine hata verir.
    private Para(BigDecimal tutar) {
        // Ölçeği 2'ye sabitlemek ÖNEMLİ: Java'da 1.5 ile 1.50 equals'ta farklıdır.
        this.tutar = tutar.setScale(ONDALIK_BASAMAK, RoundingMode.UNNECESSARY);
    }

    /**
     * Dışarıdan gelen bir tutarı Para'ya çevirir. 2'den fazla ondalık varsa
     * sessizce yuvarlamaz, hata verir.
     *
     * @throws NullPointerException     tutar null ise
     * @throws IllegalArgumentException tutar 2'den fazla ondalık içeriyorsa
     */
    public static Para tl(BigDecimal tutar) {
        Objects.requireNonNull(tutar, "tutar");
        if (tutar.stripTrailingZeros().scale() > ONDALIK_BASAMAK) {
            throw new IllegalArgumentException(
                    "Para en fazla " + ONDALIK_BASAMAK + " ondalıklı olabilir: " + tutar.toPlainString());
        }
        return new Para(tutar);
    }

    /** Bir hesap sonucunu kuruşa yuvarlayarak Para'ya çevirir. */
    public static Para yuvarla(BigDecimal tutar) {
        Objects.requireNonNull(tutar, "tutar");
        return new Para(tutar.setScale(ONDALIK_BASAMAK, YUVARLAMA_KURALI));
    }

    /** Kuruş cinsinden tam sayıdan Para oluşturur (veritabanından okuma). */
    public static Para kurustan(long kurus) {
        return new Para(BigDecimal.valueOf(kurus, ONDALIK_BASAMAK));
    }

    /**
     * Tutarları toplar. Boş listenin toplamı {@link #SIFIR}'dır.
     * (Adı, tek tutar ekleyen {@link #topla(Para)} ile karışmasın diye farklı.)
     */
    public static Para hepsiniTopla(Iterable<Para> tutarlar) {
        Objects.requireNonNull(tutarlar, "tutarlar");
        BigDecimal toplam = BigDecimal.ZERO;
        for (Para para : tutarlar) {
            toplam = toplam.add(Objects.requireNonNull(para, "listedeki tutar").tutar);
        }
        return new Para(toplam);
    }

    /** TL cinsinden tutar (ölçek 2). BigDecimal değiştirilemez olduğu için güvenle döner. */
    public BigDecimal tutar() {
        return tutar;
    }

    /** Tutarın kuruş cinsinden değeri. Veritabanı converter'ı (K5) bunu kullanır. */
    public long kurus() {
        return tutar.movePointRight(ONDALIK_BASAMAK).longValueExact();
    }

    /**
     * Bu tutarın verilen oran kadarı, kuruşa yuvarlanmış (K21). Kesintiler
     * bununla hesaplanır: odemeBrutu.yuzdesi(stopajOrani).
     * Ara sonuç (ör. 10,25 × %2 = 0,205) yalnızca bu satırda yaşar.
     */
    public Para yuzdesi(Oran oran) {
        return yuvarla(tutar.multiply(Objects.requireNonNull(oran, "oran").kesir()));
    }

    // İki ondalıklı iki sayının toplamı/farkı da iki ondalıklıdır:
    // bu işlemler değişmez kuralı kendiliğinden korur, yuvarlama gerekmez.

    public Para topla(Para diger) {
        return new Para(tutar.add(Objects.requireNonNull(diger, "diger").tutar));
    }

    public Para cikar(Para diger) {
        return new Para(tutar.subtract(Objects.requireNonNull(diger, "diger").tutar));
    }

    public Para negatif() {
        return new Para(tutar.negate());
    }

    public boolean kucuktur(Para diger) {
        return compareTo(diger) < 0;
    }

    public boolean kucukVeyaEsittir(Para diger) {
        return compareTo(diger) <= 0;
    }

    public boolean buyuktur(Para diger) {
        return compareTo(diger) > 0;
    }

    public boolean buyukVeyaEsittir(Para diger) {
        return compareTo(diger) >= 0;
    }

    @Override
    public int compareTo(Para diger) {
        return tutar.compareTo(Objects.requireNonNull(diger, "diger").tutar);
    }

    @Override
    public boolean equals(Object o) {
        // Ölçek hep 2 olduğu için BigDecimal.equals güvenle kullanılabilir.
        return o instanceof Para diger && tutar.equals(diger.tutar);
    }

    @Override
    public int hashCode() {
        return tutar.hashCode();
    }

    /**
     * Kültürden bağımsız gösterim: her bilgisayarda "1234.56 TL".
     * {@link BigDecimal#toPlainString()} yerel ayarı hiç kullanmaz.
     * Bu biçim hata ayıklama ve test içindir; API'nin dış biçimini sözleşme
     * belirler (K3).
     */
    @Override
    public String toString() {
        return tutar.toPlainString() + " TL";
    }
}
