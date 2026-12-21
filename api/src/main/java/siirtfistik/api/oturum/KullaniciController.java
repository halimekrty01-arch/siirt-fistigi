package siirtfistik.api.oturum;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import siirtfistik.api.ortak.GecersizIstek;
import siirtfistik.api.ortak.IslemGunlugu;
import siirtfistik.api.ortak.IslemOzeti;
import siirtfistik.api.ortak.IslemOzeti.AlanDegeri;
import siirtfistik.api.ortak.KayitBulunamadi;
import siirtfistik.cekirdek.isakislari.KullaniciYonetimi;
import siirtfistik.cekirdek.isakislari.KullaniciYonetimi.YeniKullanici;
import siirtfistik.cekirdek.kayitlar.IKullaniciKayitlari;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.kurallar.YetkiliIslem;
import siirtfistik.cekirdek.model.Kullanici;
import siirtfistik.cekirdek.model.Rol;

/**
 * Kullanıcı yönetimi (K55): listeleme, ekleme, ad-soyad/rol/aktiflik
 * güncelleme, parola sıfırlama. Hepsi {@code KULLANICI_YONETIMI} ister
 * (yalnız Yönetici, VARSAYIM S22) ve ayar kapalıyken de denetlenir
 * ({@code herZaman}). İnce (K9): kurallar {@link KullaniciYonetimi}'nde.
 * Parola hiçbir yanıtta ve işlem özetinde yer almaz.
 *
 * <p>Kullanıcıların sayı kimliği yoktur: işlem özetinde {@code kayitId = 0},
 * kim olduğu {@code alanlar}'daki {@code kullaniciAdi}'ndadır.
 */
@RestController
class KullaniciController {

    record KullaniciBilgisi(String kullaniciAdi, String adSoyad, String rol, String rolAdi, boolean aktif) {
        static KullaniciBilgisi kaynak(Kullanici k) {
            return new KullaniciBilgisi(k.kullaniciAdi(), k.adSoyad(), k.rol().name(), k.rol().ad(), k.aktif());
        }
    }

    record YeniKullaniciIstegi(String kullaniciAdi, String adSoyad, String rol, String parola) {
    }

    record GuncellemeIstegi(String adSoyad, String rol, Boolean aktif) {
    }

    record ParolaIstegi(String parola) {
    }

    record KullaniciIslemi(KullaniciBilgisi kullanici, IslemOzeti islem) {
    }

    private static final List<String> EKLEME_KURALLARI = List.of(
            "Kullanıcı adı 3–32 karakter: harf, rakam, . _ - (küçük harfe çevrilir)",
            "Kullanıcı adı benzersiz",
            "Ad soyad boş değil",
            "Parola en az " + KullaniciYonetimi.PAROLA_EN_AZ + " karakter ve kullanıcı adından farklı; yalnız özeti saklanır");

    private final KullaniciYonetimi yonetim;
    private final IKullaniciKayitlari kullanicilar;
    private final Oturumlar oturumlar;
    private final IslemGunlugu gunluk;
    private final Clock saat;

    KullaniciController(KullaniciYonetimi yonetim, IKullaniciKayitlari kullanicilar, Oturumlar oturumlar,
            IslemGunlugu gunluk, Clock saat) {
        this.yonetim = yonetim;
        this.kullanicilar = kullanicilar;
        this.oturumlar = oturumlar;
        this.gunluk = gunluk;
        this.saat = saat;
    }

    @Yetki(value = YetkiliIslem.KULLANICI_YONETIMI, herZaman = true)
    @GetMapping("/api/kullanicilar")
    List<KullaniciBilgisi> liste() {
        return kullanicilar.hepsi().stream().map(KullaniciBilgisi::kaynak).toList();
    }

    @Yetki(value = YetkiliIslem.KULLANICI_YONETIMI, herZaman = true)
    @PostMapping("/api/kullanicilar")
    @ResponseStatus(HttpStatus.CREATED)
    KullaniciIslemi ekle(@RequestBody YeniKullaniciIstegi istek) {
        Kullanici k = yonetim.ekle(new YeniKullanici(istek.kullaniciAdi(), istek.adSoyad(), rol(istek.rol()), istek.parola()));
        IslemOzeti ozet = ozet("EKLENDI", List.of(
                new AlanDegeri("kullaniciAdi", k.kullaniciAdi()),
                new AlanDegeri("adSoyad", k.adSoyad()),
                new AlanDegeri("rol", k.rol().ad()),
                new AlanDegeri("aktif", "evet"),
                new AlanDegeri("parola", "özet olarak saklandı")), EKLEME_KURALLARI);
        return new KullaniciIslemi(KullaniciBilgisi.kaynak(k), ozet);
    }

