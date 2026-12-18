package siirtfistik.api.ortak;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Uygulama açıkken yapılan işlemlerin listesi (bellekte; K33). Kalıcı denetim
 * izi değildir — GİO-08 ve S20'deki "düzeltmenin izi" sorusu AÇIK.
 */
@Component
public class IslemGunlugu {

    private final List<IslemOzeti> islemler = new ArrayList<>();

    public synchronized void ekle(IslemOzeti ozet) {
        islemler.add(ozet);
    }

    /** En yeni işlem başta. */
    public synchronized List<IslemOzeti> hepsi() {
        return islemler.reversed();
    }
}
