package siirtfistik.cekirdek.hesaplayicilar;

import java.util.List;
import java.util.Objects;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.model.Odeme.KesintiSatiri;

/**
 * {@link KesintiHesaplayici}'nın sonucu: tür başına bir satır, toplam ve
 * kesintiler sonrası kalan (avans mahsubundan ÖNCEKİ tutar, K16).
 */
public record KesintiSonucu(Para odemeBrutu, List<KesintiSatiri> satirlar, Para toplam, Para kalan) {

    public KesintiSonucu {
        Objects.requireNonNull(odemeBrutu, "odemeBrutu");
        Objects.requireNonNull(toplam, "toplam");
        Objects.requireNonNull(kalan, "kalan");
        satirlar = List.copyOf(Objects.requireNonNull(satirlar, "satirlar"));
    }
}
