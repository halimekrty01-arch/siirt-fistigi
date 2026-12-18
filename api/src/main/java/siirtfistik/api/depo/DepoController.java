package siirtfistik.api.depo;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import siirtfistik.api.ortak.MetinCevirici;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.hesaplayicilar.StokDurumu;
import siirtfistik.cekirdek.hesaplayicilar.StokHesaplayici;
import siirtfistik.cekirdek.kayitlar.IDepoGirisiKayitlari;
import siirtfistik.cekirdek.kayitlar.IKaliteSinifiKayitlari;
import siirtfistik.cekirdek.kayitlar.IKantarFisiKayitlari;
import siirtfistik.cekirdek.model.DepoGirisi;
import siirtfistik.cekirdek.model.KaliteSinifi;
import siirtfistik.cekirdek.model.KantarFisi;

/**
 * Depo stoku uç noktaları (Gİ-19; K40). İnce (K9, K29): toplamlar cekirdek'teki
 * StokHesaplayici'dan. Girişler kalite analiziyle oluşur; burada yazma yok.
 * Çıkışlar ve depo firesi AÇIK (S12, S17).
 */
@RestController
class DepoController {

    record SinifStokuYaniti(String kod, String ad, String miktar, int girisSayisi) {
    }

    record StokYaniti(String tarih, List<SinifStokuYaniti> siniflar, String toplam, int girisSayisi,
            String kantardaBekleyen, int bekleyenFisSayisi) {
    }

    /** @param ureticiId fişin üreticisi (fiş silinmez, bulunamazsa null) */
    record DepoGirisiYaniti(long id, String tarih, long fisId, Long ureticiId, String kaliteSinifiKodu, String miktar) {
    }

    private final IDepoGirisiKayitlari girisler;
    private final IKantarFisiKayitlari fisler;
    private final IKaliteSinifiKayitlari siniflar;
    private final Clock saat;

    DepoController(IDepoGirisiKayitlari girisler, IKantarFisiKayitlari fisler, IKaliteSinifiKayitlari siniflar,
            Clock saat) {
        this.girisler = girisler;
        this.fisler = fisler;
        this.siniflar = siniflar;
        this.saat = saat;
    }

    /** @param tarih ISO gün (yyyy-aa-gg); boşsa bugün. O günün sonundaki stok. */
    @GetMapping("/api/depo/stok")
    StokYaniti stok(@RequestParam(required = false) String tarih) {
        LocalDate gun = tarih == null || tarih.isBlank() ? LocalDate.now(saat) : MetinCevirici.tarih(tarih, "tarih", "Tarih");
        StokDurumu s = StokHesaplayici.hesapla(girisler.hepsi(), fisler.hepsi(), gun);
        return new StokYaniti(gun.toString(),
                s.siniflar().stream()
                        .map(x -> new SinifStokuYaniti(x.kaliteSinifiKodu(),
                                siniflar.bul(x.kaliteSinifiKodu()).map(KaliteSinifi::ad).orElse(x.kaliteSinifiKodu()),
                                metin(x.miktar()), x.girisSayisi()))
                        .toList(),
                metin(s.toplam()), s.girisSayisi(), metin(s.kantardaBekleyen()), s.bekleyenFisSayisi());
    }

    /** En yeni başta; sinif ya da fisId verilirse süzülür. */
    @GetMapping("/api/depo/girisler")
    List<DepoGirisiYaniti> girisler(@RequestParam(required = false) String sinif,
            @RequestParam(required = false) Long fisId) {
        return girisler.hepsi().reversed().stream()
                .filter(g -> sinif == null || sinif.isBlank() || g.kaliteSinifiKodu().equals(sinif))
                .filter(g -> fisId == null || g.fisId() == fisId)
                .map(this::yanit)
                .toList();
    }

    private DepoGirisiYaniti yanit(DepoGirisi g) {
        Long ureticiId = fisler.bul(g.fisId()).map(KantarFisi::ureticiId).orElse(null);
        return new DepoGirisiYaniti(g.id(), g.tarih().toString(), g.fisId(), ureticiId, g.kaliteSinifiKodu(),
                metin(g.miktar()));
    }

    private static String metin(Agirlik a) {
        return a.kilogram().toPlainString();
    }
}
