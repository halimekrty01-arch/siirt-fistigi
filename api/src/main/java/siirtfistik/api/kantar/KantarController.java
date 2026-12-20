package siirtfistik.api.kantar;

import static siirtfistik.api.ortak.MetinCevirici.agirlik;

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
import siirtfistik.api.ortak.GecersizIstek;
import siirtfistik.api.ortak.IslemGunlugu;
import siirtfistik.api.ortak.IslemOzeti;
import siirtfistik.api.ortak.IslemOzeti.AlanDegeri;
import siirtfistik.api.ortak.KayitBulunamadi;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.hesaplayicilar.NetAgirlikHesaplayici;
import siirtfistik.cekirdek.isakislari.KantarTartimi;
import siirtfistik.cekirdek.isakislari.TartimSonucu;
import siirtfistik.cekirdek.isakislari.YeniTartim;
import siirtfistik.cekirdek.kayitlar.IKantarFisiKayitlari;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.KantarFisi;
import siirtfistik.api.oturum.Yetki;
import siirtfistik.cekirdek.kurallar.YetkiliIslem;

/**
 * Kantar fişi uç noktaları (Gİ-04, Gİ-06, Gİ-22; K35). İnce (K9, K29): metni
 * değer tipine çevirir, cekirdek'i çağırır, yanıtı ve işlem özetini kurar.
 */
@RestController
class KantarController {

    private final IKantarFisiKayitlari fisler;
    private final KantarTartimi kantarTartimi;
    private final IslemGunlugu gunluk;
    private final Clock saat;

    KantarController(IKantarFisiKayitlari fisler, KantarTartimi kantarTartimi, IslemGunlugu gunluk, Clock saat) {
        this.fisler = fisler;
        this.kantarTartimi = kantarTartimi;
        this.gunluk = gunluk;
        this.saat = saat;
    }

    /** En yeni fiş başta; ureticiId verilirse yalnız o üreticinin fişleri. */
    @GetMapping("/api/kantar-fisleri")
    List<KantarFisiYaniti> liste(@RequestParam(required = false) Long ureticiId) {
        List<KantarFisi> kaynak = ureticiId == null ? fisler.hepsi() : fisler.ureticininFisleri(ureticiId);
        return kaynak.reversed().stream().map(KantarFisiYaniti::kaynak).toList();
    }

    @GetMapping("/api/kantar-fisleri/{id}")
    KantarFisiYaniti detay(@PathVariable long id) {
        return fisler.bul(id).map(KantarFisiYaniti::kaynak).orElseThrow(
                () -> new KayitBulunamadi(IsKuraliKodu.FIS_BULUNAMADI, "Fiş #" + id + " yok."));
    }

    record OnizlemeYaniti(String tartimNeti, int bugunkuTartimSayisi) {
    }

    /**
     * Formdaki "otomatik net": hesaplar ama KAYDETMEZ. Arayüz çıkarma yapmasın
     * diye var (K32). Kural çiğnenirse kayıttakiyle aynı 422 hatası döner.
     * Brüt ve dara ikisi de boşsa yalnızca bugünkü tartım sayısı döner
     * (tartimNeti null): üretici seçilir seçilmez not görünsün diye.
     */
    @Yetki(YetkiliIslem.KANTAR_TARTIMI)
    @PostMapping("/api/kantar-fisleri/onizleme")
    OnizlemeYaniti onizleme(@RequestBody KantarIstegi istek) {
        int bugun = istek.ureticiId() == null ? 0 : kantarTartimi.bugunkuTartimSayisi(istek.ureticiId());
        if (bos(istek.brut()) && bos(istek.dara())) {
            return new OnizlemeYaniti(null, bugun);
        }
        Agirlik brut = agirlik(istek.brut(), "brut", "Brüt");
        Agirlik dara = agirlik(istek.dara(), "dara", "Dara");
        Agirlik tartimNeti = NetAgirlikHesaplayici.tartimNeti(brut, dara);
        return new OnizlemeYaniti(KantarFisiYaniti.metin(tartimNeti), bugun);
    }

    private static boolean bos(String s) {
        return s == null || s.isBlank();
    }

    record TartimYaniti(KantarFisiYaniti fis, int ayniGunOncekiTartimSayisi, IslemOzeti islem) {
    }

    @Yetki(YetkiliIslem.KANTAR_TARTIMI)
    @PostMapping("/api/kantar-fisleri")
    ResponseEntity<TartimYaniti> tart(@RequestBody KantarIstegi istek) {
        if (istek.ureticiId() == null) {
            throw new GecersizIstek("ureticiId", "Üretici seçilmelidir.");
        }
        TartimSonucu sonuc = kantarTartimi.tart(new YeniTartim(istek.ureticiId(),
                agirlik(istek.brut(), "brut", "Brüt"), agirlik(istek.dara(), "dara", "Dara"),
                istek.plakaVeyaPartiNo()));

        KantarFisiYaniti fis = KantarFisiYaniti.kaynak(sonuc.fis());
        IslemOzeti ozet = new IslemOzeti(LocalDateTime.now(saat), "KantarFisi", "EKLENDI", fis.id(),
                alanlar(fis), kurallar(sonuc.ayniGunOncekiTartimSayisi()));
        gunluk.ekle(ozet);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new TartimYaniti(fis, sonuc.ayniGunOncekiTartimSayisi(), ozet));
    }

    private static List<AlanDegeri> alanlar(KantarFisiYaniti f) {
        return List.of(
                new AlanDegeri("id", String.valueOf(f.id())),
                new AlanDegeri("ureticiId", String.valueOf(f.ureticiId())),
                new AlanDegeri("tartimZamani", f.tartimZamani()),
                new AlanDegeri("plakaVeyaPartiNo", f.plakaVeyaPartiNo() == null ? "(boş)" : f.plakaVeyaPartiNo()),
                new AlanDegeri("brut", f.brut() + " kg"),
                new AlanDegeri("dara", f.dara() + " kg"),
                new AlanDegeri("tartimNeti", f.tartimNeti() + " kg"),
                new AlanDegeri("durumGecmisi", "TARTILDI → KALITE_BEKLIYOR"));
    }

    private static List<String> kurallar(int oncekiSayi) {
        List<String> liste = new ArrayList<>(List.of(
                "Üretici kayıtlı",
                "Brüt > 0, dara ≥ 0, dara < brüt (NetAgirlikHesaplayici.tartimNeti)",
                "Tartım neti = brüt − dara; kesin net Kalite adımında (K35)",
                "Tartım zamanı sunucu saatinden, Türkiye saati (VARSAYIM, S16)",
                "Durum: Tartıldı → Kalite Bekliyor (VARSAYIM, S24)"));
        if (oncekiSayi > 0) {
            liste.add("Bu üreticinin bugünkü " + (oncekiSayi + 1)
                    + ". tartımı; ayrı fiş olarak kaydedildi (VARSAYIM, S15 — müşteri onayına tabi)");
        }
        return liste;
    }
}
