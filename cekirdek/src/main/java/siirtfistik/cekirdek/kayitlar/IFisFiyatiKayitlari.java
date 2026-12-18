package siirtfistik.cekirdek.kayitlar;

import java.util.List;
import java.util.Optional;
import siirtfistik.cekirdek.model.FisFiyati;

/** Fiş fiyatlarına erişim (K12, K37). Fiş başına en fazla bir fiyat. */
public interface IFisFiyatiKayitlari {

    void ekle(FisFiyati fiyat);

    Optional<FisFiyati> fisinFiyati(long fisId);

    /** Giriş sırasıyla. */
    List<FisFiyati> hepsi();
}
