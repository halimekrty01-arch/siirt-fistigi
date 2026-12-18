package siirtfistik.cekirdek.hesaplayicilar;

import java.time.LocalDate;
import java.util.Objects;
import siirtfistik.cekirdek.degerler.Para;

/** Henüz tamamı mahsup edilmemiş bir avans ve kalan tutarı (Gİ-16). */
public record AcikAvans(long avansId, LocalDate verilisTarihi, Para kalan) {

    public AcikAvans {
        Objects.requireNonNull(verilisTarihi, "verilisTarihi");
        Objects.requireNonNull(kalan, "kalan");
    }
}
