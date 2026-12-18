package siirtfistik.veri.sqlite;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.kayitlar.IKaliteAnaliziKayitlari;
import siirtfistik.cekirdek.model.KaliteAnalizi;

/** {@link IKaliteAnaliziKayitlari}'nın SQLite uygulaması (K43); giriş sırası rowid. */
public final class SqliteKaliteAnaliziKayitlari implements IKaliteAnaliziKayitlari {

    private static final String SEC = """
            SELECT fis_id, zaman, kalite_sinifi_kodu, nem_orani_baz_puan, yabanci_madde_orani_baz_puan,
            nem_dusumu_gram, yabanci_madde_dusumu_gram, net_gram FROM kalite_analizi""";

    private final JdbcClient jdbc;

    public SqliteKaliteAnaliziKayitlari(DataSource ds) {
        this.jdbc = SqliteVeritabani.jdbc(ds);
    }

    @Override
    public void ekle(KaliteAnalizi a) {
        jdbc.sql("""
                INSERT INTO kalite_analizi (fis_id, zaman, kalite_sinifi_kodu, nem_orani_baz_puan,
                yabanci_madde_orani_baz_puan, nem_dusumu_gram, yabanci_madde_dusumu_gram, net_gram)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)""")
                .params(a.fisId(), SqliteZaman.metin(a.zaman()), a.kaliteSinifiKodu(), a.nemOrani().bazPuan(),
                        a.yabanciMaddeOrani().bazPuan(), a.nemDusumu().gram(), a.yabanciMaddeDusumu().gram(),
                        a.net().gram())
                .update();
    }

    @Override
    public Optional<KaliteAnalizi> fisinAnalizi(long fisId) {
        return jdbc.sql(SEC + " WHERE fis_id = ?").param(fisId).query(SqliteKaliteAnaliziKayitlari::satir).optional();
    }

    @Override
    public List<KaliteAnalizi> hepsi() {
        return jdbc.sql(SEC + " ORDER BY rowid").query(SqliteKaliteAnaliziKayitlari::satir).list();
    }

    private static KaliteAnalizi satir(ResultSet rs, int no) throws SQLException {
        return new KaliteAnalizi(rs.getLong("fis_id"), SqliteZaman.zaman(rs.getString("zaman")),
                rs.getString("kalite_sinifi_kodu"), Oran.bazPuandan(rs.getLong("nem_orani_baz_puan")),
                Oran.bazPuandan(rs.getLong("yabanci_madde_orani_baz_puan")), Agirlik.gramdan(rs.getLong("nem_dusumu_gram")),
                Agirlik.gramdan(rs.getLong("yabanci_madde_dusumu_gram")), Agirlik.gramdan(rs.getLong("net_gram")));
    }
}
