package siirtfistik.api.fiyat;

import static siirtfistik.api.fiyat.FiyatYanitlari.metin;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import siirtfistik.api.fiyat.FiyatYanitlari.FisFiyatiYaniti;
import siirtfistik.api.fiyat.FiyatYanitlari.GunlukFiyatYaniti;
import siirtfistik.api.ortak.GecersizIstek;
import siirtfistik.api.ortak.IslemGunlugu;
import siirtfistik.api.ortak.IslemOzeti;
import siirtfistik.api.ortak.IslemOzeti.AlanDegeri;
import siirtfistik.api.ortak.MetinCevirici;
import siirtfistik.cekirdek.isakislari.FisFiyatlandirma;
import siirtfistik.cekirdek.isakislari.FiyatGirisi;
import siirtfistik.cekirdek.isakislari.FiyatlandirmaSonucu;
import siirtfistik.cekirdek.isakislari.YeniGunlukFiyat;
import siirtfistik.cekirdek.kayitlar.IFisFiyatiKayitlari;
import siirtfistik.cekirdek.kayitlar.IGunlukFiyatKayitlari;
import siirtfistik.cekirdek.kayitlar.IKantarFisiKayitlari;
import siirtfistik.cekirdek.kurallar.FiyatBelirlemeKurali;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.model.FisDurumu;
import siirtfistik.cekirdek.model.FisFiyati;
import siirtfistik.cekirdek.model.GunlukFiyat;
import siirtfistik.cekirdek.model.KantarFisi;
import siirtfistik.api.oturum.Yetki;
import siirtfistik.cekirdek.kurallar.YetkiliIslem;

/**
 * Günlük fiyat ve fiş fiyatlandırma uç noktaları (Gİ-09, Gİ-10, Gİ-11; K37).
 * İnce (K9, K29): fiyat seçimi ve tutar cekirdek'te.
 */
@RestController
class FiyatController {

    private final IGunlukFiyatKayitlari gunlukFiyatlar;
    private final IFisFiyatiKayitlari fisFiyatlari;
    private final IKantarFisiKayitlari fisler;
    private final FiyatGirisi fiyatGirisi;
    private final FisFiyatlandirma fiyatlandirma;
    private final IslemGunlugu gunluk;
    private final Clock saat;

    FiyatController(IGunlukFiyatKayitlari gunlukFiyatlar, IFisFiyatiKayitlari fisFiyatlari,
            IKantarFisiKayitlari fisler, FiyatGirisi fiyatGirisi, FisFiyatlandirma fiyatlandirma,
            IslemGunlugu gunluk, Clock saat) {
        this.gunlukFiyatlar = gunlukFiyatlar;
        this.fisFiyatlari = fisFiyatlari;
        this.fisler = fisler;
        this.fiyatGirisi = fiyatGirisi;
        this.fiyatlandirma = fiyatlandirma;
        this.gunluk = gunluk;
        this.saat = saat;
    }

    // ------------------------------------------------------------ günlük fiyat

    /** En yeni gün başta; tarih verilirse yalnız o gün. */
    @GetMapping("/api/gunluk-fiyatlar")
    List<GunlukFiyatYaniti> fiyatlar(@RequestParam(required = false) String tarih) {
        List<GunlukFiyat> l = tarih == null
                ? gunlukFiyatlar.hepsi().reversed()
                : gunlukFiyatlar.gununFiyatlari(MetinCevirici.tarih(tarih, "tarih", "Tarih"));
        return l.stream().map(GunlukFiyatYaniti::kaynak).toList();
    }

    record FiyatGirisYaniti(GunlukFiyatYaniti fiyat, IslemOzeti islem) {
    }

    @Yetki(YetkiliIslem.FIYAT_GIRISI)
    @PostMapping("/api/gunluk-fiyatlar")
    ResponseEntity<FiyatGirisYaniti> fiyatGir(@RequestBody FiyatIstegi istek) {
        var tarih = MetinCevirici.tarih(istek.tarih(), "tarih", "Tarih");
        if (istek.kaliteSinifiKodu() == null || istek.kaliteSinifiKodu().isBlank()) {
            throw new GecersizIstek("kaliteSinifiKodu", "Kalite sınıfı seçilmelidir.");
        }
        GunlukFiyat f = fiyatGirisi.gir(new YeniGunlukFiyat(tarih, istek.kaliteSinifiKodu(),
                MetinCevirici.birimFiyat(istek.birimFiyat(), "birimFiyat", "Birim fiyat")));

        // GunlukFiyat'ın teknik numarası yok (anahtarı tarih + sınıf); kayıt no = giriş sırası.
        IslemOzeti ozet = new IslemOzeti(LocalDateTime.now(saat), "GunlukFiyat", "EKLENDI",
                gunlukFiyatlar.hepsi().size(),
                List.of(
                        new AlanDegeri("GunlukFiyat.tarih", f.tarih().toString()),
                        new AlanDegeri("GunlukFiyat.kaliteSinifiKodu", f.kaliteSinifiKodu()),
                        new AlanDegeri("GunlukFiyat.birimFiyat", metin(f.birimFiyat()) + " TL/kg")),
                List.of(
                        "Kalite sınıfı parametrelerde var ve aktif (K36)",
                        "Birim fiyat > 0, en fazla 2 ondalık (BirimFiyat, Gİ-09)",
                        "Bir gün + sınıf için tek fiyat; düzeltme yok (VARSAYIM, S16, S26)",
                        "Fiyat kalite sınıfına bağlı: tarih + sınıf → fiyat (VARSAYIM, S6)",
                        "Fiyat girilince fişler kendiliğinden fiyatlanmaz (K37)"));
        gunluk.ekle(ozet);
        return ResponseEntity.status(HttpStatus.CREATED).body(new FiyatGirisYaniti(GunlukFiyatYaniti.kaynak(f), ozet));
    }

