package siirtfistik.api.oturum;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import siirtfistik.api.ortak.GecersizIstek;
import siirtfistik.api.ortak.IslemGunlugu;
import siirtfistik.api.ortak.IslemOzeti;
import siirtfistik.cekirdek.isakislari.KullaniciYonetimi;
import java.time.Clock;
import java.time.LocalDateTime;
import siirtfistik.cekirdek.isakislari.OturumAcma;
import siirtfistik.cekirdek.kayitlar.IKullaniciKayitlari;
import siirtfistik.cekirdek.kurallar.YetkiKurali;
import siirtfistik.cekirdek.kurallar.YetkiliIslem;
import siirtfistik.cekirdek.model.Kullanici;
import siirtfistik.cekirdek.model.Rol;

/**
 * Giriş, çıkış ve "ben kimim?" (K54). İnce (K9): parolayı cekirdek
 * ({@link OturumAcma}) denetler, yetkileri {@link YetkiKurali} verir; burada
 * yalnızca çerez ve yanıt biçimi var.
 *
 * <p>Oturum anahtarı {@code HttpOnly}, {@code SameSite=Strict} bir çerezdedir:
 * sayfadaki betikler okuyamaz, başka sitelerden gelen istekle gönderilmez.
 */
@RestController
class OturumController {

    record OturumIstegi(String kullaniciAdi, String parola) {
    }

    record KullaniciYaniti(String kullaniciAdi, String adSoyad, String rol, String rolAdi) {
        static KullaniciYaniti kaynak(Kullanici k) {
            return new KullaniciYaniti(k.kullaniciAdi(), k.adSoyad(), k.rol().name(), k.rol().ad());
        }
    }

    record IslemYetkisi(String kod, String ad, List<String> roller) {
    }

    /**
     * @param kullanici  giriş yapmış kullanıcı; yoksa null
     * @param yetkiler   kullanıcının yapabileceği kayıt işlemleri (kodlar)
     * @param islemler   bütün kayıt işlemleri ve yapabilen roller (YetkiKurali tablosu)
     * @param denetim    API yetkiyi denetliyor mu (siirtfistik.yetki-denetimi)
     */
    record OturumYaniti(KullaniciYaniti kullanici, List<String> yetkiler, List<IslemYetkisi> islemler, boolean denetim) {
    }

    private final OturumAcma oturumAcma;
    private final Oturumlar oturumlar;
    private final YetkiDenetimi denetim;
    private final IKullaniciKayitlari kullanicilar;
    private final GirisDenemeleri denemeler;
    private final KullaniciYonetimi yonetim;
    private final IslemGunlugu gunluk;
    private final Clock saat;

    OturumController(OturumAcma oturumAcma, Oturumlar oturumlar, YetkiDenetimi denetim, IKullaniciKayitlari kullanicilar,
            GirisDenemeleri denemeler, KullaniciYonetimi yonetim, IslemGunlugu gunluk, Clock saat) {
        this.oturumAcma = oturumAcma;
        this.oturumlar = oturumlar;
        this.denetim = denetim;
        this.kullanicilar = kullanicilar;
        this.denemeler = denemeler;
        this.yonetim = yonetim;
        this.gunluk = gunluk;
        this.saat = saat;
    }

    record ParolaDegisikligi(String eskiParola, String parola) {
    }

