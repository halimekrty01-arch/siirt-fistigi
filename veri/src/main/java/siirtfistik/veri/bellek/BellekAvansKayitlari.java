package siirtfistik.veri.bellek;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import siirtfistik.cekirdek.kayitlar.IAvansKayitlari;
import siirtfistik.cekirdek.model.Avans;

/** {@link IAvansKayitlari}'nın bellekteki uygulaması (K33). */
public final class BellekAvansKayitlari implements IAvansKayitlari {

    private final List<Avans> avanslar = new ArrayList<>();
    private long sonId;

    @Override
    public synchronized long yeniId() {
        return ++sonId;
    }

    @Override
    public synchronized void ekle(Avans avans) {
        avanslar.add(Objects.requireNonNull(avans, "avans"));
    }

    @Override
    public synchronized List<Avans> ureticininAvanslari(long ureticiId) {
        return avanslar.stream()
                .filter(a -> a.ureticiId() == ureticiId)
                .sorted(Comparator.comparing(Avans::verilisTarihi).thenComparing(Avans::id))
                .toList();
    }

    @Override
    public synchronized List<Avans> hepsi() {
        return List.copyOf(avanslar);
    }
}