    // ------------------------------------------------------------ fiş fiyatlandırma

    /** En yeni başta; fisId verilirse yalnız o fişinki (0 ya da 1 kayıt). */
    @GetMapping("/api/fis-fiyatlari")
    List<FisFiyatiYaniti> fisFiyatlari(@RequestParam(required = false) Long fisId) {
        if (fisId != null) {
            return fisFiyatlari.fisinFiyati(fisId).map(FisFiyatiYaniti::kaynak).stream().toList();
        }
        return fisFiyatlari.hepsi().reversed().stream().map(FisFiyatiYaniti::kaynak).toList();
    }

    record Hata(String kod, String mesaj) {
    }

    /**
     * "Kalite Belirlendi" fişleri ve her birinin önizlemesi (cekirdek hesaplar):
     * fiyat bulunursa onizleme dolu, bulunmazsa hata dolu. Kayıt yapmaz.
     */
    record BekleyenFis(long fisId, long ureticiId, String tartimZamani, String fiyatTarihi,
            FisFiyatiYaniti onizleme, Hata hata) {
    }

    @GetMapping("/api/fis-fiyatlari/bekleyenler")
    List<BekleyenFis> bekleyenler() {
        return fisler.hepsi().stream()
                .filter(f -> f.durum() == FisDurumu.KALITE_BELIRLENDI)
                .sorted(Comparator.comparing(KantarFisi::tartimZamani))
                .map(this::bekleyen)
                .toList();
    }

    private BekleyenFis bekleyen(KantarFisi f) {
        String gun = FiyatBelirlemeKurali.fiyatGunu(f).toString();
        try {
            FisFiyati o = fiyatlandirma.onizle(f.id());
            return new BekleyenFis(f.id(), f.ureticiId(), f.tartimZamani().toString(), gun,
                    FisFiyatiYaniti.kaynak(o), null);
        } catch (IsKuraliIhlali e) {
            return new BekleyenFis(f.id(), f.ureticiId(), f.tartimZamani().toString(), gun,
                    null, new Hata(e.kod().name(), e.getMessage()));
        }
    }

    record FiyatlandirmaYaniti(FisFiyatiYaniti fiyat, String fisDurumu, IslemOzeti islem) {
    }

    @Yetki(YetkiliIslem.FIS_FIYATLANDIRMA)
    @PostMapping("/api/fis-fiyatlari")
    ResponseEntity<FiyatlandirmaYaniti> fiyatlandir(@RequestBody FiyatlandirmaIstegi istek) {
        if (istek.fisId() == null) {
            throw new GecersizIstek("fisId", "Fiş seçilmelidir.");
        }
        long fisId = istek.fisId();
        FiyatlandirmaSonucu s = fiyatlandirma.fiyatlandir(fisId);

        FisFiyatiYaniti y = FisFiyatiYaniti.kaynak(s.fiyat());
        IslemOzeti ozet = new IslemOzeti(LocalDateTime.now(saat), "FisFiyati", "EKLENDI", fisId,
                List.of(
                        new AlanDegeri("FisFiyati.fisId", String.valueOf(fisId)),
                        new AlanDegeri("FisFiyati.fiyatTarihi", y.fiyatTarihi()),
                        new AlanDegeri("FisFiyati.kaliteSinifiKodu", y.kaliteSinifiKodu()),
                        new AlanDegeri("FisFiyati.net", y.net() + " kg"),
                        new AlanDegeri("FisFiyati.birimFiyat", y.birimFiyat() + " TL/kg"),
                        new AlanDegeri("FisFiyati.tutar", y.tutar() + " TL"),
                        new AlanDegeri("KantarFisi #" + fisId + ".durum", "KALITE_BELIRLENDI → FIYATLANDI")),
                List.of(
                        "Fiş var ve 'Kalite Belirlendi' durumunda (fiyat bir kez uygulanır)",
                        "Teslim (tartım) gününün fiyatı uygulanır, ödeme gününki değil (VARSAYIM, S7)",
                        "Fişin kalite sınıfının fiyatı (VARSAYIM, S6)",
                        "O gün fiyat yoksa önceki güne bakılmaz, hesap yapılmaz (Gİ-10)",
                        "Tutar = kesin net × birim fiyat, kuruşa bir kez yuvarlanır, yarım yukarı (Gİ-11, S9)",
                        "Fiş durumu yalnızca bir sonrakine ilerler (VARSAYIM, S24)"));
        gunluk.ekle(ozet);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new FiyatlandirmaYaniti(y, s.fis().durum().name(), ozet));
    }
}
