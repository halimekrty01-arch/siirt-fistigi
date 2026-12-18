package siirtfistik.veri.bellek;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import siirtfistik.cekirdek.kayitlar.IKesintiParametresiKayitlari;
import siirtfistik.cekirdek.model.KesintiParametresi;

/** {@link IKesintiParametresiKayitlari}'nın bellekteki uygulaması (K33). Çakışma kuralı akışta (K38). */
public final class BellekKesintiParametresiKayitlari implements IKesintiParametresiKayitlari {

    private final List<KesintiParametresi> parametreler = new ArrayList<>();
    private long sonId;

    @Override
    public synchronized long yeniId() {
        return ++sonId;
    }

    @Override
    public synchronized void ekle(KesintiParametresi parametre) {
        parametreler.add(Objects.requireNonNull(parametre, "parametre"));
    }

    @Override
    public synchronized void guncelle(KesintiParametresi parametre) {
        Objects.requireNonNull(parametre, "parametre");
        for (int i = 0; i < parametreler.size(); i++) {
            if (parametreler.get(i).id() == parametre.id()) {
                parametreler.set(i, parametre);
                return;
            }
        }
        throw new IllegalArgumentException("Güncellenecek kesinti parametresi yok: #" + parametre.id());
    }

    @Override
    public synchronized Optional<KesintiParametresi> bul(long id) {
        return parametreler.stream().filter(p -> p.id() == id).findFirst();
    }

    @Override
    public synchronized List<KesintiParametresi> hepsi() {
        return List.copyOf(parametreler);
    }
}
