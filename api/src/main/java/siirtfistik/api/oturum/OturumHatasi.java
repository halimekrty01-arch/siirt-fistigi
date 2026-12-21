package siirtfistik.api.oturum;

import org.springframework.http.HttpStatus;

/**
 * Oturum ve yetki hataları (K54). İş kuralı değildir (422 değil):
 * <ul>
 *   <li>{@code GIRIS_BASARISIZ} 401 — kullanıcı adı ya da parola yanlış</li>
 *   <li>{@code OTURUM_GEREKLI} 401 — yetki denetimi açık ve oturum yok/süresi dolmuş</li>
 *   <li>{@code COK_FAZLA_DENEME} 429 — aynı kullanıcı adına üst üste yanlış parola (K55)</li>
 *   <li>{@code YETKI_YOK} 403 — rol bu işlemi yapamaz (YetkiKurali, S22)</li>
 * </ul>
 */
public final class OturumHatasi extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String kod;
    private final transient HttpStatus durum;
    private final String alan;

    private OturumHatasi(String kod, HttpStatus durum, String mesaj, String alan) {
        super(mesaj);
        this.kod = kod;
        this.durum = durum;
        this.alan = alan;
    }

    public static OturumHatasi girisBasarisiz() {
        return new OturumHatasi("GIRIS_BASARISIZ", HttpStatus.UNAUTHORIZED, "Kullanıcı adı ya da parola yanlış.", "parola");
    }

    public static OturumHatasi oturumGerekli() {
        return new OturumHatasi("OTURUM_GEREKLI", HttpStatus.UNAUTHORIZED,
                "Bu işlem için giriş yapmalısınız (oturum yok ya da süresi doldu).", null);
    }

    public static OturumHatasi cokFazlaDeneme(long saniye) {
        return new OturumHatasi("COK_FAZLA_DENEME", HttpStatus.TOO_MANY_REQUESTS,
                "Çok fazla yanlış giriş denemesi. " + Math.max(1, (saniye + 59) / 60) + " dakika sonra yeniden deneyin.", "kullaniciAdi");
    }

    public static OturumHatasi yetkiYok(String mesaj) {
        return new OturumHatasi("YETKI_YOK", HttpStatus.FORBIDDEN, mesaj, null);
    }

    public String kod() {
        return kod;
    }

    public HttpStatus durum() {
        return durum;
    }

    public String alan() {
        return alan;
    }
}
