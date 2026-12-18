package siirtfistik.veri.sqlite;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.kayitlar.IKantarFisiKayitlari;
import siirtfistik.cekirdek.model.DurumKaydi;
import siirtfistik.cekirdek.model.FisDurumu;
import siirtfistik.cekirdek.model.KantarFisi;

/**
 * {@link IKantarFisiKayitlari}'nın SQLite
 * uygulaması (K43). Fiş {@code kantar_fisi}'de, durum geçmişi
 * {@code fis_durum_kaydi}'nde (sira 0 en eski). Ekleme ve güncelleme birden çok
 * komuttur; kendi içinde tek işlemdir (dışarıda işlem varsa ona katılır).
 */
public final class SqliteKantarFisiKayitlari implements IKantarFisiKayitlari {

    private static final String SEC = """
            SELECT id, uretici_id, tartim_zamani, plaka_veya_parti_no, brut_gram, dara_gram, tartim_neti_gram
            FROM kantar_fisi""";

    private final JdbcClient jdbc;
    private final SqliteCalismaBirimi birim;

    public SqliteKantarFisiKayitlari(DataSource ds) {
        this.jdbc = SqliteVeritabani.jdbc(ds);
        this.birim = new SqliteCalismaBirimi(ds);
    }

    @Override
    public long yeniId() {
        return KimlikSayaci.sonraki(jdbc, "kantar_fisi");
    }

    @Override
    public void ekle(KantarFisi f) {
        birim.tekIslemde(() -> {
            jdbc.sql("""
                    INSERT INTO kantar_fisi (id, uretici_id, tartim_zamani, plaka_veya_parti_no, brut_gram, dara_gram,
                    tartim_neti_gram) VALUES (?, ?, ?, ?, ?, ?, ?)""")
                    .params(f.id(), f.ureticiId(), SqliteZaman.metin(f.tartimZamani()), f.plakaVeyaPartiNo().orElse(null),
                            f.brut().gram(), f.dara().gram(), f.tartimNeti().gram())
                    .update();
            durumlariYaz(f);
            return null;
        });
    }

    @Override
    public void guncelle(KantarFisi f) {
        birim.tekIslemde(() -> {
            int sayi = jdbc.sql("""
                    UPDATE kantar_fisi SET uretici_id = ?, tartim_zamani = ?, plaka_veya_parti_no = ?, brut_gram = ?,
                    dara_gram = ?, tartim_neti_gram = ? WHERE id = ?""")
                    .params(f.ureticiId(), SqliteZaman.metin(f.tartimZamani()), f.plakaVeyaPartiNo().orElse(null),
                            f.brut().gram(), f.dara().gram(), f.tartimNeti().gram(), f.id())
                    .update();
            if (sayi == 0) {
                throw new IllegalArgumentException("Güncellenecek fiş yok: #" + f.id());
            }
            jdbc.sql("DELETE FROM fis_durum_kaydi WHERE fis_id = ?").param(f.id()).update();
            durumlariYaz(f);
            return null;
        });
    }

    private void durumlariYaz(KantarFisi f) {
        for (int i = 0; i < f.durumGecmisi().size(); i++) {
            DurumKaydi d = f.durumGecmisi().get(i);
            jdbc.sql("INSERT INTO fis_durum_kaydi (fis_id, sira, durum, zaman) VALUES (?, ?, ?, ?)")
                    .params(f.id(), i, d.durum().name(), SqliteZaman.metin(d.zaman()))
                    .update();
        }
    }

    @Override
    public Optional<KantarFisi> bul(long id) {
        return oku(" WHERE id = ?", id).stream().findFirst();
    }

    @Override
    public List<KantarFisi> ureticininFisleri(long ureticiId) {
        return oku(" WHERE uretici_id = ? ORDER BY id", ureticiId);
    }

    @Override
    public List<KantarFisi> hepsi() {
        return oku(" ORDER BY id");
    }

    /** Fişleri ve hepsinin durumlarını iki sorguda okur. */
    private List<KantarFisi> oku(String kosul, Object... degerler) {
        return birim.tekIslemde(() -> {
            List<Satir> satirlar = jdbc.sql(SEC + kosul).params(degerler).query(SqliteKantarFisiKayitlari::satir).list();
            Map<Long, List<DurumKaydi>> durumlar = new HashMap<>();
            jdbc.sql("SELECT fis_id, durum, zaman FROM fis_durum_kaydi ORDER BY fis_id, sira").query(rs -> {
                durumlar.computeIfAbsent(rs.getLong("fis_id"), k -> new ArrayList<>())
                        .add(new DurumKaydi(FisDurumu.valueOf(rs.getString("durum")), SqliteZaman.zaman(rs.getString("zaman"))));
            });
            return satirlar.stream().map(s -> s.fis(durumlar.getOrDefault(s.id, List.of()))).toList();
        });
    }

    private record Satir(long id, long ureticiId, String zaman, String plaka, long brut, long dara, long net) {
        KantarFisi fis(List<DurumKaydi> durumGecmisi) {
            return new KantarFisi(id, ureticiId, SqliteZaman.zaman(zaman), Optional.ofNullable(plaka),
                    Agirlik.gramdan(brut), Agirlik.gramdan(dara), Agirlik.gramdan(net), durumGecmisi);
        }
    }

    private static Satir satir(ResultSet rs, int no) throws SQLException {
        return new Satir(rs.getLong("id"), rs.getLong("uretici_id"), rs.getString("tartim_zamani"),
                rs.getString("plaka_veya_parti_no"), rs.getLong("brut_gram"), rs.getLong("dara_gram"),
                rs.getLong("tartim_neti_gram"));
    }
}
