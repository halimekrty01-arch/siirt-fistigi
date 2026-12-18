package siirtfistik.cekirdek.hesaplayicilar;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Günlük alım özeti (Gİ-21; K23, K41). Saf hesap. Fiş, teslim (tartım) gününe
 * göre gruplanır — VARSAYIM (S30). Fiş gelmeyen günler listelenmez.
 */
public final class GunlukAlimHesaplayici {

    private GunlukAlimHesaplayici() {
    }

    public static GunlukAlimOzeti hesapla(Donem donem, List<RaporTeslimati> teslimatlar) {
        List<RaporTeslimati> donemdekiler = teslimatlar.stream().filter(t -> donem.icerir(t.teslimGunu())).toList();
        Map<LocalDate, List<RaporTeslimati>> gunlere = donemdekiler.stream()
                .collect(Collectors.groupingBy(RaporTeslimati::teslimGunu, TreeMap::new, Collectors.toList()));
        List<GunlukAlimOzeti.Gun> gunler = gunlere.entrySet().stream()
                .map(e -> new GunlukAlimOzeti.Gun(e.getKey(), AlimToplami.topla(e.getValue())))
                .toList();
        return new GunlukAlimOzeti(donem, gunler, AlimToplami.topla(donemdekiler));
    }
}
