package siirtfistik.cekirdek.kayitlar;

import java.util.List;
import java.util.Optional;
import siirtfistik.cekirdek.model.Kullanici;

/** Kullanıcılara erişim (K12, S22). */
public interface IKullaniciKayitlari {

    void ekle(Kullanici kullanici);

    /** Var olan kullanıcının ad-soyad, rol, parola ve aktiflik bilgisini yazar (ad değişmez). */
    void guncelle(Kullanici kullanici);

    /** Kullanıcı adı büyük/küçük harf duyarsızdır (saklarken küçük harf). */
    Optional<Kullanici> bul(String kullaniciAdi);

    /** Eklenme sırasıyla. */
    List<Kullanici> hepsi();
}
