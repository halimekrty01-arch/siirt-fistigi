package siirtfistik.cekirdek.model;

import java.time.LocalDateTime;
import java.util.Objects;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.degerler.Oran;

/**
 * Bir kantar fişinin kalite analizi (Gİ-05, Gİ-07; K35, K36): ölçülen oranlar,
 * atanan sınıf ve bunlardan hesaplanan düşümler ile kesin net.
 *
 * <p>Her fişin en fazla bir analizi vardır ve tek sınıfı vardır — bir
 * teslimatın sınıflara bölünmesi AÇIK (Gİ-08, S6). Düşümler ve net analiz
 * girilirken hesaplanıp saklanır; ödemede yeniden hesaplanmaz (S4).
 *
 * <p>Yabancı madde oranına boş kabuk ve çürük dahildir — VARSAYIM
 * (DOĞRULANMALI), S17.
 */
public record KaliteAnalizi(
        long fisId,
        LocalDateTime zaman,
        String kaliteSinifiKodu,
        Oran nemOrani,
        Oran yabanciMaddeOrani,
        Agirlik nemDusumu,
        Agirlik yabanciMaddeDusumu,
        Agirlik net) {

    public KaliteAnalizi {
        Objects.requireNonNull(zaman, "zaman");
        Objects.requireNonNull(kaliteSinifiKodu, "kaliteSinifiKodu");
        Objects.requireNonNull(nemOrani, "nemOrani");
        Objects.requireNonNull(yabanciMaddeOrani, "yabanciMaddeOrani");
        Objects.requireNonNull(nemDusumu, "nemDusumu");
        Objects.requireNonNull(yabanciMaddeDusumu, "yabanciMaddeDusumu");
        Objects.requireNonNull(net, "net");
    }
}
