package siirtfistik.cekirdek.hesaplayicilar;

import java.util.Objects;
import siirtfistik.cekirdek.degerler.Agirlik;

/** Bir kalite sınıfının depodaki miktarı ve kaç girişten oluştuğu. */
public record SinifStoku(String kaliteSinifiKodu, Agirlik miktar, int girisSayisi) {

    public SinifStoku {
        Objects.requireNonNull(kaliteSinifiKodu, "kaliteSinifiKodu");
        Objects.requireNonNull(miktar, "miktar");
    }
}
