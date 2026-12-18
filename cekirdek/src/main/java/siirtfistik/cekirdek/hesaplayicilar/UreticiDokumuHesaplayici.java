package siirtfistik.cekirdek.hesaplayicilar;

import java.util.Comparator;
import java.util.List;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.model.Avans;
import siirtfistik.cekirdek.model.Odeme;

/**
 * Üretici hesap dökümü (Gİ-21; K23, K41). Saf hesap: verilen kayıtları döneme
 * göre süzer ve toplar; yeni yuvarlama yok. Hangi kayıt hangi güne göre döneme
 * girer — VARSAYIM (S30): fiş teslim (tartım) günü, avans veriliş günü, ödeme
 * ödeme günü. Kayıtlar bu üreticiye ait olmalıdır.
 */
public final class UreticiDokumuHesaplayici {

    private UreticiDokumuHesaplayici() {
    }

    public static UreticiDokumu hesapla(long ureticiId, Donem donem, List<RaporTeslimati> teslimatlar,
            List<Avans> avanslar, List<Odeme> odemeler) {
        if (teslimatlar.stream().anyMatch(t -> t.ureticiId() != ureticiId)
                || avanslar.stream().anyMatch(a -> a.ureticiId() != ureticiId)
                || odemeler.stream().anyMatch(o -> o.ureticiId() != ureticiId)) {
            throw new IllegalArgumentException("Dökümde başka üreticinin kaydı var.");
        }
        List<RaporTeslimati> t = teslimatlar.stream()
                .filter(x -> donem.icerir(x.teslimGunu()))
                .sorted(Comparator.comparing(RaporTeslimati::teslimGunu).thenComparingLong(RaporTeslimati::fisId))
                .toList();
        List<Avans> a = avanslar.stream()
                .filter(x -> donem.icerir(x.verilisTarihi()))
                .sorted(Comparator.comparing(Avans::verilisTarihi).thenComparingLong(Avans::id))
                .toList();
        List<Odeme> o = odemeler.stream()
                .filter(x -> donem.icerir(x.odemeTarihi()))
                .sorted(Comparator.comparing(Odeme::odemeTarihi).thenComparingLong(Odeme::id))
                .toList();

        List<UreticiDokumu.OdemeSatiri> satirlar = o.stream()
                .map(x -> new UreticiDokumu.OdemeSatiri(x,
                        Para.hepsiniTopla(x.kesintiler().stream().map(Odeme.KesintiSatiri::tutar).toList()),
                        Para.hepsiniTopla(x.avansMahsuplari().stream().map(Odeme.AvansMahsubu::tutar).toList())))
                .toList();

        return new UreticiDokumu(ureticiId, donem, t, AlimToplami.topla(t), a,
                Para.hepsiniTopla(a.stream().map(Avans::tutar).toList()), satirlar,
                Para.hepsiniTopla(o.stream().map(Odeme::odemeBrutu).toList()),
                Para.hepsiniTopla(satirlar.stream().map(UreticiDokumu.OdemeSatiri::kesintiToplami).toList()),
                Para.hepsiniTopla(satirlar.stream().map(UreticiDokumu.OdemeSatiri::mahsupToplami).toList()),
                Para.hepsiniTopla(o.stream().map(Odeme::netOdeme).toList()));
    }
}
