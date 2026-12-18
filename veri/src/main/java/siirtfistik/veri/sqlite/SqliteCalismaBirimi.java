package siirtfistik.veri.sqlite;

import java.util.function.Supplier;
import javax.sql.DataSource;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import siirtfistik.cekirdek.kayitlar.ICalismaBirimi;

/**
 * {@link ICalismaBirimi}'nin SQLite uygulaması (K43): Spring'in işlem
 * yöneticisi. İşlem içindeki bütün {@code Sqlite...Kayitlari} çağrıları aynı
 * bağlantıyı kullanır; istisnada hepsi geri alınır. İç içe çağrı dıştaki
 * işleme katılır (varsayılan yayılım: REQUIRED).
 */
public final class SqliteCalismaBirimi implements ICalismaBirimi {

    private final TransactionTemplate islem;

    public SqliteCalismaBirimi(DataSource ds) {
        this.islem = new TransactionTemplate(new DataSourceTransactionManager(ds));
    }

    @Override
    public <T> T tekIslemde(Supplier<T> is) {
        return islem.execute(durum -> is.get());
    }
}
