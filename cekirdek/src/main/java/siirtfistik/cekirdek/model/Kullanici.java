package siirtfistik.cekirdek.model;

import java.util.Objects;
import siirtfistik.cekirdek.degerler.ParolaOzeti;

/**
 * Sisteme giriş yapan kişi (GİO-09, S22). İngilizce: User.
 *
 * <p>Parolanın kendisi saklanmaz; yalnızca tuzlu özeti ({@link ParolaOzeti}).
 * Kullanıcı adı benzersizdir ve küçük harfle saklanır.
 *
 * <p>Kullanıcı silinmez, <b>pasifleştirilir</b> ({@code aktif = false}): işlem
 * günlüğündeki "yapan" adı her zaman bir kişiye karşılık gelsin (K55).
 * Pasif kullanıcı giriş yapamaz.
 *
 * <p>Bilerek eksik — AÇIK (S22): birden çok rol, kişiye özel yetki.
 */
public record Kullanici(String kullaniciAdi, String adSoyad, Rol rol, ParolaOzeti parola, boolean aktif) {

    public Kullanici {
        Objects.requireNonNull(kullaniciAdi, "kullaniciAdi");
        Objects.requireNonNull(adSoyad, "adSoyad");
        Objects.requireNonNull(rol, "rol");
        Objects.requireNonNull(parola, "parola");
    }

    /** Aktif kullanıcı. */
    public Kullanici(String kullaniciAdi, String adSoyad, Rol rol, ParolaOzeti parola) {
        this(kullaniciAdi, adSoyad, rol, parola, true);
    }

    public Kullanici parolaIle(ParolaOzeti yeni) {
        return new Kullanici(kullaniciAdi, adSoyad, rol, yeni, aktif);
    }
}
