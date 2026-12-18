package siirtfistik.veri.bellek;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import siirtfistik.cekirdek.kayitlar.IOdemeKayitlari;
import siirtfistik.cekirdek.model.Odeme;

/** {@link IOdemeKayitlari}'nın bellekteki uygulaması (K33, K39). Ödeme değişmez; güncelleme yok (S28). */
public final class BellekOdemeKayitlari implements IOdemeKayitlari {

    private final List<Odeme> odemeler = new ArrayList<>();
    private long sonId;

    @Override
    public synchronized long yeniId() {
        return ++sonId;
    }

    @Override
    public synchronized void ekle(Odeme odeme) {
        odemeler.add(Objects.requireNonNull(odeme, "odeme"));
    }

    @Override
    public synchronized List<Odeme> ureticininOdemeleri(long ureticiId) {
        return odemeler.stream().filter(o -> o.ureticiId() == ureticiId).toList();
    }

    @Override
    public synchronized List<Odeme> hepsi() {
        return List.copyOf(odemeler);
    }
}
