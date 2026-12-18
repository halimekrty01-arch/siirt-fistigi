package siirtfistik.veri.bellek;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import siirtfistik.cekirdek.kayitlar.IDepoGirisiKayitlari;
import siirtfistik.cekirdek.model.DepoGirisi;

/** {@link IDepoGirisiKayitlari}'nın bellekteki uygulaması (K33, K40). */
public final class BellekDepoGirisiKayitlari implements IDepoGirisiKayitlari {

    private final List<DepoGirisi> girisler = new ArrayList<>();
    private long sonId;

    @Override
    public synchronized long yeniId() {
        return ++sonId;
    }

    @Override
    public synchronized void ekle(DepoGirisi giris) {
        girisler.add(Objects.requireNonNull(giris, "giris"));
    }

    @Override
    public synchronized Optional<DepoGirisi> fisinGirisi(long fisId) {
        return girisler.stream().filter(g -> g.fisId() == fisId).findFirst();
    }

    @Override
    public synchronized List<DepoGirisi> hepsi() {
        return List.copyOf(girisler);
    }
}
