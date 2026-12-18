package siirtfistik.veri.sqlite;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Tarih ve zamanın SQLite'taki metin biçimi (K43). SQLite'ın tarih tipi yok;
 * metin seçildi çünkü dosyayı açan biri de okuyabilir. Zaman her zaman 9
 * kesirli haneyle yazılır: böylece hiçbir hassasiyet kaybolmaz ve metin
 * sıralaması zaman sıralamasıyla aynı olur ("10:15" ile "10:15:30" karışmaz).
 *
 * <p>Sayılar (Para, Agirlik, Oran, BirimFiyat) için dönüşüm değer tiplerinin
 * kendisinde: {@code kurus()}/{@code kurustan} vb. (K5, K13, K15).
 */
public final class SqliteZaman {

    private static final DateTimeFormatter ZAMAN = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSSSSSSSS");

    private SqliteZaman() {
    }

    public static String metin(LocalDate tarih) {
        return tarih.toString();
    }

    public static String metin(LocalDateTime zaman) {
        return ZAMAN.format(zaman);
    }

    public static LocalDate tarih(String metin) {
        return LocalDate.parse(metin);
    }

    public static LocalDateTime zaman(String metin) {
        return LocalDateTime.parse(metin, ZAMAN);
    }
}
