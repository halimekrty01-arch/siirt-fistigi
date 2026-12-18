package siirtfistik.veri.sqlite;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import siirtfistik.cekirdek.kayitlar.IKaliteSinifiKayitlari;
import siirtfistik.cekirdek.model.KaliteSinifi;

/** {@link IKaliteSinifiKayitlari}'nın SQLite uygulaması (K43); eklenme sırası rowid. */
public final class SqliteKaliteSinifiKayitlari implements IKaliteSinifiKayitlari {

    private static final String SEC = "SELECT kod, ad, aktif FROM kalite_sinifi";

    private final JdbcClient jdbc;

    public SqliteKaliteSinifiKayitlari(DataSource ds) {
        this.jdbc = SqliteVeritabani.jdbc(ds);
    }

    @Override
    public void ekle(KaliteSinifi s) {
        jdbc.sql("INSERT INTO kalite_sinifi (kod, ad, aktif) VALUES (?, ?, ?)").params(s.kod(), s.ad(), s.aktif() ? 1 : 0)
                .update();
    }

    @Override
    public Optional<KaliteSinifi> bul(String kod) {
        return jdbc.sql(SEC + " WHERE kod = ?").param(kod).query(SqliteKaliteSinifiKayitlari::satir).optional();
    }

    @Override
    public List<KaliteSinifi> hepsi() {
        return jdbc.sql(SEC + " ORDER BY rowid").query(SqliteKaliteSinifiKayitlari::satir).list();
    }

    private static KaliteSinifi satir(ResultSet rs, int no) throws SQLException {
        return new KaliteSinifi(rs.getString("kod"), rs.getString("ad"), rs.getInt("aktif") == 1);
    }
}
