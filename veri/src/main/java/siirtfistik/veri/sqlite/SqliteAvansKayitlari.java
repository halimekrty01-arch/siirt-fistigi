package siirtfistik.veri.sqlite;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import javax.sql.DataSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.kayitlar.IAvansKayitlari;
import siirtfistik.cekirdek.model.Avans;

/** {@link IAvansKayitlari}'nın SQLite uygulaması (K43); tablo {@code avans}. */
public final class SqliteAvansKayitlari implements IAvansKayitlari {

    private static final String SEC = "SELECT id, uretici_id, verilis_tarihi, tutar_kurus FROM avans";

    private final JdbcClient jdbc;

    public SqliteAvansKayitlari(DataSource ds) {
        this.jdbc = SqliteVeritabani.jdbc(ds);
    }

    @Override
    public long yeniId() {
        return KimlikSayaci.sonraki(jdbc, "avans");
    }

    @Override
    public void ekle(Avans a) {
        jdbc.sql("INSERT INTO avans (id, uretici_id, verilis_tarihi, tutar_kurus) VALUES (?, ?, ?, ?)")
                .params(a.id(), a.ureticiId(), SqliteZaman.metin(a.verilisTarihi()), a.tutar().kurus())
                .update();
    }

    @Override
    public List<Avans> ureticininAvanslari(long ureticiId) {
        return jdbc.sql(SEC + " WHERE uretici_id = ? ORDER BY verilis_tarihi, id").param(ureticiId)
                .query(SqliteAvansKayitlari::satir).list();
    }

    @Override
    public List<Avans> hepsi() {
        return jdbc.sql(SEC + " ORDER BY id").query(SqliteAvansKayitlari::satir).list();
    }

    private static Avans satir(ResultSet rs, int no) throws SQLException {
        return new Avans(rs.getLong("id"), rs.getLong("uretici_id"), SqliteZaman.tarih(rs.getString("verilis_tarihi")),
                Para.kurustan(rs.getLong("tutar_kurus")));
    }
}
