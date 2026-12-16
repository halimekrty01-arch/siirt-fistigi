package siirtfistik.cekirdek.degerler;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Yüzde cinsinden bir oran: nem, yabancı madde/fire, kesinti oranı (K13, K21, K28).
 *
 * <p>Kurallar:
 * <ul>
 *   <li>En fazla 2 ondalık (%12,50). VARSAYIM (DOĞRULANMALI) — S5, S8, S9.</li>
 *   <li>0 ile 100 arasında (ikisi dahil). VARSAYIM (DOĞRULANMALI) — S6: kalite
 *       katsayısı %100'ü aşabilirse bu sınır gevşetilir ya da ayrı bir tip açılır.</li>
 *   <li>Oran hesapla üretilmez, hep dışarıdan gelir (ölçüm, parametre). Bu yüzden
 *       yalnızca KATI kapı vardır; yuvarlayan kapı yoktur.</li>
 * </ul>
 */
public final class Oran {

    private static final int ONDALIK_BASAMAK = 2;
    private static final BigDecimal EN_AZ = BigDecimal.ZERO;
    private static final BigDecimal EN_COK = new BigDecimal("100");

    /** Yüzde değeri; %12,50 için 12.50 (ölçek hep 2). */
    private final BigDecimal yuzdeDegeri;

    private Oran(BigDecimal yuzde) {
        this.yuzdeDegeri = yuzde.setScale(ONDALIK_BASAMAK, RoundingMode.UNNECESSARY);
    }

    /**
     * Dışarıdan gelen bir yüzdeyi Oran'a çevirir; kurala aykırıysa hata verir.
     *
     * @throws NullPointerException     yuzde null ise
     * @throws IllegalArgumentException 2'den fazla ondalık varsa ya da 0–100 dışındaysa
     */
    public static Oran yuzde(BigDecimal yuzde) {
        Objects.requireNonNull(yuzde, "yuzde");
        if (yuzde.stripTrailingZeros().scale() > ONDALIK_BASAMAK) {
            throw new IllegalArgumentException(
                    "Oran en fazla " + ONDALIK_BASAMAK + " ondalıklı olabilir: %" + yuzde.toPlainString());
        }
        if (yuzde.compareTo(EN_AZ) < 0 || yuzde.compareTo(EN_COK) > 0) {
            throw new IllegalArgumentException(
                    "Oran %" + EN_AZ + " ile %" + EN_COK + " arasında olmalıdır: %" + yuzde.toPlainString());
        }
        return new Oran(yuzde);
    }

    /**
     * Veritabanındaki baz puandan Oran oluşturur (1 baz puan = %0,01). Aynı
     * kurallardan geçer: veritabanında bozuk bir değer varsa sessizce kabul edilmez.
     */
    public static Oran bazPuandan(long bazPuan) {
        return yuzde(BigDecimal.valueOf(bazPuan, ONDALIK_BASAMAK));
    }

    public BigDecimal yuzdeDegeri() {
        return yuzdeDegeri;
    }

    /** Veritabanı değeri: baz puan. %12,50 → 1250. */
    public long bazPuan() {
        return yuzdeDegeri.movePointRight(ONDALIK_BASAMAK).longValueExact();
    }

    /**
     * Çarpımlarda kullanılan kesir hâli; %12,50 → 0.1250. Yalnızca bu paket
     * (Para, Agirlik) kullanır; dışarı açılmaz.
     */
    BigDecimal kesir() {
        return yuzdeDegeri.movePointLeft(2);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Oran diger && yuzdeDegeri.equals(diger.yuzdeDegeri);
    }

    @Override
    public int hashCode() {
        return yuzdeDegeri.hashCode();
    }

    /** Kültürden bağımsız gösterim: "%12.50". */
    @Override
    public String toString() {
        return "%" + yuzdeDegeri.toPlainString();
    }
}
