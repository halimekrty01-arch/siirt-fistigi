package siirtfistik.cekirdek.model;

import java.time.LocalDate;
import java.util.Objects;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.degerler.Oran;

/**
 * Bir teslimatın kantar fişi (Gİ-04, Gİ-05). İngilizce: WeighingTicket.
 *
 * <p>VARSAYIM (DOĞRULANMALI) — S4, K16: düşümler ve net ağırlık fiş oluşurken
 * hesaplanır ve fişte saklanır; ödemede yeniden hesaplanmaz. Bu kayıt hesabı
 * YAPMAZ, yalnızca sonucu taşır; hesap NetAgirlikHesaplayici'de (Adım 7).
 *
 * <p>"Ödendi mi?" bilgisi burada değil, {@link Odeme#fisIdleri()} içindedir.
 *
 * <p>Bilerek eksik — AÇIK: tartım saati (S16); aynı gün birden fazla
 * teslimatın birleşip birleşmeyeceği (S15).
 */
public record KantarFisi(
        long id,
        long ureticiId,
        LocalDate teslimTarihi,
        Agirlik brut,
        Agirlik dara,
        Oran nemOrani,
        Oran yabanciMaddeOrani,
        String kaliteSinifiKodu,
        Agirlik nemDusumu,
        Agirlik yabanciMaddeDusumu,
        Agirlik net) {

    public KantarFisi {
        Objects.requireNonNull(teslimTarihi, "teslimTarihi");
        Objects.requireNonNull(brut, "brut");
        Objects.requireNonNull(dara, "dara");
        Objects.requireNonNull(nemOrani, "nemOrani");
        Objects.requireNonNull(yabanciMaddeOrani, "yabanciMaddeOrani");
        Objects.requireNonNull(kaliteSinifiKodu, "kaliteSinifiKodu");
        Objects.requireNonNull(nemDusumu, "nemDusumu");
        Objects.requireNonNull(yabanciMaddeDusumu, "yabanciMaddeDusumu");
        Objects.requireNonNull(net, "net");
    }
}
