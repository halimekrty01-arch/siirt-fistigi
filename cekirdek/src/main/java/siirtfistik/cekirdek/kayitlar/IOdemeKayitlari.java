package siirtfistik.cekirdek.kayitlar;

import java.util.List;
import siirtfistik.cekirdek.model.Odeme;

/** Ödemelere erişim (K12, K39). */
public interface IOdemeKayitlari {

    long yeniId();

    void ekle(Odeme odeme);

    /** Bir üreticinin ödemeleri, eklenme sırasıyla. */
    List<Odeme> ureticininOdemeleri(long ureticiId);

    /** Tüm ödemeler, eklenme sırasıyla. */
    List<Odeme> hepsi();
}
