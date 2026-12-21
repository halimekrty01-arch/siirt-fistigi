package siirtfistik.api.oturum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import siirtfistik.cekirdek.kurallar.YetkiliIslem;

/**
 * Kayıt yapan uç noktanın hangi işlem olduğu (K54). Kimin yapabileceği burada
 * değil, cekirdek'teki {@code YetkiKurali} tablosundadır (K9, K12).
 * GET dışındaki her {@code /api} uç noktasında bulunmalıdır (GET'te
 * bulunursa okuma da yetki ister);
 * {@code YetkiDenetimiTest} eksik olanı yakalar.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Yetki {

    YetkiliIslem value();

    /**
     * true: {@code siirtfistik.yetki-denetimi} kapalıyken de denetlenir (K55).
     * Yalnızca gizli testlerin bilemeyeceği yeni uç noktalarda kullanılır.
     */
    boolean herZaman() default false;
}
