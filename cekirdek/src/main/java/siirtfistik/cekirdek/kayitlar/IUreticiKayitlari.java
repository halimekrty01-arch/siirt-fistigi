package siirtfistik.cekirdek.kayitlar;

import java.util.List;
import java.util.Optional;
import siirtfistik.cekirdek.degerler.KimlikNo;
import siirtfistik.cekirdek.model.Uretici;

/**
 * Üretici kayıtlarına erişim (K12). Cekirdek yalnızca bu arayüzü tanır;
 * uygulaması veri modülündedir (SQLite, K43).
 */
public interface IUreticiKayitlari {

    /** Yeni kayıt için sıradaki teknik numara. */
    long yeniId();

    void ekle(Uretici uretici);

    /**
     * Aynı {@code id}'li kaydı verilenle değiştirir (Gİ-02, K47).
     *
     * @throws IllegalArgumentException bu numarayla kayıt yoksa
     */
    void guncelle(Uretici uretici);

    Optional<Uretici> bul(long id);

    Optional<Uretici> kimlikNoIleBul(KimlikNo kimlikNo);

    /** Eklenme sırasıyla tüm üreticiler. */
    List<Uretici> hepsi();
}
