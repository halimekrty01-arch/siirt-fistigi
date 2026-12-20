package siirtfistik.api.kalite;

import static siirtfistik.api.kalite.KaliteAnaliziYaniti.metin;
import static siirtfistik.api.ortak.MetinCevirici.oran;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import siirtfistik.api.ortak.GecersizIstek;
import siirtfistik.api.ortak.IslemGunlugu;
import siirtfistik.api.ortak.IslemOzeti;
import siirtfistik.api.ortak.IslemOzeti.AlanDegeri;
import siirtfistik.cekirdek.hesaplayicilar.NetAgirlikSonucu;
import siirtfistik.cekirdek.isakislari.KaliteSiniflandirma;
import siirtfistik.cekirdek.isakislari.KaliteSonucu;
import siirtfistik.cekirdek.isakislari.YeniKaliteAnalizi;
import siirtfistik.cekirdek.kayitlar.IKaliteAnaliziKayitlari;
import siirtfistik.api.oturum.Yetki;
import siirtfistik.cekirdek.kurallar.YetkiliIslem;

/**
 * Kalite analizi uç noktaları (Gİ-05, Gİ-07; K36). İnce (K9, K29).
 * Bir kayıt İKİ modeli değiştirir: KaliteAnalizi eklenir (kayıt no = fiş no,
 * fiş başına bir analiz), KantarFisi'nin durumu ilerler. İşlem özeti ikisini de
 * söyler; fişin değişimi "KantarFisi #n.durum" satırındadır.
 */
@RestController
class KaliteController {

    private final IKaliteAnaliziKayitlari analizler;
    private final KaliteSiniflandirma akis;
    private final IslemGunlugu gunluk;
    private final Clock saat;

    KaliteController(IKaliteAnaliziKayitlari analizler, KaliteSiniflandirma akis, IslemGunlugu gunluk, Clock saat) {
        this.analizler = analizler;
        this.akis = akis;
        this.gunluk = gunluk;
        this.saat = saat;
    }

    /** En yeni başta; fisId verilirse yalnız o fişinki (0 ya da 1 kayıt). */
    @GetMapping("/api/kalite-analizleri")
    List<KaliteAnaliziYaniti> liste(@RequestParam(required = false) Long fisId) {
        if (fisId != null) {
            return analizler.fisinAnalizi(fisId).map(KaliteAnaliziYaniti::kaynak).stream().toList();
        }
        return analizler.hepsi().reversed().stream().map(KaliteAnaliziYaniti::kaynak).toList();
    }

    record OnizlemeYaniti(String tartimNeti, String nemDusumu, String yabanciMaddeDusumu, String net) {
    }

    /** Kaydetmeden kesin net (K32: arayüz hesaplamaz). */
    @Yetki(YetkiliIslem.KALITE_ANALIZI)
    @PostMapping("/api/kalite-analizleri/onizleme")
    OnizlemeYaniti onizleme(@RequestBody KaliteIstegi istek) {
        NetAgirlikSonucu s = akis.onizle(fisId(istek),
                oran(istek.nemOrani(), "nemOrani", "Nem oranı"),
                oran(istek.yabanciMaddeOrani(), "yabanciMaddeOrani", "Yabancı madde oranı"));
        return new OnizlemeYaniti(metin(s.tartimNeti()), metin(s.nemDusumu()),
                metin(s.yabanciMaddeDusumu()), metin(s.net()));
    }

    record KaydetmeYaniti(KaliteAnaliziYaniti analiz, String fisDurumu, IslemOzeti islem) {
    }

    @Yetki(YetkiliIslem.KALITE_ANALIZI)
    @PostMapping("/api/kalite-analizleri")
    ResponseEntity<KaydetmeYaniti> kaydet(@RequestBody KaliteIstegi istek) {
        long fisId = fisId(istek);
        if (istek.kaliteSinifiKodu() == null || istek.kaliteSinifiKodu().isBlank()) {
            throw new GecersizIstek("kaliteSinifiKodu", "Kalite sınıfı seçilmelidir.");
        }
        KaliteSonucu sonuc = akis.kaydet(new YeniKaliteAnalizi(fisId, istek.kaliteSinifiKodu(),
                oran(istek.nemOrani(), "nemOrani", "Nem oranı"),
                oran(istek.yabanciMaddeOrani(), "yabanciMaddeOrani", "Yabancı madde oranı")));

        KaliteAnaliziYaniti a = KaliteAnaliziYaniti.kaynak(sonuc.analiz());
        IslemOzeti ozet = new IslemOzeti(LocalDateTime.now(saat), "KaliteAnalizi", "EKLENDI", fisId,
                List.of(
                        new AlanDegeri("KaliteAnalizi.fisId", String.valueOf(fisId)),
                        new AlanDegeri("KaliteAnalizi.kaliteSinifiKodu", a.kaliteSinifiKodu()),
                        new AlanDegeri("KaliteAnalizi.nemOrani", "%" + a.nemOrani()),
                        new AlanDegeri("KaliteAnalizi.yabanciMaddeOrani", "%" + a.yabanciMaddeOrani()),
                        new AlanDegeri("KaliteAnalizi.nemDusumu", a.nemDusumu() + " kg"),
                        new AlanDegeri("KaliteAnalizi.yabanciMaddeDusumu", a.yabanciMaddeDusumu() + " kg"),
                        new AlanDegeri("KaliteAnalizi.net", a.net() + " kg"),
                        new AlanDegeri("KantarFisi #" + fisId + ".durum", "KALITE_BEKLIYOR → KALITE_BELIRLENDI"),
                        new AlanDegeri("DepoGirisi.id", String.valueOf(sonuc.depoGirisi().id())),
                        new AlanDegeri("DepoGirisi.tarih", sonuc.depoGirisi().tarih().toString()),
                        new AlanDegeri("DepoGirisi.kaliteSinifiKodu", sonuc.depoGirisi().kaliteSinifiKodu()),
                        new AlanDegeri("DepoGirisi.miktar", sonuc.depoGirisi().miktar().kilogram().toPlainString() + " kg")),
                List.of(
                        "Fiş var ve 'Kalite Bekliyor' durumunda (analiz bir kez girilir)",
                        "Kalite sınıfı parametrelerde var ve aktif (K36)",
                        "Nem ve yabancı madde düşümü aynı tabandan, (brüt − dara) üzerinden; zincirleme değil (VARSAYIM, S4)",
                        "Her düşüm grama yuvarlanır; standart nem eşiği yok (VARSAYIM, S4)",
                        "Boş kabuk ve çürük yabancı maddeye dahil (VARSAYIM, S17)",
                        "Net > 0 (NetAgirlikHesaplayici)",
                        "Fiş durumu yalnızca bir sonrakine ilerler (VARSAYIM, S24)",
                        "Kesin net, sınıfıyla depo stokuna girer; tarih = teslim (tartım) günü (VARSAYIM, S4, K40)"));
        gunluk.ekle(ozet);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new KaydetmeYaniti(a, sonuc.fis().durum().name(), ozet));
    }

    private static long fisId(KaliteIstegi istek) {
        if (istek.fisId() == null) {
            throw new GecersizIstek("fisId", "Fiş seçilmelidir.");
        }
        return istek.fisId();
    }
}
