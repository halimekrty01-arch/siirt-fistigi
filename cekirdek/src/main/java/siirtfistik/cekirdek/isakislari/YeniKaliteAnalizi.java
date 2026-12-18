package siirtfistik.cekirdek.isakislari;

import java.util.Objects;
import siirtfistik.cekirdek.degerler.Oran;

/** Kalite formundan gelen girdi; oranlar zaten {@link Oran} (metni api çevirir). */
public record YeniKaliteAnalizi(long fisId, String kaliteSinifiKodu, Oran nemOrani, Oran yabanciMaddeOrani) {

    public YeniKaliteAnalizi {
        Objects.requireNonNull(nemOrani, "nemOrani");
        Objects.requireNonNull(yabanciMaddeOrani, "yabanciMaddeOrani");
    }
}
