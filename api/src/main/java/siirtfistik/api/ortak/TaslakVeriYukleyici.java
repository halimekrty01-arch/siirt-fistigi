package siirtfistik.api.ortak;

import java.util.List;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.stereotype.Component;

/**
 * TASLAK VERİ'yi web sunucusu istek kabul etmeden ÖNCE yükler (K50).
 *
 * <p>Önceden yükleyiciler {@code ApplicationReadyEvent} ile çalışıyordu; bu
 * olay web sunucusu açıldıktan sonra gelir. Sunucu "çalışıyor" dedikten hemen
 * sonra gelen bir istek örnek veri yazımıyla çakışıyor, SQLite
 * {@code SQLITE_BUSY} veriyor ve uygulama açılamadan kapanıyordu
 * (doğrulama paketi canlı sunucuda buldu). {@link SmartInitializingSingleton}
 * bütün nesneler kurulunca, web sunucusu başlamadan önce çağrılır: ilk istek
 * geldiğinde örnekler hazırdır.
 *
 * <p>Liste Spring'den sınıflardaki {@code @Order} sırasıyla gelir.
 */
@Component
class TaslakVeriYukleyici implements SmartInitializingSingleton {

    private final List<ITaslakVeri> yukleyiciler;

    TaslakVeriYukleyici(List<ITaslakVeri> yukleyiciler) {
        this.yukleyiciler = yukleyiciler;
    }

    @Override
    public void afterSingletonsInstantiated() {
        yukleyiciler.forEach(ITaslakVeri::yukle);
    }
}
