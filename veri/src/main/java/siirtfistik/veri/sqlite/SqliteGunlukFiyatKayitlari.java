package siirtfistik.veri.sqlite;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import siirtfistik.cekirdek.degerler.BirimFiyat;
import siirtfistik.cekirdek.kayitlar.IGunlukFiyatKayitlari;
import siirtfistik.cekirdek.model.GunlukFiyat;

/** {@link IGunlukFiyatKayitlari}'nın SQLite uygulaması (K43); giriş sırası rowid. */
public final class SqliteGunlukFiyatKayitlari implements IGunlukFiyatKayitlari {

    private static final String SEC = "SELECT tarih, kalite_sinifi_kodu, birim_fiyat_kurus_kg FROM gunluk_fiyat";

    private final JdbcClient jdbc;

    public SqliteGunlukFiyatKayitlari(DataSource ds) {
        this.jdbc = SqliteVeritabani.jdbc(ds);
    }

    @Override
    public void ekle(GunlukFiyat f) {
        jdbc.sql("INSERT INTO gunluk_fiyat (tarih, kalite_sinifi_kodu, birim_fiyat_kurus_kg) VALUES (?, ?, ?)")
                .params(SqliteZaman.metin(f.tarih()), f.kaliteSinifiKodu(), f.birimFiyat().kurusKg())
                .update();
    }

    @Override
    public Optional<GunlukFiyat> bul(LocalDate tarih, String kaliteSinifiKodu) {
        return jdbc.sql(SEC + " WHERE tarih = ? AND kalite_sinifi_kodu = ?")
                .params(SqliteZaman.metin(tarih), kaliteSinifiKodu)
                .query(SqliteGunlukFiyatKayitlari::satir).optional();
    }

    @Override
    public List<GunlukFiyat> gununFiyatlari(LocalDate tarih) {
        return jdbc.sql(SEC + " WHERE tarih = ? ORDER BY rowid").param(SqliteZaman.metin(tarih))
                .query(SqliteGunlukFiyatKayitlari::satir).list();
    }

    @Override
    public List<GunlukFiyat> hepsi() {
        return jdbc.sql(SEC + " ORDER BY tarih, rowid").query(SqliteGunlukFiyatKayitlari::satir).list();
    }

    private static GunlukFiyat satir(ResultSet rs, int no) throws SQLException {
        return new GunlukFiyat(SqliteZaman.tarih(rs.getString("tarih")), rs.getString("kalite_sinifi_kodu"),
                BirimFiyat.kurusKgdan(rs.getLong("birim_fiyat_kurus_kg")));
    }
}
