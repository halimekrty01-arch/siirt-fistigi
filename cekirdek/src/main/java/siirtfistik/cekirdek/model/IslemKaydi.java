package siirtfistik.cekirdek.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * İşlem Günlüğü satırı (K55): kayıt yapan bir işlemin kalıcı özeti — ne zaman,
 * hangi model, hangi kayıt, hangi alanlar yazıldı, hangi kurallar denetlendi,
 * kim yaptı. Yalnızca eklenir; değiştirilmez, silinmez (Sorumluluk).
 *
 * @param sira  günlükteki sıra numarası (kayıtta verilir)
 * @param yapan kullanıcı adı; oturumsuz istekte null (yetki denetimi kapalı, S35)
 */
public record IslemKaydi(long sira, LocalDateTime zaman, String model, String islem, long kayitId,
        List<Alan> alanlar, List<String> kurallar, String yapan) {

    /** Yazılan bir alan ve değeri (gösterim metni). */
    public record Alan(String alan, String deger) {
        public Alan {
            Objects.requireNonNull(alan, "alan");
            Objects.requireNonNull(deger, "deger");
        }
    }

    public IslemKaydi {
        Objects.requireNonNull(zaman, "zaman");
        Objects.requireNonNull(model, "model");
        Objects.requireNonNull(islem, "islem");
        alanlar = List.copyOf(alanlar);
        kurallar = List.copyOf(kurallar);
    }
}
