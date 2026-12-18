package siirtfistik.veri.sqlite;

import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Yeni kayıt numarası (K43): {@code kimlik_sayaci} tablosunda tablo başına son
 * numara. Artırma ve okuma tek SQL komutudur; iki istek aynı numarayı alamaz.
 * Silinen ya da geri alınan kaydın numarası yeniden kullanılmaz.
 */
final class KimlikSayaci {

    private KimlikSayaci() {
    }

    static long sonraki(JdbcClient jdbc, String tablo) {
        return jdbc.sql("UPDATE kimlik_sayaci SET son = son + 1 WHERE tablo = ? RETURNING son")
                .param(tablo)
                .query(Long.class)
                .optional()
                .orElseThrow(() -> new IllegalStateException("Sayaç tanımlı değil: " + tablo));
    }
}
