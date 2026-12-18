package siirtfistik.veri.sqlite;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.kayitlar.IDepoGirisiKayitlari;
import siirtfistik.cekirdek.model.DepoGirisi;

/** {@link IDepoGirisiKayitlari}'nın SQLite uygulaması (K43); fiş başına bir giriş (UNIQUE). */
public final class SqliteDepoGirisiKayitlari implements IDepoGirisiKayitlari {

    private static final String SEC = "SELECT id, tarih, fis_id, kalite_sinifi_kodu, miktar_gram FROM depo_girisi";

    private final JdbcClient jdbc;

    public SqliteDepoGirisiKayitlari(DataSource ds) {
        this.jdbc = SqliteVeritabani.jdbc(ds);
    }

    @Override
    public long yeniId() {
        return KimlikSayaci.sonraki(jdbc, "depo_girisi");
    }

    @Override
    public void ekle(DepoGirisi g) {
        jdbc.sql("INSERT INTO depo_girisi (id, tarih, fis_id, kalite_sinifi_kodu, miktar_gram) VALUES (?, ?, ?, ?, ?)")
                .params(g.id(), SqliteZaman.metin(g.tarih()), g.fisId(), g.kaliteSinifiKodu(), g.miktar().gram())
                .update();
    }

    @Override
    public Optional<DepoGirisi> fisinGirisi(long fisId) {
        return jdbc.sql(SEC + " WHERE fis_id = ?").param(fisId).query(SqliteDepoGirisiKayitlari::satir).optional();
    }

    @Override
    public List<DepoGirisi> hepsi() {
        return jdbc.sql(SEC + " ORDER BY id").query(SqliteDepoGirisiKayitlari::satir).list();
    }

    private static DepoGirisi satir(ResultSet rs, int no) throws SQLException {
        return new DepoGirisi(rs.getLong("id"), SqliteZaman.tarih(rs.getString("tarih")), rs.getLong("fis_id"),
                rs.getString("kalite_sinifi_kodu"), Agirlik.gramdan(rs.getLong("miktar_gram")));
    }
}