    /**
     * Giriş yapan kişi kendi parolasını değiştirir (K55). Ayardan bağımsız
     * oturum ister. Kişinin öteki oturumları (başka tarayıcılar) kapanır; bu
     * oturum açık kalır. Parola işlem özetine yazılmaz.
     */
    @PostMapping("/api/oturum/parola")
    IslemYaniti parolaDegistir(@RequestBody ParolaDegisikligi istek, HttpServletRequest http) {
        Kullanici k = denetim.kullanici(http);
        if (k == null) {
            throw OturumHatasi.oturumGerekli();
        }
        yonetim.parolaDegistir(k.kullaniciAdi(), istek.eskiParola(), istek.parola());
        oturumlar.kapatHepsi(k.kullaniciAdi(), YetkiDenetimi.anahtar(http));
        IslemOzeti ozet = new IslemOzeti(LocalDateTime.now(saat), "Kullanici", "PAROLA_DEGISTI", 0,
                List.of(new IslemOzeti.AlanDegeri("kullaniciAdi", k.kullaniciAdi()),
                        new IslemOzeti.AlanDegeri("parola", "değiştirildi (değeri kaydedilmez)")),
                List.of("Mevcut parola doğrulandı", "Yeni parola en az " + KullaniciYonetimi.PAROLA_EN_AZ
                        + " karakter ve kullanıcı adından farklı", "Diğer oturumlar kapatıldı"));
        gunluk.ekle(ozet);
        return new IslemYaniti(ozet);
    }

    record IslemYaniti(IslemOzeti islem) {
    }

    private OturumYaniti yanit(Kullanici k) {
        List<IslemYetkisi> islemler = Arrays.stream(YetkiliIslem.values())
                .map(i -> new IslemYetkisi(i.name(), i.ad(), YetkiKurali.yapabilenRoller(i).stream().map(Rol::ad).toList()))
                .toList();
        List<String> yetkiler = k == null ? List.of() : YetkiKurali.izinliIslemler(k.rol()).stream().map(Enum::name).toList();
        return new OturumYaniti(k == null ? null : KullaniciYaniti.kaynak(k), yetkiler, islemler, denetim.acikMi());
    }

    @GetMapping("/api/oturum")
    OturumYaniti ben(HttpServletRequest istek) {
        return yanit(denetim.kullanici(istek));
    }

    @PostMapping("/api/oturum")
    ResponseEntity<OturumYaniti> giris(@RequestBody OturumIstegi istek) {
        if (istek.kullaniciAdi() == null || istek.kullaniciAdi().isBlank()) {
            throw new GecersizIstek("kullaniciAdi", "Kullanıcı adı girilmelidir.");
        }
        if (istek.parola() == null || istek.parola().isEmpty()) {
            throw new GecersizIstek("parola", "Parola girilmelidir.");
        }
        denemeler.denetle(istek.kullaniciAdi());
        Kullanici k = oturumAcma.dogrula(istek.kullaniciAdi(), istek.parola()).orElse(null);
        if (k == null) {
            denemeler.basarisiz(istek.kullaniciAdi());
            throw OturumHatasi.girisBasarisiz();
        }
        denemeler.basarili(istek.kullaniciAdi());
        String anahtar = oturumlar.ac(k.kullaniciAdi());
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cerez(anahtar, Oturumlar.OMUR.toSeconds()).toString())
                .body(yanit(k));
    }

    @DeleteMapping("/api/oturum")
    ResponseEntity<OturumYaniti> cikis(HttpServletRequest istek) {
        oturumlar.kapat(YetkiDenetimi.anahtar(istek));
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cerez("", 0).toString()).body(yanit(null));
    }

    /**
     * Giriş ekranındaki örnek hesaplar: parolası kullanıcı adıyla aynı olan
     * (TASLAK VERİ), aktif hesaplar. Parola yanıtta yoktur. Parolası
     * değiştirilen örnek hesap listeden çıkar.
     */
    @GetMapping("/api/oturum/ornek-hesaplar")
    List<KullaniciYaniti> ornekHesaplar() {
        return kullanicilar.hepsi().stream().filter(Kullanici::aktif).filter(k -> k.parola().dogrula(k.kullaniciAdi()))
                .map(KullaniciYaniti::kaynak).toList();
    }

    private static ResponseCookie cerez(String deger, long saniye) {
        return ResponseCookie.from(YetkiDenetimi.CEREZ, deger).httpOnly(true).sameSite("Strict").path("/")
                .maxAge(saniye).build();
    }
}
