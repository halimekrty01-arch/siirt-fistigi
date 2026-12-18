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
 */
public record IslemOzeti(
        LocalDateTime zaman, String model, String islem, long kayitId,
        List<AlanDegeri> alanlar, List<String> kurallar) {

    public record AlanDegeri(String alan, String deger) {
    }

    public IslemOzeti {
        alanlar = List.copyOf(alanlar);
        kurallar = List.copyOf(kurallar);
    }
}
