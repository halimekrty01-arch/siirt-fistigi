package siirtfistik.veri.bellek;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import siirtfistik.cekirdek.kayitlar.IKantarFisiKayitlari;
import siirtfistik.cekirdek.model.KantarFisi;

/**
 * {@link IKantarFisiKayitlari}'nın bellekte tutulan uygulaması (K33). Uygulama
 * kapanınca veri kaybolur — VARSAYIM (DOĞRULANMALI), yalnızca prototip için.
 */
public final class BellekKantarFisiKayitlari implements IKantarFisiKayitlari {

    private final List<KantarFisi> fisler = new ArrayList<>();
    private long sonId;

    @Override
    public synchronized long yeniId() {
        return ++sonId;
    }

    @Override
    public synchronized void ekle(KantarFisi fis) {
        fisler.add(Objects.requireNonNull(fis, "fis"));
    }

    @Override
    public synchronized void guncelle(KantarFisi fis) {
        Objects.requireNonNull(fis, "fis");
        for (int i = 0; i < fisler.size(); i++) {
            if (fisler.get(i).id() == fis.id()) {
                fisler.set(i, fis);
                return;
            }
        }
        throw new IllegalArgumentException("Güncellenecek fiş yok: #" + fis.id());
    }

    @Override
    public synchronized Optional<KantarFisi> bul(long id) {
        return fisler.stream().filter(f -> f.id() == id).findFirst();
    }

    @Override
    public synchronized List<KantarFisi> ureticininFisleri(long ureticiId) {
        return fisler.stream().filter(f -> f.ureticiId() == ureticiId).toList();
    }

    @Override
    public synchronized List<KantarFisi> hepsi() {
        return List.copyOf(fisler);
    }
}
