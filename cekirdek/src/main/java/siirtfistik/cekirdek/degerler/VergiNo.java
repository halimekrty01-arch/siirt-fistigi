package siirtfistik.cekirdek.degerler;

import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;

/**
 * 10 haneli vergi kimlik numarası (tüccar, şirket).
 *
 * <p>Yalnızca uzunluk ve rakam denetlenir. Vergi numarasının da bir kontrol
 * hanesi algoritması vardır ama ekip onu kaynağından doğrulamadı; uydurmamak
 * için eklenmedi — AÇIK.
 */
public final class VergiNo implements KimlikNo {

    private final String deger;

    private VergiNo(String deger) {
        this.deger = deger;
    }

    static VergiNo ayristir(String rakamlar) {
        if (!rakamlar.matches("\\d{10}")) {
            throw new IsKuraliIhlali(IsKuraliKodu.KIMLIK_NO_GECERSIZ,
                    "Vergi numarası 10 haneli olmalıdır.");
        }
        return new VergiNo(rakamlar);
    }

    @Override
    public String deger() {
        return deger;
    }

    @Override
    public String maskeli() {
        return deger.substring(0, 2) + "******" + deger.substring(8);
    }

    @Override
    public String tur() {
        return "VKN";
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof VergiNo diger && deger.equals(diger.deger);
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
