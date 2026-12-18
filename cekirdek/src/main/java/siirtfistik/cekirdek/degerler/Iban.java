package siirtfistik.cekirdek.degerler;

import java.math.BigInteger;
import java.util.Locale;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;

/**
 * Türkiye IBAN'ı: "TR" + 24 rakam (toplam 26 karakter), ISO 13616 mod-97
 * kontrolüyle. VARSAYIM (DOĞRULANMALI) — S21: ödeme yalnızca TR IBAN'ına yapılır.
 *
 * <p>Mod-97: ilk 4 karakter sona alınır, harfler sayıya çevrilir (A=10 … Z=35),
 * ortaya çıkan büyük sayının 97'ye bölümünden kalan 1 olmalıdır.
 */
public final class Iban {

    private static final BigInteger DOKSAN_YEDI = BigInteger.valueOf(97);

    private final String deger;

    private Iban(String deger) {
        this.deger = deger;
    }

    /**
     * Formdan gelen metni ayrıştırır: boşluklar atılır, harfler büyütülür.
     *
     * @throws IsKuraliIhlali biçim ya da kontrol hanesi hatalıysa
     */
    public static Iban ayristir(String metin) {
        String s = metin == null ? "" : metin.replace(" ", "").toUpperCase(Locale.ROOT);
        if (!s.matches("TR\\d{24}")) {
            throw new IsKuraliIhlali(IsKuraliKodu.IBAN_GECERSIZ,
                    "IBAN 'TR' ile başlayıp 24 rakamla devam etmelidir (toplam 26 karakter).");
        }
        String yeniden = s.substring(4) + s.substring(0, 4);
        StringBuilder sayi = new StringBuilder();
        for (char c : yeniden.toCharArray()) {
            sayi.append(Character.getNumericValue(c)); // '7' → 7, 'T' → 29
        }
        if (!new BigInteger(sayi.toString()).mod(DOKSAN_YEDI).equals(BigInteger.ONE)) {
            throw new IsKuraliIhlali(IsKuraliKodu.IBAN_GECERSIZ,
                    "IBAN'ın kontrol haneleri tutmuyor (yazım hatası olabilir).");
        }
        return new Iban(s);
    }

    public String deger() {
        return deger;
    }

    /** "TR46 **** 1001" (KVKK, VARSAYIM S21). */
    public String maskeli() {
        return deger.substring(0, 4) + " **** " + deger.substring(22);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Iban diger && deger.equals(diger.deger);
    }

    @Override
    public int hashCode() {
        return deger.hashCode();
    }

    @Override
    public String toString() {
        return maskeli();
    }
}
