package siirtfistik.cekirdek.kayitlar;

import java.util.List;
import java.util.Optional;
import siirtfistik.cekirdek.model.DepoGirisi;

/** Depo girişlerine erişim (K12, K40). Giriş değişmez; güncelleme yok (S29). */
public interface IDepoGirisiKayitlari {

    long yeniId();

    void ekle(DepoGirisi giris);

    /** Bir fişin depo girişi; fiş başına en fazla bir giriş vardır. */
    Optional<DepoGirisi> fisinGirisi(long fisId);

    /** Tüm girişler, eklenme sırasıyla. */
    List<DepoGirisi> hepsi();
}
