package siirtfistik.cekirdek.hesaplayicilar;

import java.util.List;
import java.util.Objects;
import siirtfistik.cekirdek.degerler.Para;

/** Dönemdeki ödemelerden kesilenlerin tür başına toplamı (K41). */
public record KesintiOzeti(Donem donem, int odemeSayisi, Para odemeBrutuToplami, List<Tur> turler,
        Para kesintiToplami) {

    /** @param odemeSayisi bu türün uygulandığı ödeme sayısı */
    public record Tur(String tur, Para tutar, int odemeSayisi) {
        public Tur {
            Objects.requireNonNull(tur, "tur");
            Objects.requireNonNull(tutar, "tutar");
        }
    }

    public KesintiOzeti {
        Objects.requireNonNull(donem, "donem");
        Objects.requireNonNull(odemeBrutuToplami, "odemeBrutuToplami");
        Objects.requireNonNull(kesintiToplami, "kesintiToplami");
        turler = List.copyOf(Objects.requireNonNull(turler, "turler"));
    }
}
