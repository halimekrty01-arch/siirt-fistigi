package siirtfistik.cekirdek.hesaplayicilar;

import java.time.LocalDate;
import java.util.Objects;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;

/** Rapor dönemi; başlangıç ve bitiş günleri dahil (K41). */
public record Donem(LocalDate baslangic, LocalDate bitis) {

    /** @throws IsKuraliIhlali başlangıç bitişten sonraysa */
    public Donem {
        Objects.requireNonNull(baslangic, "baslangic");
        Objects.requireNonNull(bitis, "bitis");
        if (baslangic.isAfter(bitis)) {
            throw new IsKuraliIhlali(IsKuraliKodu.RAPOR_TARIHLERI_GECERSIZ,
                    "Dönem başlangıcı (" + baslangic + ") bitişten (" + bitis + ") sonra olamaz.");
        }
    }

    public boolean icerir(LocalDate gun) {
        return !gun.isBefore(baslangic) && !gun.isAfter(bitis);
    }
}
