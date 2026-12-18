package siirtfistik.veri.bellek;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import siirtfistik.cekirdek.kayitlar.IKaliteAnaliziKayitlari;
import siirtfistik.cekirdek.model.KaliteAnalizi;

/**
 * {@link IKaliteAnaliziKayitlari}'nın bellekteki uygulaması (K33). Aynı fişe
 * ikinci analiz eklenemez — iş kuralı akışta denetlenir; bu, veri katmanında
 * son güvencedir (veritabanında benzersizlik kısıtı olacak).
 */
public final class BellekKaliteAnaliziKayitlari implements IKaliteAnaliziKayitlari {

    private final List<KaliteAnalizi> analizler = new ArrayList<>();

    @Override
    public synchronized void ekle(KaliteAnalizi analiz) {
        Objects.requireNonNull(analiz, "analiz");
        if (fisinAnalizi(analiz.fisId()).isPresent()) {
            throw new IllegalStateException("Fiş #" + analiz.fisId() + " için analiz zaten var.");
        }
        analizler.add(analiz);
    }

    @Override
    public synchronized Optional<KaliteAnalizi> fisinAnalizi(long fisId) {
        return analizler.stream().filter(a -> a.fisId() == fisId).findFirst();
    }

    @Override
    public synchronized List<KaliteAnalizi> hepsi() {
        return List.copyOf(analizler);
    }
}
