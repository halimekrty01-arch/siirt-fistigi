package siirtfistik.cekirdek.kayitlar;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import siirtfistik.cekirdek.model.GunlukFiyat;

/** Günlük fiyatlara erişim (K12, K37). Bir gün + sınıf için en fazla bir fiyat (S16). */
public interface IGunlukFiyatKayitlari {

    void ekle(GunlukFiyat fiyat);

    Optional<GunlukFiyat> bul(LocalDate tarih, String kaliteSinifiKodu);

    List<GunlukFiyat> gununFiyatlari(LocalDate tarih);

    /** Tarihe, sonra giriş sırasına göre. */
    List<GunlukFiyat> hepsi();
}
