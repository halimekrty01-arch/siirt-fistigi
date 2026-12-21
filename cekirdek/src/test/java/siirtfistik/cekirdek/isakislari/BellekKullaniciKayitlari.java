package siirtfistik.cekirdek.isakislari;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import siirtfistik.cekirdek.kayitlar.IKullaniciKayitlari;
import siirtfistik.cekirdek.model.Kullanici;

/** Testler için bellekte kullanıcı kayıtları (gerçek uygulama: SqliteKullaniciKayitlari). */
final class BellekKullaniciKayitlari implements IKullaniciKayitlari {

    private final List<Kullanici> liste = new ArrayList<>();

    @Override
    public void ekle(Kullanici k) {
        if (bul(k.kullaniciAdi()).isPresent()) {
            throw new IllegalStateException("benzersizlik");
        }
        liste.add(k);
    }

    @Override
    public void guncelle(Kullanici k) {
        for (int i = 0; i < liste.size(); i++) {
            if (liste.get(i).kullaniciAdi().equals(k.kullaniciAdi())) {
                liste.set(i, k);
                return;
            }
        }
        throw new IllegalStateException("yok: " + k.kullaniciAdi());
    }

    @Override
    public Optional<Kullanici> bul(String ad) {
        return liste.stream().filter(k -> k.kullaniciAdi().equals(ad)).findFirst();
    }

    @Override
    public List<Kullanici> hepsi() {
        return List.copyOf(liste);
    }
}
