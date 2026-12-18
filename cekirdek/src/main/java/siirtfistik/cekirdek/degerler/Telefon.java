package siirtfistik.cekirdek.degerler;

import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;

/**
 * Cep telefonu numarası. VARSAYIM (DOĞRULANMALI) — S21: üretici cep telefonuyla
 * ulaşılır; sabit hat kabul edilmez.
 *
 * <p>Girdi serbesttir ("0532 123 45 67", "+90 532 1234567"); boşluk, parantez,
 * tire atılır, başındaki "+90" / "90" / "0" kaldırılır. Kalan 10 hane "5" ile
 * başlamalıdır. Saklanan biçim: "5321234567".
 */
public final class Telefon {

    private final String deger;

    private Telefon(String deger) {
        this.deger = deger;
    }

    public static Telefon ayristir(String metin) {
        String s = metin == null ? "" : metin.replaceAll("[\\s()\\-]", "");
        if (s.startsWith("+90")) {
            s = s.substring(3);
        } else if (s.startsWith("90") && s.length() == 12) {
            s = s.substring(2);
        } else if (s.startsWith("0")) {
            s = s.substring(1);
        }
        if (!s.matches("5\\d{9}")) {
            throw new IsKuraliIhlali(IsKuraliKodu.TELEFON_GECERSIZ,
                    "Telefon 10 haneli bir cep numarası olmalıdır (ör. 0532 123 45 67).");
        }
        return new Telefon(s);
    }

    /** "5321234567". */
    public String deger() {
        return deger;
    }

    /** "0532 123 45 67". */
    @Override
    public String toString() {
        return "0" + deger.substring(0, 3) + " " + deger.substring(3, 6) + " "
                + deger.substring(6, 8) + " " + deger.substring(8);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Telefon diger && deger.equals(diger.deger);
    }

    @Override
    public int hashCode() {
        return deger.hashCode();
    }
}
