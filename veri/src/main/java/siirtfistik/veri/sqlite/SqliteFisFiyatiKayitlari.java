package siirtfistik.veri.sqlite;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.degerler.BirimFiyat;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.kayitlar.IFisFiyatiKayitlari;
import siirtfistik.cekirdek.model.FisFiyati;

/**
 * {@link IFisFiyatiKayitlari}'nın SQLite uygulaması (K43); giriş sırası rowid.
 * Tutar bir kez hesaplanmış hâliyle saklanır, yeniden hesaplanmaz (K37).
 */
public final class SqliteFisFiyatiKayitlari implements IFisFiyatiKayitlari {

    private static final String SEC = """
            SELECT fis_id, zaman, fiyat_tarihi, kalite_sinifi_kodu, net_gram, birim_fiyat_kurus_kg, tutar_kurus
            FROM fis_fiyati""";

    private final JdbcClient jdbc;

    public SqliteFisFiyatiKayitlari(DataSource ds) {
        this.jdbc = SqliteVeritabani.jdbc(ds);
    }

    @Override
    public void ekle(FisFiyati f) {
        jdbc.sql("""
                INSERT INTO fis_fiyati (fis_id, zaman, fiyat_tarihi, kalite_sinifi_kodu, net_gram, birim_fiyat_kurus_kg,
                tutar_kurus) VALUES (?, ?, ?, ?, ?, ?, ?)""")
                .params(f.fisId(), SqliteZaman.metin(f.zaman()), SqliteZaman.metin(f.fiyatTarihi()), f.kaliteSinifiKodu(),
                        f.net().gram(), f.birimFiyat().kurusKg(), f.tutar().kurus())
                .update();
    }

    @Override
    public Optional<FisFiyati> fisinFiyati(long fisId) {
        return jdbc.sql(SEC + " WHERE fis_id = ?").param(fisId).query(SqliteFisFiyatiKayitlari::satir).optional();
    }

    @Override
    public List<FisFiyati> hepsi() {
        return jdbc.sql(SEC + " ORDER BY rowid").query(SqliteFisFiyatiKayitlari::satir).list();
    }

    private static FisFiyati satir(ResultSet rs, int no) throws SQLException {
        return new FisFiyati(rs.getLong("fis_id"), SqliteZaman.zaman(rs.getString("zaman")),
                SqliteZaman.tarih(rs.getString("fiyat_tarihi")), rs.getString("kalite_sinifi_kodu"),
                Agirlik.gramdan(rs.getLong("net_gram")), BirimFiyat.kurusKgdan(rs.getLong("birim_fiyat_kurus_kg")),
                Para.kurustan(rs.getLong("tutar_kurus")));
    }
}
