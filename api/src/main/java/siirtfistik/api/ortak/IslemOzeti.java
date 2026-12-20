package siirtfistik.api.ortak;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Kayıt yapan bir işlemin kullanıcıya gösterilen özeti: hangi model, nasıl
 * değişti, hangi kurallar denetlendi (K33). Arayüzdeki "Bu işlem ne yaptı?"
 * paneli ve İşlem Günlüğü bunu gösterir.
 *
 * @param model     etkilenen modelin adı, ör. "Uretici"
 * @param islem     "EKLENDI", "GUNCELLENDI" …
 * @param kayitId   etkilenen kaydın teknik numarası
 * @param alanlar   yazılan alanlar ve değerleri (gizli alanlar maskeli)
 * @param kurallar  bu işlemde denetlenen kurallar, okunur cümle olarak
 * @param yapan     işlemi yapan kullanıcının adı (K54); oturum yoksa null
 *                  (yetki denetimi kapalıyken oturumsuz istek)
 */
public record IslemOzeti(
        LocalDateTime zaman, String model, String islem, long kayitId,
        List<AlanDegeri> alanlar, List<String> kurallar, String yapan) {

    /** Uç noktalar bunu kullanır: yapan, isteğin oturumundan okunur. */
    public IslemOzeti(LocalDateTime zaman, String model, String islem, long kayitId,
            List<AlanDegeri> alanlar, List<String> kurallar) {
        this(zaman, model, islem, kayitId, alanlar, kurallar, OturumBaglami.kullaniciAdi());
    }

    public record AlanDegeri(String alan, String deger) {
    }

    public IslemOzeti {
        alanlar = List.copyOf(alanlar);
        kurallar = List.copyOf(kurallar);
    }
}
