package siirtfistik.cekirdek.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import siirtfistik.cekirdek.degerler.Oran;

/**
 * Geçerlilik tarihli bir kesinti oranı (Gİ-13, K14). İngilizce:
 * AdvanceDeduction'ın kesinti yarısı.
 *
 * <p>{@code tur} bir enum değil düz metindir: hangi kesinti türlerinin olduğu
 * AÇIK (S8). Tür listesi kodda sabitlenirse yeni bir tür kod değişikliği
 * gerektirirdi (GİO-07).
 *
 * <p>VARSAYIM (DOĞRULANMALI) — K14: başlangıç ve bitiş günleri dahil;
 * {@code bitis} boşsa süresiz.
 */
public record KesintiParametresi(
        long id, String tur, Oran oran, LocalDate baslangic, Optional<LocalDate> bitis) {

    public KesintiParametresi {
        Objects.requireNonNull(tur, "tur");
        Objects.requireNonNull(oran, "oran");
        Objects.requireNonNull(baslangic, "baslangic");
        Objects.requireNonNull(bitis, "bitis (süresizse Optional.empty())");
    }
}
