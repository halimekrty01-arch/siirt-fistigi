package siirtfistik.cekirdek.kayitlar;

import java.util.List;
import siirtfistik.cekirdek.model.IslemKaydi;

/** Kalıcı İşlem Günlüğü (K55). Yalnızca ekleme ve okuma; güncelleme/silme yok. */
public interface IIslemKaydiKayitlari {

    /** Ekler; verilen {@code sira} yok sayılır, yeni sıra numarası döner. */
    long ekle(IslemKaydi kayit);

    /**
     * En yeni başta, en çok {@code enFazla} satır.
     *
     * @param yapan boş değilse yalnızca bu kullanıcının işlemleri
     * @param model boş değilse yalnızca bu modelin işlemleri
     */
    List<IslemKaydi> enYeniler(String yapan, String model, int enFazla);
}
