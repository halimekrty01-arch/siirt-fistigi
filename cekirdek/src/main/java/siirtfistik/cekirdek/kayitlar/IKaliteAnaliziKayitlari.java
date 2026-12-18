package siirtfistik.cekirdek.kayitlar;

import java.util.List;
import java.util.Optional;
import siirtfistik.cekirdek.model.KaliteAnalizi;

/** Kalite analizlerine erişim (K12, K36). Fiş başına en fazla bir analiz. */
public interface IKaliteAnaliziKayitlari {

    void ekle(KaliteAnalizi analiz);

    Optional<KaliteAnalizi> fisinAnalizi(long fisId);

    /** Giriş sırasıyla. */
    List<KaliteAnalizi> hepsi();
}
