package siirtfistik.cekirdek.model;

import java.util.Objects;
import siirtfistik.cekirdek.degerler.ParolaOzeti;

/**
 * Sisteme giriş yapan kişi (GİO-09, S22). İngilizce: User.
 *
 * <p>Parolanın kendisi saklanmaz; yalnızca tuzlu özeti ({@link ParolaOzeti}).
 * Kullanıcı adı benzersizdir ve küçük harfle saklanır.
 *
 * <p>Bilerek eksik — AÇIK (S22): kullanıcı ekleme/silme ekranı, parola
 * değiştirme, birden çok rol, hesabın kilitlenmesi.
 */
public record Kullanici(String kullaniciAdi, String adSoyad, Rol rol, ParolaOzeti parola) {

    public Kullanici {
        Objects.requireNonNull(kullaniciAdi, "kullaniciAdi");
        Objects.requireNonNull(adSoyad, "adSoyad");
        Objects.requireNonNull(rol, "rol");
        Objects.requireNonNull(parola, "parola");
    }
}