    @Yetki(value = YetkiliIslem.KULLANICI_YONETIMI, herZaman = true)
    @PutMapping("/api/kullanicilar/{kullaniciAdi}")
    KullaniciIslemi guncelle(@PathVariable String kullaniciAdi, @RequestBody GuncellemeIstegi istek) {
        varMi(kullaniciAdi);
        if (istek.aktif() == null) {
            throw new GecersizIstek("aktif", "aktif (true/false) gönderilmelidir.");
        }
        KullaniciYonetimi.Degisiklik d = yonetim.guncelle(kullaniciAdi, istek.adSoyad(), rol(istek.rol()), istek.aktif());
        List<AlanDegeri> alanlar = new ArrayList<>();
        alanlar.add(new AlanDegeri("kullaniciAdi", d.yeni().kullaniciAdi()));
        if (!d.eski().adSoyad().equals(d.yeni().adSoyad())) {
            alanlar.add(new AlanDegeri("adSoyad", d.eski().adSoyad() + " → " + d.yeni().adSoyad()));
        }
        if (d.eski().rol() != d.yeni().rol()) {
            alanlar.add(new AlanDegeri("rol", d.eski().rol().ad() + " → " + d.yeni().rol().ad()));
        }
        if (d.eski().aktif() != d.yeni().aktif()) {
            alanlar.add(new AlanDegeri("aktif", evetHayir(d.eski().aktif()) + " → " + evetHayir(d.yeni().aktif())));
        }
        if (!d.yeni().aktif()) {
            oturumlar.kapatHepsi(d.yeni().kullaniciAdi(), null);
        }
        IslemOzeti ozet = ozet("GUNCELLENDI", alanlar, List.of(
                "Kullanıcı adı ve parola bu işlemle değişmez",
                "Kullanıcı silinmez; pasif kullanıcı giriş yapamaz, açık oturumu kapanır",
                "Son aktif yöneticinin rolü değişmez, pasifleşmez"));
        return new KullaniciIslemi(KullaniciBilgisi.kaynak(d.yeni()), ozet);
    }

    @Yetki(value = YetkiliIslem.KULLANICI_YONETIMI, herZaman = true)
    @PostMapping("/api/kullanicilar/{kullaniciAdi}/parola")
    KullaniciIslemi parolaSifirla(@PathVariable String kullaniciAdi, @RequestBody ParolaIstegi istek) {
        varMi(kullaniciAdi);
        Kullanici k = yonetim.parolaBelirle(kullaniciAdi, istek.parola());
        oturumlar.kapatHepsi(k.kullaniciAdi(), null);
        IslemOzeti ozet = ozet("PAROLA_SIFIRLANDI", List.of(
                new AlanDegeri("kullaniciAdi", k.kullaniciAdi()),
                new AlanDegeri("parola", "sıfırlandı (değeri kaydedilmez)")), List.of(
                "Parola en az " + KullaniciYonetimi.PAROLA_EN_AZ + " karakter ve kullanıcı adından farklı",
                "Kullanıcının açık oturumları kapatıldı"));
        return new KullaniciIslemi(KullaniciBilgisi.kaynak(k), ozet);
    }

    private void varMi(String kullaniciAdi) {
        String ad = kullaniciAdi.strip().toLowerCase(Locale.ROOT);
        if (kullanicilar.bul(ad).isEmpty()) {
            throw new KayitBulunamadi(IsKuraliKodu.KULLANICI_BULUNAMADI, "'" + ad + "' adlı kullanıcı yok.");
        }
    }

    private IslemOzeti ozet(String islem, List<AlanDegeri> alanlar, List<String> kurallar) {
        IslemOzeti o = new IslemOzeti(LocalDateTime.now(saat), "Kullanici", islem, 0, alanlar, kurallar);
        gunluk.ekle(o);
        return o;
    }

    private static String evetHayir(boolean b) {
        return b ? "evet" : "hayır";
    }

    private static Rol rol(String metin) {
        if (metin == null || metin.isBlank()) {
            throw new GecersizIstek("rol", "Rol seçilmelidir.");
        }
        try {
            return Rol.valueOf(metin.strip());
        } catch (IllegalArgumentException e) {
            throw new GecersizIstek("rol", "Bilinmeyen rol: " + metin.strip() + ".");
        }
    }
}
