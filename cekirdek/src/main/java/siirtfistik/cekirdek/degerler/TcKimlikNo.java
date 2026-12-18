package siirtfistik.cekirdek.degerler;

import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;

/**
 * 11 haneli TC kimlik numarası; resmî kontrol hanesi algoritmasıyla denetlenir.
 *
 * <p>Algoritma (d1…d11 haneler):
 * <ul>
 *   <li>d1 sıfır olamaz;</li>
 *   <li>d10 = ((d1+d3+d5+d7+d9)·7 − (d2+d4+d6+d8)) mod 10;</li>
 *   <li>d11 = (d1+…+d10) mod 10.</li>
 * </ul>
 * Bu yalnızca yazım hatasını yakalar; numaranın gerçek bir kişiye ait olduğunu
 * göstermez (bunun için NVİ sorgusu gerekir — kapsam dışı).
 */
public final class TcKimlikNo implements KimlikNo {

    private final String deger;

    private TcKimlikNo(String deger) {
        this.deger = deger;
    }

    /** 11 rakamlık metni denetler. */
    static TcKimlikNo ayristir(String rakamlar) {
        if (!gecerliMi(rakamlar)) {
            throw new IsKuraliIhlali(IsKuraliKodu.TC_KIMLIK_NO_GECERSIZ,
                    "TC kimlik numarasının kontrol haneleri tutmuyor (yazım hatası olabilir).");
        }
        return new TcKimlikNo(rakamlar);
    }

    private static boolean gecerliMi(String s) {
        if (s.length() != 11 || !s.matches("\\d{11}") || s.charAt(0) == '0') {
            return false;
        }
        int[] d = s.chars().map(c -> c - '0').toArray();
        int tekler = d[0] + d[2] + d[4] + d[6] + d[8];
        int ciftler = d[1] + d[3] + d[5] + d[7];
        // floorMod: fark eksi çıkarsa Java'nın % işleci eksi sonuç verir; floorMod 0–9 verir.
        int onuncu = Math.floorMod(tekler * 7 - ciftler, 10);
        int toplam = 0;
        for (int i = 0; i < 10; i++) {
            toplam += d[i];
        }
        return d[9] == onuncu && d[10] == toplam % 10;
    }

    @Override
    public String deger() {
        return deger;
    }

    @Override
    public String maskeli() {
        return deger.substring(0, 3) + "******" + deger.substring(9);
    }

    @Override
    public String tur() {
        return "TC";
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof TcKimlikNo diger && deger.equals(diger.deger);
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
