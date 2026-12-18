package siirtfistik.veri.bellek;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import siirtfistik.cekirdek.kayitlar.IFisFiyatiKayitlari;
import siirtfistik.cekirdek.model.FisFiyati;

/**
 * {@link IFisFiyatiKayitlari}'nın bellekteki uygulaması (K33). Aynı fişe ikinci
 * fiyat eklenemez — kural akışta denetlenir; bu, veri katmanında son güvencedir.
 */
public final class BellekFisFiyatiKayitlari implements IFisFiyatiKayitlari {

    private final List<FisFiyati> fiyatlar = new ArrayList<>();

    @Override
    public synchronized void ekle(FisFiyati fiyat) {
        Objects.requireNonNull(fiyat, "fiyat");
        if (fisinFiyati(fiyat.fisId()).isPresent()) {
            throw new IllegalStateException("Fiş #" + fiyat.fisId() + " zaten fiyatlandırılmış.");
        }
        fiyatlar.add(fiyat);
    }

    @Override
    public synchronized Optional<FisFiyati> fisinFiyati(long fisId) {
        return fiyatlar.stream().filter(f -> f.fisId() == fisId).findFirst();
    }

    @Override
    public synchronized List<FisFiyati> hepsi() {
        return List.copyOf(fiyatlar);
    }
}
