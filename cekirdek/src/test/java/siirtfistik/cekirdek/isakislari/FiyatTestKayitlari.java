package siirtfistik.cekirdek.isakislari;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import siirtfistik.cekirdek.kayitlar.IFisFiyatiKayitlari;
import siirtfistik.cekirdek.kayitlar.IGunlukFiyatKayitlari;
import siirtfistik.cekirdek.kayitlar.IKaliteAnaliziKayitlari;
import siirtfistik.cekirdek.kayitlar.IKaliteSinifiKayitlari;
import siirtfistik.cekirdek.kayitlar.IKantarFisiKayitlari;
import siirtfistik.cekirdek.model.FisFiyati;
import siirtfistik.cekirdek.model.GunlukFiyat;
import siirtfistik.cekirdek.model.KaliteAnalizi;
import siirtfistik.cekirdek.model.KaliteSinifi;
import siirtfistik.cekirdek.model.KantarFisi;

/** Fiyat testlerinin basit liste kayıtları (sahte veritabanı değil; yalnızca liste). */
final class FiyatTestKayitlari {

    private FiyatTestKayitlari() {
    }

    static final class Fisler implements IKantarFisiKayitlari {
        final List<KantarFisi> liste = new ArrayList<>();
        @Override public long yeniId() { return liste.size() + 1; }
        @Override public void ekle(KantarFisi f) { liste.add(f); }
        @Override public void guncelle(KantarFisi f) { liste.replaceAll(e -> e.id() == f.id() ? f : e); }
        @Override public Optional<KantarFisi> bul(long id) { return liste.stream().filter(f -> f.id() == id).findFirst(); }
        @Override public List<KantarFisi> ureticininFisleri(long u) { return liste.stream().filter(f -> f.ureticiId() == u).toList(); }
        @Override public List<KantarFisi> hepsi() { return List.copyOf(liste); }
    }

    static final class Siniflar implements IKaliteSinifiKayitlari {
        final List<KaliteSinifi> liste = new ArrayList<>(List.of(
                new KaliteSinifi("ANA_CITLAK_1", "1. Sınıf Ana Çıtlak", true),
                new KaliteSinifi("ESKI", "Kaldırılmış sınıf", false)));
        @Override public void ekle(KaliteSinifi s) { liste.add(s); }
        @Override public Optional<KaliteSinifi> bul(String k) { return liste.stream().filter(s -> s.kod().equals(k)).findFirst(); }
        @Override public List<KaliteSinifi> hepsi() { return List.copyOf(liste); }
    }

    static final class Analizler implements IKaliteAnaliziKayitlari {
        final List<KaliteAnalizi> liste = new ArrayList<>();
        @Override public void ekle(KaliteAnalizi a) { liste.add(a); }
        @Override public Optional<KaliteAnalizi> fisinAnalizi(long f) { return liste.stream().filter(a -> a.fisId() == f).findFirst(); }
        @Override public List<KaliteAnalizi> hepsi() { return List.copyOf(liste); }
    }

    static final class GunlukFiyatlar implements IGunlukFiyatKayitlari {
        final List<GunlukFiyat> liste = new ArrayList<>();
        @Override public void ekle(GunlukFiyat f) { liste.add(f); }
        @Override public Optional<GunlukFiyat> bul(LocalDate t, String k) {
            return liste.stream().filter(f -> f.tarih().equals(t) && f.kaliteSinifiKodu().equals(k)).findFirst();
        }
        @Override public List<GunlukFiyat> gununFiyatlari(LocalDate t) { return liste.stream().filter(f -> f.tarih().equals(t)).toList(); }
        @Override public List<GunlukFiyat> hepsi() { return List.copyOf(liste); }
    }

    static final class FisFiyatlari implements IFisFiyatiKayitlari {
        final List<FisFiyati> liste = new ArrayList<>();
        @Override public void ekle(FisFiyati f) { liste.add(f); }
        @Override public Optional<FisFiyati> fisinFiyati(long f) { return liste.stream().filter(x -> x.fisId() == f).findFirst(); }
        @Override public List<FisFiyati> hepsi() { return List.copyOf(liste); }
    }
}
