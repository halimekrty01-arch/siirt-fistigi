package siirtfistik.cekirdek.hesaplayicilar;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.degerler.Para;

/**
 * Bir fiş kümesinin toplamı (K41). Kesin net ve tutar yalnızca o değeri olan
 * fişlerden toplanır; kaç fişin değeri olduğu ayrıca verilir, böylece "henüz
 * yok" ile "0" karışmaz.
 */
public record AlimToplami(int fisSayisi, Agirlik tartimNeti, int kaliteliFisSayisi, Agirlik kesinNet,
        int fiyatliFisSayisi, Para tutar) {

    public AlimToplami {
        Objects.requireNonNull(tartimNeti, "tartimNeti");
        Objects.requireNonNull(kesinNet, "kesinNet");
        Objects.requireNonNull(tutar, "tutar");
    }

    public static AlimToplami topla(List<RaporTeslimati> teslimatlar) {
        List<Agirlik> kesin = teslimatlar.stream().map(RaporTeslimati::kesinNet).flatMap(Optional::stream).toList();
        List<Para> tutar = teslimatlar.stream().map(RaporTeslimati::tutar).flatMap(Optional::stream).toList();
        return new AlimToplami(teslimatlar.size(),
                Agirlik.hepsiniTopla(teslimatlar.stream().map(RaporTeslimati::tartimNeti).toList()),
                kesin.size(), Agirlik.hepsiniTopla(kesin), tutar.size(), Para.hepsiniTopla(tutar));
    }
}
