package siirtfistik.veri.sqlite;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.AbstractFallbackSQLExceptionTranslator;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.sqlite.SQLiteConfig;
import org.sqlite.SQLiteDataSource;

/**
 * SQLite bağlantısının tek kurulduğu yer (K43). Her bağlantıda yabancı anahtar
 * denetimi açıktır (SQLite'ta varsayılan kapalıdır).
 */
public final class SqliteVeritabani {

    private static final String SEMA = "siirtfistik/veri/sema.sql";

    private SqliteVeritabani() {
    }

    /**
     * Dosyadaki veritabanı; dosya yoksa oluşturulur.
     *
     * <p>İşlemler {@code BEGIN IMMEDIATE} ile başlar (K50): yazma kilidi işlemin
     * başında alınır. Varsayılan (DEFERRED) kipte iki işlem aynı anda okuyup
     * sonra yazmaya geçince ikincisi beklemeden {@code SQLITE_BUSY} alıyordu;
     * şimdi birincinin bitmesini en çok 5 saniye bekler ve onun yazdığını
     * görür. Böylece "oku → kontrol et → yaz" (§9) araya kimse girmeden çalışır.
     * İşlem dışındaki tek komutlar ve okumalar etkilenmez (WAL: okuyan yazanı
     * beklemez).
     */
    public static DataSource dosya(Path dosya) {
        SQLiteConfig ayar = ayar();
        ayar.setJournalMode(SQLiteConfig.JournalMode.WAL);
        ayar.setBusyTimeout(5_000);
        ayar.setTransactionMode(SQLiteConfig.TransactionMode.IMMEDIATE);
        SQLiteDataSource ds = new SQLiteDataSource(ayar);
        ds.setUrl("jdbc:sqlite:" + dosya.toAbsolutePath());
        return ds;
    }

    /**
     * Bellek içi veritabanı (K6, testler). Bellek içi SQLite bağlantıya
     * aittir; bu yüzden tek bağlantı paylaşılır ve kapatılmaz.
     */
    public static DataSource bellek() {
        SQLiteDataSource ds = new SQLiteDataSource(ayar());
        ds.setUrl("jdbc:sqlite::memory:");
        try {
            Connection baglanti = ds.getConnection();
            return new SingleConnectionDataSource(baglanti, true);
        } catch (SQLException e) {
            throw new IllegalStateException("Bellek içi SQLite açılamadı.", e);
        }
    }

    /**
     * Kayıt sınıflarının kullandığı JdbcClient. Spring SQLite'ın hata
     * kodlarını tanımaz; kısıt ihlali (UNIQUE, FOREIGN KEY, CHECK, NOT NULL:
     * SQLite kodu 19) burada {@link DataIntegrityViolationException}'a çevrilir.
     */
    public static JdbcClient jdbc(DataSource ds) {
        JdbcTemplate sablon = new JdbcTemplate(ds);
        sablon.setExceptionTranslator(new HataCevirici());
        return JdbcClient.create(sablon);
    }

    private static final class HataCevirici extends AbstractFallbackSQLExceptionTranslator {
        private static final int SQLITE_CONSTRAINT = 19;

        @Override
        protected DataAccessException doTranslate(String islem, String sql, SQLException hata) {
            if (hata.getErrorCode() == SQLITE_CONSTRAINT) {
                return new DataIntegrityViolationException(buildMessage(islem, sql, hata), hata);
            }
            return null;
        }
    }

    /** Şemayı kurar; var olan tablolara ve veriye dokunmaz. */
    public static void semayiKur(DataSource ds) {
        ResourceDatabasePopulator betik = new ResourceDatabasePopulator(new ClassPathResource(SEMA));
        betik.setSqlScriptEncoding("UTF-8");
        betik.execute(ds);
        eksikSutunlariEkle(ds);
    }

    /**
     * Önceki sürümün veritabanında olmayan sütunları ekler (K55). SQLite'ta
     * "ADD COLUMN IF NOT EXISTS" yok; sütun listesine bakılır. Yalnızca
     * varsayılan değeri olan sütunlar eklenir: eski satırlar bozulmaz.
     */
    private static void eksikSutunlariEkle(DataSource ds) {
        JdbcClient jdbc = JdbcClient.create(ds);
        boolean aktifVar = jdbc.sql("SELECT COUNT(*) FROM pragma_table_info('kullanici') WHERE name = 'aktif'")
                .query(Integer.class).single() > 0;
        if (!aktifVar) {
            jdbc.sql("ALTER TABLE kullanici ADD COLUMN aktif INTEGER NOT NULL DEFAULT 1").update();
        }
    }

    private static SQLiteConfig ayar() {
        SQLiteConfig ayar = new SQLiteConfig();
        ayar.enforceForeignKeys(true);
        return ayar;
    }
}
