package siirtfistik.cekirdek.hesaplayicilar;

import java.util.Objects;
import siirtfistik.cekirdek.degerler.Agirlik;

/**
 * Net ağırlık hesabının sonucu (K23). Fişte saklanacak her ara değeri taşır
 * (GİO-08): üreticiye "neden bu kadar düşüldü?" sorusunun cevabı buradadır.
 *
 * @param tartimNeti         brüt − dara
 * @param nemDusumu          tartım netinin nem oranı kadarı (grama yuvarlanmış)
 * @param yabanciMaddeDusumu tartım netinin yabancı madde oranı kadarı (grama yuvarlanmış)
 * @param net                tartimNeti − nemDusumu − yabanciMaddeDusumu
 */
public record NetAgirlikSonucu(Agirlik tartimNeti, Agirlik nemDusumu, Agirlik yabanciMaddeDusumu, Agirlik net) {

    public NetAgirlikSonucu {
        Objects.requireNonNull(tartimNeti, "tartimNeti");
        Objects.requireNonNull(nemDusumu, "nemDusumu");
        Objects.requireNonNull(yabanciMaddeDusumu, "yabanciMaddeDusumu");
        Objects.requireNonNull(net, "net");
    }
}
