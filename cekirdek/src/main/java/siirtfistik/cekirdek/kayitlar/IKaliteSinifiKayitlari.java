package siirtfistik.cekirdek.kayitlar;

import java.util.List;
import java.util.Optional;
import siirtfistik.cekirdek.model.KaliteSinifi;

/** Kalite sınıfı parametrelerine erişim (K12, K36). */
public interface IKaliteSinifiKayitlari {

    void ekle(KaliteSinifi sinif);

    Optional<KaliteSinifi> bul(String kod);

    /** Eklenme sırasıyla, pasifler dahil. */
    List<KaliteSinifi> hepsi();
}
