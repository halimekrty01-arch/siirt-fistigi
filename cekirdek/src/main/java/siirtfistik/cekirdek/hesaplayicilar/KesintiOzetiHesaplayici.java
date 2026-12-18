package siirtfistik.cekirdek.hesaplayicilar;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.model.Odeme;

/**
 * Dönemsel kesinti özeti (Gİ-21; K23, K41). Saf hesap. Ödeme, ödeme gününe göre
 * döneme girer — VARSAYIM (S30). Yalnızca kaydedilmiş ödemelerdeki kesintiler
 * sayılır (ödenmemiş fiş için kesinti yok). Türler büyük/küçük harf farkı
 * gözetmeden birleştirilir (K38 ile aynı); ilk görülen yazılış gösterilir.
 */
public final class KesintiOzetiHesaplayici {

    private static final Locale TURKCE = Locale.forLanguageTag("tr");

    private KesintiOzetiHesaplayici() {
    }

    public static KesintiOzeti hesapla(Donem donem, List<Odeme> odemeler) {
        List<Odeme> donemdekiler = odemeler.stream().filter(o -> donem.icerir(o.odemeTarihi())).toList();

        Map<String, String> adlar = new LinkedHashMap<>();
        Map<String, List<Para>> tutarlar = new LinkedHashMap<>();
        for (Odeme o : donemdekiler) {
            for (Odeme.KesintiSatiri k : o.kesintiler()) {
                String anahtar = k.tur().strip().toLowerCase(TURKCE);
                adlar.putIfAbsent(anahtar, k.tur().strip());
                tutarlar.computeIfAbsent(anahtar, x -> new ArrayList<>()).add(k.tutar());
            }
        }
        List<KesintiOzeti.Tur> turler = tutarlar.entrySet().stream()
                .map(e -> new KesintiOzeti.Tur(adlar.get(e.getKey()), Para.hepsiniTopla(e.getValue()), e.getValue().size()))
                .toList();

        return new KesintiOzeti(donem, donemdekiler.size(),
                Para.hepsiniTopla(donemdekiler.stream().map(Odeme::odemeBrutu).toList()), turler,
                Para.hepsiniTopla(turler.stream().map(KesintiOzeti.Tur::tutar).toList()));
    }
}
