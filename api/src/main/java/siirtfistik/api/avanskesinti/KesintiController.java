package siirtfistik.api.avanskesinti;

import static siirtfistik.api.avanskesinti.AvansKesintiYanitlari.metin;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import siirtfistik.api.avanskesinti.AvansKesintiIstekleri.BitirIstegi;
import siirtfistik.api.avanskesinti.AvansKesintiIstekleri.KesintiIstegi;
import siirtfistik.api.avanskesinti.AvansKesintiIstekleri.OnizlemeIstegi;
import siirtfistik.api.avanskesinti.AvansKesintiYanitlari.KesintiParametresiYaniti;
import siirtfistik.api.avanskesinti.AvansKesintiYanitlari.KesintiSatiriYaniti;
import siirtfistik.api.ortak.GecersizIstek;
import siirtfistik.api.ortak.IslemGunlugu;
import siirtfistik.api.ortak.IslemOzeti;
import siirtfistik.api.ortak.IslemOzeti.AlanDegeri;
import siirtfistik.api.ortak.MetinCevirici;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.hesaplayicilar.KesintiHesaplayici;
import siirtfistik.cekirdek.hesaplayicilar.KesintiSonucu;
import siirtfistik.cekirdek.isakislari.KesintiParametresiGirisi;
import siirtfistik.cekirdek.isakislari.YeniKesintiParametresi;
import siirtfistik.cekirdek.kayitlar.IKesintiParametresiKayitlari;
import siirtfistik.cekirdek.model.KesintiParametresi;
import siirtfistik.api.oturum.Yetki;
import siirtfistik.cekirdek.kurallar.YetkiliIslem;

/** Kesinti parametreleri ve kesinti önizlemesi (Gİ-13, Gİ-14; K14, K38). İnce (K9, K29). */
@RestController
class KesintiController {

    private final IKesintiParametresiKayitlari parametreler;
    private final KesintiParametresiGirisi akis;
    private final IslemGunlugu gunluk;
    private final Clock saat;

    KesintiController(IKesintiParametresiKayitlari parametreler, KesintiParametresiGirisi akis,
            IslemGunlugu gunluk, Clock saat) {
        this.parametreler = parametreler;
        this.akis = akis;
        this.gunluk = gunluk;
        this.saat = saat;
    }

    /** Eklenme sırasıyla. */
    @GetMapping("/api/parametreler/kesintiler")
    List<KesintiParametresiYaniti> liste() {
        return parametreler.hepsi().stream().map(KesintiParametresiYaniti::kaynak).toList();
    }

    record ParametreYaniti(KesintiParametresiYaniti parametre, IslemOzeti islem) {
    }

    @Yetki(YetkiliIslem.KESINTI_PARAMETRESI)
    @PostMapping("/api/parametreler/kesintiler")
    ResponseEntity<ParametreYaniti> ekle(@RequestBody KesintiIstegi istek) {
        Optional<LocalDate> bitis = istek.bitis() == null || istek.bitis().isBlank()
                ? Optional.empty()
                : Optional.of(MetinCevirici.tarih(istek.bitis(), "bitis", "Bitiş"));
        KesintiParametresi p = akis.gir(new YeniKesintiParametresi(istek.tur(),
                MetinCevirici.oran(istek.oran(), "oran", "Oran"),
                MetinCevirici.tarih(istek.baslangic(), "baslangic", "Başlangıç"), bitis));

        KesintiParametresiYaniti y = KesintiParametresiYaniti.kaynak(p);
        IslemOzeti ozet = new IslemOzeti(LocalDateTime.now(saat), "KesintiParametresi", "EKLENDI", p.id(),
                List.of(
                        new AlanDegeri("KesintiParametresi.id", String.valueOf(p.id())),
                        new AlanDegeri("KesintiParametresi.tur", y.tur()),
                        new AlanDegeri("KesintiParametresi.oran", "%" + y.oran()),
                        new AlanDegeri("KesintiParametresi.baslangic", y.baslangic()),
                        new AlanDegeri("KesintiParametresi.bitis", y.bitis() == null ? "süresiz" : y.bitis())),
                List.of(
                        "Tür boş değil; türler koda yazılı değil (K14, S8)",
                        "Oran 0–100, en fazla 2 ondalık (K21)",
                        "Bitiş başlangıçtan önce olamaz",
                        "Aynı tür için tarih aralıkları çakışamaz; uç günler dahil, bitiş boşsa süresiz (Gİ-13, VARSAYIM K14)",
                        "Tür karşılaştırması büyük/küçük harfe duyarsız (VARSAYIM)",
                        "Hiçbir kayıt kendiliğinden kapanmaz; eski oran 'Bitir' ile kapatılır (K38)"));
        gunluk.ekle(ozet);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ParametreYaniti(y, ozet));
    }

    @Yetki(YetkiliIslem.KESINTI_PARAMETRESI)
    @PostMapping("/api/parametreler/kesintiler/{id}/bitir")
    ParametreYaniti bitir(@PathVariable long id, @RequestBody BitirIstegi istek) {
        KesintiParametresi p = akis.bitir(id, MetinCevirici.tarih(istek.bitis(), "bitis", "Bitiş"));

        KesintiParametresiYaniti y = KesintiParametresiYaniti.kaynak(p);
        IslemOzeti ozet = new IslemOzeti(LocalDateTime.now(saat), "KesintiParametresi", "GUNCELLENDI", p.id(),
                List.of(new AlanDegeri("KesintiParametresi #" + p.id() + ".bitis", "süresiz → " + y.bitis())),
                List.of(
                        "Kayıt var ve süresiz (bitiş bir kez verilir)",
                        "Bitiş başlangıçtan önce olamaz; bitiş günü dahil (VARSAYIM K14)",
                        "Oran ve başlangıç değişmez; düzeltme AÇIK (S27)"));
        gunluk.ekle(ozet);
        return new ParametreYaniti(y, ozet);
    }

    record OnizlemeYaniti(String brut, String tarih, List<KesintiSatiriYaniti> satirlar, String toplam, String kalan) {
    }

    /** Kaydetmeden kesinti dökümü (K32: arayüz hesaplamaz). Ödeme modülü aynı hesaplayıcıyı kullanacak. */
    @Yetki(YetkiliIslem.KESINTI_PARAMETRESI)
    @PostMapping("/api/kesintiler/onizleme")
    OnizlemeYaniti onizleme(@RequestBody OnizlemeIstegi istek) {
        Para brut = MetinCevirici.para(istek.brut(), "brut", "Ödeme brütü");
        if (brut.kucuktur(Para.SIFIR)) {
            throw new GecersizIstek("brut", "Ödeme brütü eksi olamaz.");
        }
        LocalDate tarih = MetinCevirici.tarih(istek.tarih(), "tarih", "Ödeme tarihi");
        KesintiSonucu s = KesintiHesaplayici.hesapla(brut, tarih, parametreler.hepsi());
        return new OnizlemeYaniti(metin(s.odemeBrutu()), tarih.toString(),
                s.satirlar().stream().map(KesintiSatiriYaniti::kaynak).toList(), metin(s.toplam()), metin(s.kalan()));
    }
}
