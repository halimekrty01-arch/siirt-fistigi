package siirtfistik.api.avanskesinti;

import static siirtfistik.api.avanskesinti.AvansKesintiYanitlari.metin;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import siirtfistik.api.avanskesinti.AvansKesintiIstekleri.AvansIstegi;
import siirtfistik.api.avanskesinti.AvansKesintiYanitlari.AvansYaniti;
import siirtfistik.api.ortak.GecersizIstek;
import siirtfistik.api.ortak.IslemGunlugu;
import siirtfistik.api.ortak.IslemOzeti;
import siirtfistik.api.ortak.IslemOzeti.AlanDegeri;
import siirtfistik.api.ortak.MetinCevirici;
import siirtfistik.cekirdek.isakislari.AvansDurumu;
import siirtfistik.cekirdek.isakislari.AvansKaydi;
import siirtfistik.cekirdek.isakislari.YeniAvans;
import siirtfistik.cekirdek.kayitlar.IAvansKayitlari;
import siirtfistik.cekirdek.model.Avans;
import siirtfistik.api.oturum.Yetki;
import siirtfistik.cekirdek.kurallar.YetkiliIslem;

/** Avans uç noktaları (Gİ-12; K38). İnce (K9, K29). Mahsup Ödeme modülünde (K39). */
@RestController
class AvansController {

    private final IAvansKayitlari avanslar;
    private final AvansKaydi akis;
    private final AvansDurumu durum;
    private final IslemGunlugu gunluk;
    private final Clock saat;

    AvansController(IAvansKayitlari avanslar, AvansKaydi akis, AvansDurumu durum, IslemGunlugu gunluk, Clock saat) {
        this.avanslar = avanslar;
        this.akis = akis;
        this.durum = durum;
        this.gunluk = gunluk;
        this.saat = saat;
    }

    /** En yeni başta; ureticiId verilirse yalnız o üreticinin (en eski başta). */
    @GetMapping("/api/avanslar")
    List<AvansYaniti> liste(@RequestParam(required = false) Long ureticiId) {
        List<Avans> l = ureticiId != null ? avanslar.ureticininAvanslari(ureticiId) : avanslar.hepsi().reversed();
        return l.stream().map(AvansYaniti::kaynak).toList();
    }

    /** @param mahsupEdilen önceki ödemelerde bu üreticinin avanslarından düşülen toplam (K39) */
    record AvansDurumuYaniti(long ureticiId, int avansSayisi, String acikAvansToplami, String mahsupEdilen) {
    }

    @GetMapping("/api/ureticiler/{id}/avans-durumu")
    AvansDurumuYaniti avansDurumu(@PathVariable long id) {
        return new AvansDurumuYaniti(id, avanslar.ureticininAvanslari(id).size(),
                metin(durum.acikAvansToplami(id)), metin(durum.mahsupEdilenToplam(id)));
    }

    record EklemeYaniti(AvansYaniti avans, IslemOzeti islem) {
    }

    @Yetki(YetkiliIslem.AVANS_KAYDI)
    @PostMapping("/api/avanslar")
    ResponseEntity<EklemeYaniti> ekle(@RequestBody AvansIstegi istek) {
        if (istek.ureticiId() == null) {
            throw new GecersizIstek("ureticiId", "Üretici seçilmelidir.");
        }
        Avans a = akis.kaydet(new YeniAvans(istek.ureticiId(),
                MetinCevirici.tarih(istek.verilisTarihi(), "verilisTarihi", "Veriliş tarihi"),
                MetinCevirici.para(istek.tutar(), "tutar", "Tutar")));

        IslemOzeti ozet = new IslemOzeti(LocalDateTime.now(saat), "Avans", "EKLENDI", a.id(),
                List.of(
                        new AlanDegeri("Avans.id", String.valueOf(a.id())),
                        new AlanDegeri("Avans.ureticiId", String.valueOf(a.ureticiId())),
                        new AlanDegeri("Avans.verilisTarihi", a.verilisTarihi().toString()),
                        new AlanDegeri("Avans.tutar", metin(a.tutar()) + " TL")),
                List.of(
                        "Üretici kayıtlı",
                        "Tutar > 0, en fazla 2 ondalık (kuruş)",
                        "Veriliş tarihi bugünden sonra olamaz (VARSAYIM)",
                        "Yalnızca nakit TL avans; ayni avans (gübre, ilaç) yok (VARSAYIM, S18)",
                        "Avans sonraki ödemede, en eskisinden başlanarak mahsup edilir (VARSAYIM, S10)"));
        gunluk.ekle(ozet);
        return ResponseEntity.status(HttpStatus.CREATED).body(new EklemeYaniti(AvansYaniti.kaynak(a), ozet));
    }
}
