package siirtfistik.veri.sqlite;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.sql.DataSource;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Veritabanının tutarlı kopyası (K56, GİO-05). SQLite'ın {@code VACUUM INTO}
 * komutu, uygulama çalışırken bile o anki işlenmiş (commit edilmiş) veriyi
 * yeni bir dosyaya yazar: yarım kalmış işlem kopyaya girmez, dosyayı elle
 * kopyalamaktan (WAL dosyası unutulabilir) güvenlidir. Kopya, ayrı bir
 * SQLite dosyasıdır; geri yüklemek için asıl dosyanın yerine konur.
 */
public final class SqliteYedekleme {

    private SqliteYedekleme() {
    }

    /**
     * {@code hedef} dosyasına anlık kopya yazar. Klasör yoksa oluşturulur;
     * dosya zaten varsa hata (SQLite üzerine yazmaz), çağıran önce siler.
     */
    public static void yedekAl(DataSource ds, Path hedef) {
        try {
            Path klasor = hedef.toAbsolutePath().getParent();
            if (klasor != null) {
                Files.createDirectories(klasor);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Yedek klasörü oluşturulamadı: " + hedef, e);
        }
        JdbcClient.create(ds).sql("VACUUM INTO ?").param(hedef.toAbsolutePath().toString()).update();
    }
}
