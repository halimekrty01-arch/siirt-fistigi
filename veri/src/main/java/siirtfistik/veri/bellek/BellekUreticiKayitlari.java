package siirtfistik.veri.bellek;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import siirtfistik.cekirdek.degerler.KimlikNo;
import siirtfistik.cekirdek.kayitlar.IUreticiKayitlari;
import siirtfistik.cekirdek.model.Uretici;

/**
 * {@link IUreticiKayitlari}'nın bellekte tutulan uygulaması (K33). Uygulama
 * kapanınca veri kaybolur — VARSAYIM (DOĞRULANMALI): prototip için yeterli;
 * kalıcı saklama (SQLite, K5) ayrı adımda aynı arayüzle eklenecek.
 *
 * <p>{@code synchronized}: web sunucusu istekleri aynı anda işleyebilir;
 * iki istek aynı numarayı almasın diye.
 */
public final class BellekUreticiKayitlari implements IUreticiKayitlari {

    private final List<Uretici> ureticiler = new ArrayList<>();
    private long sonId;

    @Override
    public synchronized long yeniId() {
        return ++sonId;
    }

    @Override
    public synchronized void ekle(Uretici uretici) {
        ureticiler.add(Objects.requireNonNull(uretici, "uretici"));
    }

    @Override
    public synchronized Optional<Uretici> bul(long id) {
        return ureticiler.stream().filter(u -> u.id() == id).findFirst();
    }

    @Override
    public synchronized Optional<Uretici> kimlikNoIleBul(KimlikNo kimlikNo) {
        return ureticiler.stream().filter(u -> u.kimlikNo().equals(kimlikNo)).findFirst();
    }

    @Override
    public synchronized List<Uretici> hepsi() {
        return List.copyOf(ureticiler);
    }
}
