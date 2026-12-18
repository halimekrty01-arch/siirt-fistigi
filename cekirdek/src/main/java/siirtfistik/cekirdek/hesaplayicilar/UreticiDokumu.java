package siirtfistik.cekirdek.hesaplayicilar;

import java.util.List;
import java.util.Objects;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.model.Avans;
import siirtfistik.cekirdek.model.Odeme;

/**
 * Üretici hesap dökümü (K41): dönemdeki teslimatlar, avanslar, ödemeler ve
 * toplamları. Bugünkü açık avans ve ödenecek net burada değil; Ödeme
 * modülünün hesap özetinden okunur (aynı sayı iki yerde hesaplanmasın).
 */
public record UreticiDokumu(
        long ureticiId,
        Donem donem,
        List<RaporTeslimati> teslimatlar,
        AlimToplami teslimatToplami,
        List<Avans> avanslar,
        Para avansToplami,
        List<OdemeSatiri> odemeler,
        Para odemeBrutuToplami,
        Para kesintiToplami,
        Para mahsupToplami,
        Para netOdemeToplami) {

    /** Dökümde bir ödeme ve o ödemedeki kesinti ve mahsup toplamları. */
    public record OdemeSatiri(Odeme odeme, Para kesintiToplami, Para mahsupToplami) {
        public OdemeSatiri {
            Objects.requireNonNull(odeme, "odeme");
            Objects.requireNonNull(kesintiToplami, "kesintiToplami");
            Objects.requireNonNull(mahsupToplami, "mahsupToplami");
        }
    }

    public UreticiDokumu {
        Objects.requireNonNull(donem, "donem");
        Objects.requireNonNull(teslimatToplami, "teslimatToplami");
        Objects.requireNonNull(avansToplami, "avansToplami");
        Objects.requireNonNull(odemeBrutuToplami, "odemeBrutuToplami");
        Objects.requireNonNull(kesintiToplami, "kesintiToplami");
        Objects.requireNonNull(mahsupToplami, "mahsupToplami");
        Objects.requireNonNull(netOdemeToplami, "netOdemeToplami");
        teslimatlar = List.copyOf(Objects.requireNonNull(teslimatlar, "teslimatlar"));
        avanslar = List.copyOf(Objects.requireNonNull(avanslar, "avanslar"));
        odemeler = List.copyOf(Objects.requireNonNull(odemeler, "odemeler"));
    }
}
