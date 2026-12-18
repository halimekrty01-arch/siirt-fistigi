package siirtfistik.cekirdek.hesaplayicilar;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.model.DepoGirisi;
import siirtfistik.cekirdek.model.FisDurumu;
import siirtfistik.cekirdek.model.KantarFisi;

/**
 * Depo stoku = girişlerin toplamı (Gİ-19; K23, K40). Saf hesap: G/Ç yok.
 *
 * <p>Çıkışlar (satış) ve depo firesi bu sistemde YOK — AÇIK (S12, S17,
 * kullanıcı kararı 2026-12-18); bu yüzden stok yalnızca artar.
 *
 * <p>Bir gün sonundaki stok: tarihi o güne kadar (dahil) olan girişler. Giriş
 * tarihi fişin teslim günü olduğundan, o güne kadar tartılmış her fiş ya
 * stoktadır ya da "kantarda bekleyen" satırındadır (kalitesi henüz yok).
 * Toplama yuvarlama gerektirmez (gram hassasiyeti korunur).
 */
public final class StokHesaplayici {

    private StokHesaplayici() {
    }

    public static StokDurumu hesapla(List<DepoGirisi> girisler, List<KantarFisi> fisler, LocalDate tarih) {
        Objects.requireNonNull(girisler, "girisler");
        Objects.requireNonNull(fisler, "fisler");
        Objects.requireNonNull(tarih, "tarih");

        List<DepoGirisi> gecerli = girisler.stream().filter(g -> !g.tarih().isAfter(tarih)).toList();
        Map<String, List<DepoGirisi>> sinifaGore = gecerli.stream()
                .collect(Collectors.groupingBy(DepoGirisi::kaliteSinifiKodu, TreeMap::new, Collectors.toList()));
        List<SinifStoku> siniflar = sinifaGore.entrySet().stream()
                .map(e -> new SinifStoku(e.getKey(), Agirlik.hepsiniTopla(e.getValue().stream().map(DepoGirisi::miktar).toList()),
                        e.getValue().size()))
                .toList();
        Agirlik toplam = Agirlik.hepsiniTopla(siniflar.stream().map(SinifStoku::miktar).toList());

        List<KantarFisi> bekleyen = fisler.stream()
                .filter(f -> f.durum().compareTo(FisDurumu.KALITE_BELIRLENDI) < 0)
                .filter(f -> !f.tartimZamani().toLocalDate().isAfter(tarih))
                .toList();
        Agirlik bekleyenToplam = Agirlik.hepsiniTopla(bekleyen.stream().map(KantarFisi::tartimNeti).toList());

        return new StokDurumu(tarih, siniflar, toplam, gecerli.size(), bekleyenToplam, bekleyen.size());
    }
}
