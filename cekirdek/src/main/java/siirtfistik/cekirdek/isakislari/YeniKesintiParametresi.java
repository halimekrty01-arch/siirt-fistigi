package siirtfistik.cekirdek.isakislari;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import siirtfistik.cekirdek.degerler.Oran;

/** "Kesinti oranı gir" iş akışının girdisi; oranın biçimi {@link Oran}'da denetlenir. */
public record YeniKesintiParametresi(String tur, Oran oran, LocalDate baslangic, Optional<LocalDate> bitis) {

    public YeniKesintiParametresi {
        Objects.requireNonNull(oran, "oran");
        Objects.requireNonNull(baslangic, "baslangic");
        Objects.requireNonNull(bitis, "bitis (süresizse Optional.empty())");
    }
}
