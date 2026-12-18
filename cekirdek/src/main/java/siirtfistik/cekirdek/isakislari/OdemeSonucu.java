package siirtfistik.cekirdek.isakislari;

import java.util.List;
import java.util.Objects;
import siirtfistik.cekirdek.model.KantarFisi;
import siirtfistik.cekirdek.model.Odeme;

/** Ödeme kaydının sonucu: eklenen ödeme ve durumu ilerlemiş fişler. */
public record OdemeSonucu(Odeme odeme, List<KantarFisi> fisler) {

    public OdemeSonucu {
        Objects.requireNonNull(odeme, "odeme");
        fisler = List.copyOf(Objects.requireNonNull(fisler, "fisler"));
    }
}
