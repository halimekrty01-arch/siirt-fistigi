package siirtfistik.cekirdek.hesaplayicilar;

import java.util.Objects;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.degerler.Oran;

/**
 * Net ağırlık hesabının girdisi (K23): kantarda ve numunede ölçülenler.
 *
 * <p>Burada yalnızca "boş olamaz" denetlenir. "Dara brütten küçük olmalı" gibi
 * kurallar {@link NetAgirlikHesaplayici}'dedir; böylece kural ihlali her zaman
 * {@link siirtfistik.cekirdek.kurallar.IsKuraliIhlali} olarak, tek yerden gelir.
 *
 * <p>VARSAYIM (DOĞRULANMALI) — S4: dara toplam kg olarak girilir.
 */
public record TartimOlcumu(Agirlik brut, Agirlik dara, Oran nemOrani, Oran yabanciMaddeOrani) {

    public TartimOlcumu {
        Objects.requireNonNull(brut, "brut");
        Objects.requireNonNull(dara, "dara");
        Objects.requireNonNull(nemOrani, "nemOrani");
        Objects.requireNonNull(yabanciMaddeOrani, "yabanciMaddeOrani");
    }
}
