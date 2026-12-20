package siirtfistik.api.ortak;

import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import siirtfistik.cekirdek.model.Kullanici;

/**
 * Bu isteği yapan kullanıcı (K54). Yetki denetimi ({@code YetkiDenetimi})
 * oturumu çözünce isteğe yazar; işlem özeti "kim yaptı?" sorusunu buradan
 * cevaplar. İstek dışında (açılışta TASLAK VERİ yüklenirken) boştur.
 */
public final class OturumBaglami {

    private static final String ANAHTAR = "siirtfistik.kullanici";

    private OturumBaglami() {
    }

    public static void yaz(Kullanici kullanici) {
        RequestAttributes istek = RequestContextHolder.getRequestAttributes();
        if (istek != null) {
            istek.setAttribute(ANAHTAR, kullanici, RequestAttributes.SCOPE_REQUEST);
        }
    }

    public static Kullanici kullanici() {
        RequestAttributes istek = RequestContextHolder.getRequestAttributes();
        return istek == null ? null : (Kullanici) istek.getAttribute(ANAHTAR, RequestAttributes.SCOPE_REQUEST);
    }

    /** Kullanıcı adı ya da oturum yoksa null. */
    public static String kullaniciAdi() {
        Kullanici k = kullanici();
        return k == null ? null : k.kullaniciAdi();
    }
}
