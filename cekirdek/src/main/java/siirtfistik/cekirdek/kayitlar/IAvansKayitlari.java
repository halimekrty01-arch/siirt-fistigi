package siirtfistik.cekirdek.kayitlar;

import java.util.List;
import siirtfistik.cekirdek.model.Avans;

/** Avanslara erişim (K12, K38). */
public interface IAvansKayitlari {

    long yeniId();

    void ekle(Avans avans);

    /** Bir üreticinin avansları, veriliş tarihine göre (en eski başta). */
    List<Avans> ureticininAvanslari(long ureticiId);

    /** Tüm avanslar, eklenme sırasıyla. */
    List<Avans> hepsi();
}
