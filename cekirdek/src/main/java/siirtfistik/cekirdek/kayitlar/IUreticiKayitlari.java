package siirtfistik.cekirdek.kayitlar;

import java.util.List;
import java.util.Optional;
import siirtfistik.cekirdek.degerler.KimlikNo;
import siirtfistik.cekirdek.model.Uretici;

/**
 * Üretici kayıtlarına erişim (K12). Cekirdek yalnızca bu arayüzü tanır;
 * uygulaması veri modülündedir (şimdilik bellekte, sonra SQLite).
 */
public interface IUreticiKayitlari {

    /** Yeni kayıt için sıradaki teknik numara. */
    long yeniId();

    void ekle(Uretici uretici);

    Optional<Uretici> bul(long id);

    Optional<Uretici> kimlikNoIleBul(KimlikNo kimlikNo);

    /** Eklenme sırasıyla tüm üreticiler. */
    List<Uretici> hepsi();
}
