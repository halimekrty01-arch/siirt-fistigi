package siirtfistik.cekirdek.isakislari;

import java.time.LocalDate;
import java.util.Objects;
import siirtfistik.cekirdek.degerler.Para;

/** "Avans ver" iş akışının girdisi. Yalnızca nakit TL tutarı — VARSAYIM (S18). */
public record YeniAvans(long ureticiId, LocalDate verilisTarihi, Para tutar) {

    public YeniAvans {
        Objects.requireNonNull(verilisTarihi, "verilisTarihi");
        Objects.requireNonNull(tutar, "tutar");
    }
}
