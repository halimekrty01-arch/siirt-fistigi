package siirtfistik.cekirdek.kayitlar;

import java.util.List;
import java.util.Optional;
import siirtfistik.cekirdek.model.KantarFisi;

/** Kantar fişlerine erişim (K12). Uygulaması veri modülünde (şimdilik bellekte, K33). */
public interface IKantarFisiKayitlari {

    long yeniId();

    void ekle(KantarFisi fis);

    /** Aynı id'li fişi yenisiyle değiştirir (ör. durum geçişi). */
    void guncelle(KantarFisi fis);

    Optional<KantarFisi> bul(long id);

    /** Bir üreticinin fişleri, tartım sırasıyla. */
    List<KantarFisi> ureticininFisleri(long ureticiId);

    /** Tüm fişler, tartım sırasıyla. */
    List<KantarFisi> hepsi();
}
