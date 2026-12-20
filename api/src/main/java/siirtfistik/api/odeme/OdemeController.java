package siirtfistik.api.odeme;

import static siirtfistik.api.odeme.OdemeYanitlari.metin;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import siirtfistik.api.odeme.OdemeYanitlari.AvansMahsubuYaniti;
import siirtfistik.api.odeme.OdemeYanitlari.BekleyenFisYaniti;
import siirtfistik.api.odeme.OdemeYanitlari.FisTutariYaniti;
import siirtfistik.api.odeme.OdemeYanitlari.HesapOzetiYaniti;
import siirtfistik.api.odeme.OdemeYanitlari.KesintiSatiriYaniti;
import siirtfistik.api.odeme.OdemeYanitlari.OdemeDokumuYaniti;
import siirtfistik.api.odeme.OdemeYanitlari.OdemeYaniti;
import siirtfistik.api.ortak.GecersizIstek;
import siirtfistik.api.ortak.IslemGunlugu;
import siirtfistik.api.ortak.IslemOzeti;
import siirtfistik.api.ortak.IslemOzeti.AlanDegeri;
import siirtfistik.cekirdek.isakislari.AvansDurumu;
import siirtfistik.cekirdek.isakislari.OdemeSonucu;
import siirtfistik.cekirdek.isakislari.UreticiOdemesi;
import siirtfistik.cekirdek.kayitlar.IFisFiyatiKayitlari;
import siirtfistik.cekirdek.kayitlar.IOdemeKayitlari;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.FisDurumu;
import siirtfistik.cekirdek.model.KantarFisi;
import siirtfistik.cekirdek.model.Odeme;
import siirtfistik.api.oturum.Yetki;
import siirtfistik.cekirdek.kurallar.YetkiliIslem;

/** Ödeme uç noktaları (Gİ-15, Gİ-16, Gİ-17; K39). İnce (K9, K29): hesap cekirdek'te. */
@RestController
class OdemeController {

    record OdemeIstegi(Long ureticiId) {
    }

    private final UreticiOdemesi akis;
    private final IOdemeKayitlari odemeler;
    private final IFisFiyatiKayitlari fisFiyatlari;
    private final AvansDurumu avansDurumu;
    private final IslemGunlugu gunluk;
    private final Clock saat;

    OdemeController(UreticiOdemesi akis, IOdemeKayitlari odemeler, IFisFiyatiKayitlari fisFiyatlari,
            AvansDurumu avansDurumu, IslemGunlugu gunluk, Clock saat) {
        this.akis = akis;
        this.odemeler = odemeler;
        this.fisFiyatlari = fisFiyatlari;
        this.avansDurumu = avansDurumu;
        this.gunluk = gunluk;
        this.saat = saat;
    }

    /** En yeni başta; ureticiId verilirse yalnız o üreticinin. */
    @GetMapping("/api/odemeler")
    List<OdemeYaniti> liste(@RequestParam(required = false) Long ureticiId) {
        List<Odeme> l = ureticiId != null ? odemeler.ureticininOdemeleri(ureticiId) : odemeler.hepsi();
        return l.reversed().stream().map(this::yanit).toList();
    }

    /** Kaydetmeden döküm. */
    @GetMapping("/api/odemeler/onizleme")
    OdemeDokumuYaniti onizleme(@RequestParam long ureticiId) {
        return OdemeDokumuYaniti.kaynak(ureticiId, akis.onizle(ureticiId));
    }

    @GetMapping("/api/odemeler/bekleyen-fisler")
    List<BekleyenFisYaniti> bekleyenler(@RequestParam long ureticiId) {
        return akis.odemeyeGirmeyenFisler(ureticiId).stream()
                .map(f -> new BekleyenFisYaniti(f.id(), f.tartimZamani().toString(), f.durum().name(),
                        f.durum() == FisDurumu.KALITE_BELIRLENDI
                                ? "Fiyatlandırılmadı (Günlük Fiyat ekranı)"
                                : "Kalite analizi yapılmadı (Kalite ekranı)"))
                .toList();
    }

