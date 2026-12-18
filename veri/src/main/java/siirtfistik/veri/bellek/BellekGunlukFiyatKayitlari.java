package siirtfistik.veri.bellek;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import siirtfistik.cekirdek.kayitlar.IGunlukFiyatKayitlari;
import siirtfistik.cekirdek.model.GunlukFiyat;

/**
 * {@link IGunlukFiyatKayitlari}'nın bellekteki uygulaması (K33). Aynı gün +
 * sınıfa ikinci fiyat eklenemez — kural akışta denetlenir (S16); bu, veri
 * katmanında son güvencedir.
 */
public final class BellekGunlukFiyatKayitlari implements IGunlukFiyatKayitlari {

    private final List<GunlukFiyat> fiyatlar = new ArrayList<>();

    @Override
    public synchronized void ekle(GunlukFiyat fiyat) {
        Objects.requireNonNull(fiyat, "fiyat");
        if (bul(fiyat.tarih(), fiyat.kaliteSinifiKodu()).isPresent()) {
            throw new IllegalStateException(fiyat.tarih() + " / " + fiyat.kaliteSinifiKodu() + " fiyatı zaten var.");
        }
        fiyatlar.add(fiyat);
    }

    @Override
    public synchronized Optional<GunlukFiyat> bul(LocalDate tarih, String kaliteSinifiKodu) {
        return fiyatlar.stream()
                .filter(f -> f.tarih().equals(tarih) && f.kaliteSinifiKodu().equals(kaliteSinifiKodu))
                .findFirst();
    }

    @Override
    public synchronized List<GunlukFiyat> gununFiyatlari(LocalDate tarih) {
        return fiyatlar.stream().filter(f -> f.tarih().equals(tarih)).toList();
    }

    @Override
    public synchronized List<GunlukFiyat> hepsi() {
        return fiyatlar.stream().sorted(Comparator.comparing(GunlukFiyat::tarih)).toList();
    }
}
