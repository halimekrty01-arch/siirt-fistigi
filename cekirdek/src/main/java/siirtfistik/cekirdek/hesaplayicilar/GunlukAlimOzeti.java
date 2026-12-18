package siirtfistik.cekirdek.hesaplayicilar;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/** Günlük alım özeti (K41): fiş gelen her teslim günü bir satır, artı dönem toplamı. */
public record GunlukAlimOzeti(Donem donem, List<Gun> gunler, AlimToplami toplam) {

    public record Gun(LocalDate gun, AlimToplami toplam) {
        public Gun {
            Objects.requireNonNull(gun, "gun");
            Objects.requireNonNull(toplam, "toplam");
        }
    }

    public GunlukAlimOzeti {
        Objects.requireNonNull(donem, "donem");
        Objects.requireNonNull(toplam, "toplam");
        gunler = List.copyOf(Objects.requireNonNull(gunler, "gunler"));
    }
}