    @GetMapping("/api/ureticiler/{id}/hesap-ozeti")
    HesapOzetiYaniti hesapOzeti(@PathVariable long id) {
        String net = null;
        String aciklama = null;
        try {
            net = metin(akis.onizle(id).netOdeme());
        } catch (IsKuraliIhlali e) {
            if (e.kod() != IsKuraliKodu.ODENECEK_FIS_YOK && e.kod() != IsKuraliKodu.KESINTI_TOPLAMI_BRUTU_ASIYOR) {
                throw e;
            }
            aciklama = e.getMessage();
        }
        return new HesapOzetiYaniti(id, akis.odenecekFisler(id).size(), akis.odemeyeGirmeyenFisler(id).size(),
                metin(avansDurumu.acikAvansToplami(id)), net, aciklama);
    }

    record OdemeEklemeYaniti(OdemeYaniti odeme, IslemOzeti islem) {
    }

    @Yetki(YetkiliIslem.ODEME_KAYDI)
    @PostMapping("/api/odemeler")
    ResponseEntity<OdemeEklemeYaniti> ode(@RequestBody OdemeIstegi istek) {
        if (istek.ureticiId() == null) {
            throw new GecersizIstek("ureticiId", "Üretici seçilmelidir.");
        }
        OdemeSonucu s = akis.kaydet(istek.ureticiId());
        Odeme o = s.odeme();
        OdemeYaniti y = yanit(o);

        List<AlanDegeri> alanlar = new ArrayList<>(List.of(
                new AlanDegeri("Odeme.id", String.valueOf(o.id())),
                new AlanDegeri("Odeme.ureticiId", String.valueOf(o.ureticiId())),
                new AlanDegeri("Odeme.odemeTarihi", o.odemeTarihi().toString()),
                new AlanDegeri("Odeme.fisIdleri", o.fisIdleri().toString()),
                new AlanDegeri("Odeme.odemeBrutu", y.odemeBrutu() + " TL")));
        for (KesintiSatiriYaniti k : y.kesintiler()) {
            alanlar.add(new AlanDegeri("Odeme.kesintiler", k.tur() + " %" + k.oran() + " → " + k.tutar() + " TL"));
        }
        for (AvansMahsubuYaniti m : y.avansMahsuplari()) {
            alanlar.add(new AlanDegeri("Odeme.avansMahsuplari", "Avans #" + m.avansId() + " → " + m.tutar() + " TL"));
        }
        alanlar.add(new AlanDegeri("Odeme.netOdeme", y.netOdeme() + " TL"));
        for (KantarFisi f : s.fisler()) {
            alanlar.add(new AlanDegeri("KantarFisi#" + f.id() + ".durum", "FIYATLANDI → " + f.durum().name()));
        }

        IslemOzeti ozet = new IslemOzeti(LocalDateTime.now(saat), "Odeme", "EKLENDI", o.id(), alanlar,
                List.of(
                        "Üreticinin 'Fiyatlandı' durumundaki bütün fişleri tek seferde ödenir (VARSAYIM, S11)",
                        "Ödeme brütü = fiş tutarlarının toplamı; fiş tutarı fiyatlandırmada bir kez yuvarlandı (S9)",
                        "Kesintiler ödeme brütü üzerinden, ödeme günü oranıyla (S8, S14)",
                        "Avans en eskisinden başlanarak mahsup edilir; net ödeme 0'ın altına inmez (VARSAYIM, S10)",
                        "Net ödeme 0 olsa da kayıt oluşur, fişler kapanır (Gİ-17)",
                        "Fişler 'Ödemeye Hazır' olur; ödemenin onayı, 'ödendi' ve iptal AÇIK (S20, S28)"));
        gunluk.ekle(ozet);
        return ResponseEntity.status(HttpStatus.CREATED).body(new OdemeEklemeYaniti(y, ozet));
    }

    private OdemeYaniti yanit(Odeme o) {
        List<FisTutariYaniti> fisler = o.fisIdleri().stream()
                .map(id -> new FisTutariYaniti(id, fisFiyatlari.fisinFiyati(id).map(f -> metin(f.tutar())).orElse(null)))
                .toList();
        return new OdemeYaniti(o.id(), o.ureticiId(), o.odemeTarihi().toString(), "HESAPLANDI", fisler,
                metin(o.odemeBrutu()), o.kesintiler().stream().map(KesintiSatiriYaniti::kaynak).toList(),
                o.avansMahsuplari().stream().map(AvansMahsubuYaniti::kaynak).toList(), metin(o.netOdeme()));
    }
}
