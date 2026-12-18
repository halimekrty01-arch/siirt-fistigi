package siirtfistik.veri.bellek;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import siirtfistik.cekirdek.kayitlar.IKaliteSinifiKayitlari;
import siirtfistik.cekirdek.model.KaliteSinifi;

/** {@link IKaliteSinifiKayitlari}'nın bellekteki uygulaması (K33). Kod benzersizdir. */
public final class BellekKaliteSinifiKayitlari implements IKaliteSinifiKayitlari {

    private final List<KaliteSinifi> siniflar = new ArrayList<>();

    @Override
    public synchronized void ekle(KaliteSinifi sinif) {
        Objects.requireNonNull(sinif, "sinif");
        if (bul(sinif.kod()).isPresent()) {
            throw new IllegalArgumentException("Bu kodla bir sınıf zaten var: " + sinif.kod());
        }
        siniflar.add(sinif);
    }

    @Override
    public synchronized Optional<KaliteSinifi> bul(String kod) {
        return siniflar.stream().filter(s -> s.kod().equals(kod)).findFirst();
    }

    @Override
    public synchronized List<KaliteSinifi> hepsi() {
        return List.copyOf(siniflar);
    }
}
