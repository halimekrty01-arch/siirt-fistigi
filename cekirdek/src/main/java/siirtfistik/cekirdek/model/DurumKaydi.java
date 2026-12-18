package siirtfistik.cekirdek.model;

import java.time.LocalDateTime;
import java.util.Objects;

/** Fişin bir duruma ne zaman geçtiği (K35). Fişin geçmişi bunların listesidir. */
public record DurumKaydi(FisDurumu durum, LocalDateTime zaman) {

    public DurumKaydi {
        Objects.requireNonNull(durum, "durum");
        Objects.requireNonNull(zaman, "zaman");
    }
}
