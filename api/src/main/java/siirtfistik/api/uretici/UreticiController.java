package siirtfistik.api.uretici;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import siirtfistik.api.ortak.GecersizIstek;
import siirtfistik.api.ortak.IslemGunlugu;
import siirtfistik.api.ortak.IslemOzeti;
import siirtfistik.api.ortak.IslemOzeti.AlanDegeri;
import siirtfistik.api.ortak.KayitBulunamadi;
import siirtfistik.cekirdek.isakislari.UreticiKaydi;
import siirtfistik.cekirdek.isakislari.YeniUretici;
import siirtfistik.cekirdek.kayitlar.IUreticiKayitlari;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.KayitTuru;
import siirtfistik.cekirdek.model.Uretici;

/**
 * Üretici uç noktaları (Gİ-01, Gİ-03). İnce (K9, K29): isteği okur, cekirdek'i
 * çağırır, yanıtı ve işlem özetini kurar. Kural denetimi yok.
 *
 * <p>Arama ve filtreleme arayüzde, liste üzerinde yapılır: bir iş kuralı
 * değil, görüntüleme işi.
 */
@RestController
class UreticiController {

    private final IUreticiKayitlari kayitlar;
    private final UreticiKaydi ureticiKaydi;
    private final IslemGunlugu gunluk;
    private final Clock saat;

    UreticiController(IUreticiKayitlari kayitlar, UreticiKaydi ureticiKaydi, IslemGunlugu gunluk, Clock saat) {
        this.kayitlar = kayitlar;
        this.ureticiKaydi = ureticiKaydi;
        this.gunluk = gunluk;
        this.saat = saat;
    }

    @GetMapping("/api/ureticiler")
    List<UreticiYaniti> liste() {
        return kayitlar.hepsi().stream().map(UreticiYaniti::kaynak).toList();
    }

    @GetMapping("/api/ureticiler/{id}")
    UreticiYaniti detay(@PathVariable long id) {
        return kayitlar.bul(id).map(UreticiYaniti::kaynak).orElseThrow(
                () -> new KayitBulunamadi(IsKuraliKodu.URETICI_BULUNAMADI, "Üretici #" + id + " kayıtlı değil."));
    }

    /** Yanıt: eklenen üretici + işlem özeti. */
    record EklemeYaniti(UreticiYaniti uretici, IslemOzeti islem) {
    }

    @PostMapping("/api/ureticiler")
    ResponseEntity<EklemeYaniti> ekle(@RequestBody UreticiIstegi istek) {
        if (istek == null) {
            throw new GecersizIstek(null, "İstek gövdesi boş.");
        }
        Uretici u = ureticiKaydi.kaydet(new YeniUretici(
                istek.adSoyad(), istek.kimlikNo(), kayitTuru(istek.kayitTuru()),
                istek.telefon(), istek.koyBolge(), istek.iban()));

        UreticiYaniti yanit = UreticiYaniti.kaynak(u);
        IslemOzeti ozet = new IslemOzeti(LocalDateTime.now(saat), "Uretici", "EKLENDI", u.id(),
                alanlar(yanit), kurallar(u));
        gunluk.ekle(ozet);
        return ResponseEntity.status(HttpStatus.CREATED).body(new EklemeYaniti(yanit, ozet));
    }

    private static KayitTuru kayitTuru(String metin) {
        if (metin == null || metin.isBlank()) {
            throw new GecersizIstek("kayitTuru", "Kayıt türü seçilmelidir.");
        }
        try {
            return KayitTuru.valueOf(metin.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new GecersizIstek("kayitTuru", "Bilinmeyen kayıt türü: " + metin);
        }
    }

    private static List<AlanDegeri> alanlar(UreticiYaniti y) {
        List<AlanDegeri> liste = new ArrayList<>();
        liste.add(new AlanDegeri("id", String.valueOf(y.id())));
        liste.add(new AlanDegeri("adSoyad", y.adSoyad()));
        liste.add(new AlanDegeri("kimlikNo", y.kimlikTuru() + " " + y.kimlikNoMaskeli()));
        liste.add(new AlanDegeri("kayitTuru", y.kayitTuru()));
        liste.add(new AlanDegeri("telefon", y.telefon() == null ? "(boş)" : y.telefon()));
        liste.add(new AlanDegeri("koyBolge", y.koyBolge() == null ? "(boş)" : y.koyBolge()));
        liste.add(new AlanDegeri("iban", y.ibanMaskeli() == null ? "(boş)" : y.ibanMaskeli()));
        return liste;
    }

    private static List<String> kurallar(Uretici u) {
        List<String> liste = new ArrayList<>();
        liste.add("Ad-soyad boş değil");
        liste.add("TC".equals(u.kimlikNo().tur())
                ? "TC kimlik no: 11 hane ve kontrol haneleri doğru"
                : "Vergi no: 10 hane (kontrol hanesi denetlenmiyor — AÇIK)");
        liste.add("Kimlik no benzersiz (VARSAYIM, S3)");
        u.telefon().ifPresent(t -> liste.add("Telefon: 10 haneli cep numarası (VARSAYIM, S21)"));
        u.iban().ifPresent(i -> liste.add("IBAN: TR + 24 rakam, mod-97 kontrolü"));
        return liste;
    }
}
