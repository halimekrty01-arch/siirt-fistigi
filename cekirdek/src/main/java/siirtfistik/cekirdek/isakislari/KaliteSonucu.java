package siirtfistik.cekirdek.isakislari;

import java.util.Objects;
import siirtfistik.cekirdek.model.DepoGirisi;
import siirtfistik.cekirdek.model.KaliteAnalizi;
import siirtfistik.cekirdek.model.KantarFisi;

/** Kalite analizinin sonucu: eklenen analiz, ilerlemiş fiş ve depo girişi (K36, K40). */
public record KaliteSonucu(KaliteAnalizi analiz, KantarFisi fis, DepoGirisi depoGirisi) {

    public KaliteSonucu {
        Objects.requireNonNull(analiz, "analiz");
        Objects.requireNonNull(fis, "fis");
        Objects.requireNonNull(depoGirisi, "depoGirisi");
    }
}
