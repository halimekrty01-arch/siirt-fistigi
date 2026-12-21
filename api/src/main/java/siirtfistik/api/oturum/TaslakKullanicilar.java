package siirtfistik.api.oturum;

import java.security.SecureRandom;
import java.util.List;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import siirtfistik.api.ortak.ITaslakVeri;
import siirtfistik.cekirdek.degerler.ParolaOzeti;
import siirtfistik.cekirdek.kayitlar.IKullaniciKayitlari;
import siirtfistik.cekirdek.model.Kullanici;
import siirtfistik.cekirdek.model.Rol;

/**
 * TASLAK VERİ: her rolden bir örnek hesap (K54). Kişi adları uydurmadır;
 * yönetici hesabı projeyi geliştiren öğrencinin adını taşır (kullanıcı isteği).
 * <b>Parola kullanıcı adıyla aynıdır</b> (ör. {@code muhasebe} / {@code muhasebe}):
 * yalnızca gösterim için; giriş ekranı bunları "örnek hesap" diye listeler.
 *
 * <p>Diğer örneklerden ayrı karar: üretici olan eski bir veritabanında da
 * kullanıcı tablosu boşsa hesaplar eklenir (yoksa kimse giriş yapamazdı).
 */
@Component
@Order(0)
class TaslakKullanicilar implements ITaslakVeri {

    private final IKullaniciKayitlari kullanicilar;

    TaslakKullanicilar(IKullaniciKayitlari kullanicilar) {
        this.kullanicilar = kullanicilar;
    }

    @Override
    public void yukle() {
        if (!kullanicilar.hepsi().isEmpty()) {
            return;
        }
        SecureRandom rastgele = new SecureRandom();
        List.of(
                new Object[] {"kantar", "Hasan Demirci", Rol.KANTAR_GOREVLISI},
                new Object[] {"kalite", "Elif Aydın", Rol.KALITE_KONTROLCU},
                new Object[] {"muhasebe", "Ayşe Yıldız", Rol.MUHASEBE},
                new Object[] {"depo", "Murat Çelik", Rol.DEPO_SORUMLUSU},
                new Object[] {"yonetici", "Halime Kurtay", Rol.YONETICI})
                .forEach(s -> kullanicilar.ekle(new Kullanici((String) s[0], (String) s[1], (Rol) s[2],
                        ParolaOzeti.olustur((String) s[0], rastgele))));
    }
}
