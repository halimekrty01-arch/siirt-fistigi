package siirtfistik.cekirdek.kayitlar;

import java.util.List;
import java.util.Optional;
import siirtfistik.cekirdek.model.KesintiParametresi;

/** Kesinti parametrelerine erişim (K12, K14, K38). */
public interface IKesintiParametresiKayitlari {

    long yeniId();

    void ekle(KesintiParametresi parametre);

    /** Aynı id'li kaydı yenisiyle değiştirir (yalnızca "Bitir" için). */
    void guncelle(KesintiParametresi parametre);

    Optional<KesintiParametresi> bul(long id);

    /** Eklenme sırasıyla. */
    List<KesintiParametresi> hepsi();
}
