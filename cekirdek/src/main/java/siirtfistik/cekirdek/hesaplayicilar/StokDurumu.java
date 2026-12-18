package siirtfistik.cekirdek.hesaplayicilar;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import siirtfistik.cekirdek.degerler.Agirlik;

/**
 * Bir gün sonundaki depo stoku (Gİ-19; K40).
 *
 * @param siniflar         sınıf koduna göre sıralı
 * @param toplam           sınıfların toplamı
 * @param kantardaBekleyen o güne kadar tartılmış ama kalitesi henüz belirlenmemiş
 *                         fişlerin <b>tartım neti</b> toplamı — depoya girmemiş
 * @param bekleyenFisSayisi bu fişlerin sayısı
 */
public record StokDurumu(LocalDate tarih, List<SinifStoku> siniflar, Agirlik toplam, int girisSayisi,
        Agirlik kantardaBekleyen, int bekleyenFisSayisi) {

    public StokDurumu {
        Objects.requireNonNull(tarih, "tarih");
        Objects.requireNonNull(toplam, "toplam");
        Objects.requireNonNull(kantardaBekleyen, "kantardaBekleyen");
        siniflar = List.copyOf(Objects.requireNonNull(siniflar, "siniflar"));
    }
}
