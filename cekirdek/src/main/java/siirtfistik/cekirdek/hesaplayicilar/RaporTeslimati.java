package siirtfistik.cekirdek.hesaplayicilar;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.model.FisDurumu;

/**
 * Raporlar için bir fişin birleştirilmiş görünümü: tartım + (varsa) kalite +
 * (varsa) fiyat. Henüz olmayan değer {@code Optional.empty()}, 0 DEĞİL (K41).
 *
 * @param teslimGunu fişin tartım günü; raporlarda fişin ait olduğu gün (VARSAYIM, S30)
 */
public record RaporTeslimati(long fisId, long ureticiId, LocalDate teslimGunu, FisDurumu durum, Agirlik tartimNeti,
        Optional<String> kaliteSinifiKodu, Optional<Agirlik> kesinNet, Optional<Para> tutar) {

    public RaporTeslimati {
        Objects.requireNonNull(teslimGunu, "teslimGunu");
        Objects.requireNonNull(durum, "durum");
        Objects.requireNonNull(tartimNeti, "tartimNeti");
        Objects.requireNonNull(kaliteSinifiKodu, "kaliteSinifiKodu");
        Objects.requireNonNull(kesinNet, "kesinNet");
        Objects.requireNonNull(tutar, "tutar");
    }
}
