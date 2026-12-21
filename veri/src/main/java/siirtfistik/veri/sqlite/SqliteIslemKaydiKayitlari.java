package siirtfistik.veri.sqlite;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import siirtfistik.cekirdek.kayitlar.IIslemKaydiKayitlari;
import siirtfistik.cekirdek.model.IslemKaydi;

/**
 * {@link IIslemKaydiKayitlari}'nın SQLite uygulaması (K43, K55): ana satır
 * {@code islem_kaydi}, alanlar ve kurallar sıralı alt tablolarda; üçü tek
 * işlemde yazılır.
 */
public final class SqliteIslemKaydiKayitlari implements IIslemKaydiKayitlari {

    private final JdbcClient jdbc;
    private final SqliteCalismaBirimi birim;

    public SqliteIslemKaydiKayitlari(DataSource ds) {
        this.jdbc = SqliteVeritabani.jdbc(ds);
        this.birim = new SqliteCalismaBirimi(ds);
    }

    @Override
    public long ekle(IslemKaydi k) {
        return birim.tekIslemde(() -> {
            long id = KimlikSayaci.sonraki(jdbc, "islem_kaydi");
            jdbc.sql("INSERT INTO islem_kaydi (id, zaman, model, islem, kayit_id, yapan) VALUES (?, ?, ?, ?, ?, ?)")
                    .params(id, SqliteZaman.metin(k.zaman()), k.model(), k.islem(), k.kayitId(), k.yapan())
                    .update();
            for (int i = 0; i < k.alanlar().size(); i++) {
                IslemKaydi.Alan a = k.alanlar().get(i);
                jdbc.sql("INSERT INTO islem_kaydi_alani (islem_id, sira, alan, deger) VALUES (?, ?, ?, ?)")
                        .params(id, i, a.alan(), a.deger()).update();
            }
            for (int i = 0; i < k.kurallar().size(); i++) {
                jdbc.sql("INSERT INTO islem_kaydi_kurali (islem_id, sira, kural) VALUES (?, ?, ?)")
                        .params(id, i, k.kurallar().get(i)).update();
            }
            return id;
        });
    }

    private record Satir(long id, String zaman, String model, String islem, long kayitId, String yapan) {
    }

    @Override
    public List<IslemKaydi> enYeniler(String yapan, String model, int enFazla) {
        return birim.tekIslemde(() -> {
            StringBuilder sql = new StringBuilder("SELECT id, zaman, model, islem, kayit_id, yapan FROM islem_kaydi WHERE 1 = 1");
            List<Object> parametreler = new ArrayList<>();
            if (yapan != null && !yapan.isBlank()) {
                sql.append(" AND yapan = ?");
                parametreler.add(yapan.strip());
            }
            if (model != null && !model.isBlank()) {
                sql.append(" AND model = ?");
                parametreler.add(model.strip());
            }
            sql.append(" ORDER BY id DESC LIMIT ?");
            parametreler.add(Math.max(0, enFazla));
            List<Satir> satirlar = jdbc.sql(sql.toString()).params(parametreler)
                    .query((rs, n) -> new Satir(rs.getLong("id"), rs.getString("zaman"), rs.getString("model"),
                            rs.getString("islem"), rs.getLong("kayit_id"), rs.getString("yapan")))
                    .list();
            if (satirlar.isEmpty()) {
                return List.of();
            }
            long enKucuk = satirlar.getLast().id();
            Map<Long, List<IslemKaydi.Alan>> alanlar = new LinkedHashMap<>();
            jdbc.sql("SELECT islem_id, alan, deger FROM islem_kaydi_alani WHERE islem_id >= ? ORDER BY islem_id, sira")
                    .param(enKucuk)
                    .query(rs -> {
                        alanlar.computeIfAbsent(rs.getLong("islem_id"), x -> new ArrayList<>())
                                .add(new IslemKaydi.Alan(rs.getString("alan"), rs.getString("deger")));
                    });
            Map<Long, List<String>> kurallar = new LinkedHashMap<>();
            jdbc.sql("SELECT islem_id, kural FROM islem_kaydi_kurali WHERE islem_id >= ? ORDER BY islem_id, sira")
                    .param(enKucuk)
                    .query(rs -> {
                        kurallar.computeIfAbsent(rs.getLong("islem_id"), x -> new ArrayList<>()).add(rs.getString("kural"));
                    });
            return satirlar.stream().map(s -> new IslemKaydi(s.id(), SqliteZaman.zaman(s.zaman()), s.model(), s.islem(),
                    s.kayitId(), alanlar.getOrDefault(s.id(), List.of()), kurallar.getOrDefault(s.id(), List.of()),
                    s.yapan())).toList();
        });
    }
}
