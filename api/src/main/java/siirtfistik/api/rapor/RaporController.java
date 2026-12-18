package siirtfistik.api.rapor;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import siirtfistik.api.ortak.MetinCevirici;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.hesaplayicilar.AlimToplami;
import siirtfistik.cekirdek.hesaplayicilar.Donem;
import siirtfistik.cekirdek.hesaplayicilar.GunlukAlimOzeti;
import siirtfistik.cekirdek.hesaplayicilar.KesintiOzeti;
import siirtfistik.cekirdek.hesaplayicilar.RaporTeslimati;
import siirtfistik.cekirdek.hesaplayicilar.UreticiDokumu;
import siirtfistik.cekirdek.isakislari.RaporHazirlama;

/**
 * Rapor uç noktaları (Gİ-21; K41). Yalnızca okur; ince (K9, K29): her toplam
 * cekirdek'teki hesaplayıcılardan. Dönem verilmezse ayın ilk günü – bugün.
 * Hangi raporların istendiği ve CSV/PDF biçimi AÇIK (S13).
 */
@RestController
class RaporController {

    record DonemYaniti(String baslangic, String bitis) {
    }

    /** Değeri henüz olmayan alan null (kalitesi ya da fiyatı yok), 0 değil. */
    record AlimToplamiYaniti(int fisSayisi, String tartimNeti, int kaliteliFisSayisi, String kesinNet,
            int fiyatliFisSayisi, String tutar) {
        static AlimToplamiYaniti kaynak(AlimToplami t) {
            return new AlimToplamiYaniti(t.fisSayisi(), kg(t.tartimNeti()), t.kaliteliFisSayisi(), kg(t.kesinNet()),
                    t.fiyatliFisSayisi(), tl(t.tutar()));
        }
    }

    record TeslimatYaniti(long fisId, String teslimGunu, String durum, String tartimNeti, String kaliteSinifiKodu,
            String kesinNet, String tutar) {
        static TeslimatYaniti kaynak(RaporTeslimati t) {
            return new TeslimatYaniti(t.fisId(), t.teslimGunu().toString(), t.durum().name(), kg(t.tartimNeti()),
                    t.kaliteSinifiKodu().orElse(null), t.kesinNet().map(RaporController::kg).orElse(null),
                    t.tutar().map(RaporController::tl).orElse(null));
        }
    }

    record AvansSatiriYaniti(long id, String verilisTarihi, String tutar) {
    }

    record OdemeSatiriYaniti(long id, String odemeTarihi, List<Long> fisIdleri, String odemeBrutu,
            String kesintiToplami, String mahsupToplami, String netOdeme) {
    }

    record UreticiDokumuYaniti(long ureticiId, DonemYaniti donem, List<TeslimatYaniti> teslimatlar,
            AlimToplamiYaniti teslimatToplami, List<AvansSatiriYaniti> avanslar, String avansToplami,
            List<OdemeSatiriYaniti> odemeler, String odemeBrutuToplami, String kesintiToplami, String mahsupToplami,
            String netOdemeToplami) {
    }

    record GunYaniti(String gun, AlimToplamiYaniti toplam) {
    }

    record GunlukAlimYaniti(DonemYaniti donem, List<GunYaniti> gunler, AlimToplamiYaniti toplam) {
    }

    record KesintiTuruYaniti(String tur, String tutar, int odemeSayisi) {
    }

    record KesintiOzetiYaniti(DonemYaniti donem, int odemeSayisi, String odemeBrutuToplami,
            List<KesintiTuruYaniti> turler, String kesintiToplami) {
    }

    private final RaporHazirlama raporlar;
    private final Clock saat;

    RaporController(RaporHazirlama raporlar, Clock saat) {
        this.raporlar = raporlar;
        this.saat = saat;
    }

    @GetMapping("/api/raporlar/uretici-dokumu")
    UreticiDokumuYaniti ureticiDokumu(@RequestParam long ureticiId, @RequestParam(required = false) String baslangic,
            @RequestParam(required = false) String bitis) {
        UreticiDokumu d = raporlar.ureticiDokumu(ureticiId, donem(baslangic, bitis));
        return new UreticiDokumuYaniti(d.ureticiId(), donemYaniti(d.donem()),
                d.teslimatlar().stream().map(TeslimatYaniti::kaynak).toList(),
                AlimToplamiYaniti.kaynak(d.teslimatToplami()),
                d.avanslar().stream().map(a -> new AvansSatiriYaniti(a.id(), a.verilisTarihi().toString(), tl(a.tutar())))
                        .toList(),
                tl(d.avansToplami()),
                d.odemeler().stream()
                        .map(s -> new OdemeSatiriYaniti(s.odeme().id(), s.odeme().odemeTarihi().toString(),
                                s.odeme().fisIdleri(), tl(s.odeme().odemeBrutu()), tl(s.kesintiToplami()),
                                tl(s.mahsupToplami()), tl(s.odeme().netOdeme())))
                        .toList(),
                tl(d.odemeBrutuToplami()), tl(d.kesintiToplami()), tl(d.mahsupToplami()), tl(d.netOdemeToplami()));
    }

    @GetMapping("/api/raporlar/gunluk-alim")
    GunlukAlimYaniti gunlukAlim(@RequestParam(required = false) String baslangic,
            @RequestParam(required = false) String bitis) {
        GunlukAlimOzeti o = raporlar.gunlukAlim(donem(baslangic, bitis));
        return new GunlukAlimYaniti(donemYaniti(o.donem()),
                o.gunler().stream().map(g -> new GunYaniti(g.gun().toString(), AlimToplamiYaniti.kaynak(g.toplam()))).toList(),
                AlimToplamiYaniti.kaynak(o.toplam()));
    }

    @GetMapping("/api/raporlar/kesinti-ozeti")
    KesintiOzetiYaniti kesintiOzeti(@RequestParam(required = false) String baslangic,
            @RequestParam(required = false) String bitis) {
        KesintiOzeti o = raporlar.kesintiOzeti(donem(baslangic, bitis));
        return new KesintiOzetiYaniti(donemYaniti(o.donem()), o.odemeSayisi(), tl(o.odemeBrutuToplami()),
                o.turler().stream().map(t -> new KesintiTuruYaniti(t.tur(), tl(t.tutar()), t.odemeSayisi())).toList(),
                tl(o.kesintiToplami()));
    }

    /** Boş başlangıç: ayın ilk günü; boş bitiş: bugün (sunucu saati). */
    private Donem donem(String baslangic, String bitis) {
        LocalDate bugun = LocalDate.now(saat);
        LocalDate b = bos(baslangic) ? bugun.withDayOfMonth(1) : MetinCevirici.tarih(baslangic, "baslangic", "Başlangıç");
        LocalDate s = bos(bitis) ? bugun : MetinCevirici.tarih(bitis, "bitis", "Bitiş");
        return new Donem(b, s);
    }

    private static boolean bos(String s) {
        return s == null || s.isBlank();
    }

    private static DonemYaniti donemYaniti(Donem d) {
        return new DonemYaniti(d.baslangic().toString(), d.bitis().toString());
    }

    private static String kg(Agirlik a) {
        return a.kilogram().toPlainString();
    }

    private static String tl(Para p) {
        return p.tutar().toPlainString();
    }
}
