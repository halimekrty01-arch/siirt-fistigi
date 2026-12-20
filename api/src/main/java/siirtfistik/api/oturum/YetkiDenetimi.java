package siirtfistik.api.oturum;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import siirtfistik.api.ortak.OturumBaglami;
import siirtfistik.cekirdek.kayitlar.IKullaniciKayitlari;
import siirtfistik.cekirdek.kurallar.YetkiKurali;
import siirtfistik.cekirdek.model.Kullanici;
import siirtfistik.cekirdek.model.Rol;

/**
 * Her {@code /api} isteğinden önce çalışır (K54):
 * <ol>
 *   <li>Çerezdeki oturumu çözer, kullanıcıyı isteğe yazar (işlem özetindeki "yapan").</li>
 *   <li>Yetki denetimi açıksa ({@code siirtfistik.yetki-denetimi=true}):
 *     <ul>
 *       <li>oturum yoksa 401 {@code OTURUM_GEREKLI} ({@code /api/durum} ve
 *           {@code /api/oturum...} hariç);</li>
 *       <li>okuma (GET) giriş yapmış herkese açık;</li>
 *       <li>kayıt yapan uç noktanın {@link Yetki} işlemini rol yapamıyorsa
 *           403 {@code YETKI_YOK}. İşaretsiz yazma uç noktası da reddedilir
 *           (unutulan işaret yetkisiz yazmaya dönüşmesin).</li>
 *     </ul>
 *   </li>
 * </ol>
 * Kimin neyi yapabileceği burada değil, {@link YetkiKurali}'ndadır.
 *
 * <p>VARSAYIM (DOĞRULANMALI) — S35: denetim varsayılan olarak <b>kapalı</b>;
 * paketlenmiş uygulamada açık (K53). Gizli kabul testlerinin oturum açıp
 * açmayacağı bilinmiyor (S2); kapalıyken API eskisi gibi oturumsuz çağrılır.
 */
@Component
public class YetkiDenetimi implements HandlerInterceptor {

    public static final String CEREZ = "SIIRTFISTIK_OTURUM";

    private final Oturumlar oturumlar;
    private final IKullaniciKayitlari kullanicilar;
    private final boolean acik;

    YetkiDenetimi(Oturumlar oturumlar, IKullaniciKayitlari kullanicilar,
            @Value("${siirtfistik.yetki-denetimi:false}") boolean acik) {
        this.oturumlar = oturumlar;
        this.kullanicilar = kullanicilar;
        this.acik = acik;
    }

    public boolean acikMi() {
        return acik;
    }

    /** İstekteki oturumun kullanıcısı; yoksa null. */
    public Kullanici kullanici(HttpServletRequest istek) {
        return oturumlar.kim(anahtar(istek)).flatMap(kullanicilar::bul).orElse(null);
    }

    public static String anahtar(HttpServletRequest istek) {
        Cookie[] cerezler = istek.getCookies();
        if (cerezler == null) {
            return null;
        }
        for (Cookie c : cerezler) {
            if (CEREZ.equals(c.getName())) {
                return c.getValue();
            }
        }
        return null;
    }

    @Override
    public boolean preHandle(HttpServletRequest istek, HttpServletResponse yanit, Object isleyici) {
        Kullanici kullanici = kullanici(istek);
        OturumBaglami.yaz(kullanici);
        if (!acik || serbest(istek.getRequestURI())) {
            return true;
        }
        if (kullanici == null) {
            throw OturumHatasi.oturumGerekli();
        }
        if ("GET".equals(istek.getMethod()) || !(isleyici instanceof HandlerMethod yontem)) {
            return true;
        }
        Yetki yetki = yontem.getMethodAnnotation(Yetki.class);
        if (yetki == null) {
            throw OturumHatasi.yetkiYok("Bu işlem için tanımlı bir yetki yok.");
        }
        if (!YetkiKurali.izinliMi(kullanici.rol(), yetki.value())) {
            throw OturumHatasi.yetkiYok("Rolünüz (" + kullanici.rol().ad() + ") bu işlemi yapamaz: "
                    + yetki.value().ad() + ". Yapabilenler: "
                    + String.join(", ", YetkiKurali.yapabilenRoller(yetki.value()).stream().map(Rol::ad).toList()) + ".");
        }
        return true;
    }

    private static boolean serbest(String adres) {
        return adres.equals("/api/durum") || adres.equals("/api/oturum") || adres.startsWith("/api/oturum/");
    }
}
