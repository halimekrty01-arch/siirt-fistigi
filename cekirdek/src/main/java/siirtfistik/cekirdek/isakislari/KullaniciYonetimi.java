package siirtfistik.cekirdek.isakislari;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;
import siirtfistik.cekirdek.degerler.ParolaOzeti;
import siirtfistik.cekirdek.kayitlar.IKullaniciKayitlari;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.Kullanici;
import siirtfistik.cekirdek.model.Rol;

/**
 * Kullanıcı ekleme, güncelleme (ad-soyad, rol, aktiflik), parola sıfırlama ve
 * kişinin kendi parolasını değiştirmesi (K55, GİO-09). Kimin yapabileceği
 * burada değil, {@code YetkiKurali}'ndadır ({@code KULLANICI_YONETIMI}).
 *
 * <p>Kurallar — VARSAYIM (DOĞRULANMALI), S22:
 * <ul>
 *   <li>kullanıcı adı 3–32 karakter; küçük harf, rakam, nokta, alt çizgi,
 *       tire; harf ya da rakamla başlar; büyük/küçük harf farkı yok;</li>
 *   <li>yeni parola en az {@value #PAROLA_EN_AZ} karakter ve kullanıcı adıyla
 *       aynı değil (örnek hesapların kısa parolaları bu kurala tabi değil:
 *       onlar TASLAK VERİ);</li>
 *   <li>kullanıcı silinmez, pasifleştirilir; ad değiştirilemez;</li>
 *   <li>son aktif yöneticinin rolü değiştirilemez, kendisi pasifleştirilemez.</li>
 * </ul>
 * İlk çiğnenen kural bildirilir (K22).
 */
public final class KullaniciYonetimi {

    /** Yeni parolanın en az uzunluğu. */
    public static final int PAROLA_EN_AZ = 8;

    private static final Pattern KULLANICI_ADI = Pattern.compile("[a-z0-9][a-z0-9._-]{2,31}");

    /** Yeni kullanıcı isteği (parola düz metin; yalnızca özeti saklanır). */
    public record YeniKullanici(String kullaniciAdi, String adSoyad, Rol rol, String parola) {
    }

    /** Güncelleme sonucu: değişiklik özeti için eski ve yeni hâl. */
    public record Degisiklik(Kullanici eski, Kullanici yeni) {
    }

    private final IKullaniciKayitlari kayitlar;
    private final SecureRandom rastgele;

    public KullaniciYonetimi(IKullaniciKayitlari kayitlar, SecureRandom rastgele) {
        this.kayitlar = Objects.requireNonNull(kayitlar, "kayitlar");
        this.rastgele = Objects.requireNonNull(rastgele, "rastgele");
    }

    public Kullanici ekle(YeniKullanici istek) {
        String ad = adiDuzelt(istek.kullaniciAdi());
        if (!KULLANICI_ADI.matcher(ad).matches()) {
            throw new IsKuraliIhlali(IsKuraliKodu.KULLANICI_ADI_GECERSIZ,
                    "Kullanıcı adı 3–32 karakter olmalı; yalnızca harf, rakam, nokta, alt çizgi ve tire (harf ya da rakamla başlar).");
        }
        if (kayitlar.bul(ad).isPresent()) {
            throw new IsKuraliIhlali(IsKuraliKodu.KULLANICI_ADI_ZATEN_KAYITLI, "'" + ad + "' kullanıcı adı zaten kayıtlı.");
        }
        String adSoyad = adSoyadDenetle(istek.adSoyad());
        Objects.requireNonNull(istek.rol(), "rol");
        parolaDenetle(ad, istek.parola());
        Kullanici k = new Kullanici(ad, adSoyad, istek.rol(), ParolaOzeti.olustur(istek.parola(), rastgele), true);
        kayitlar.ekle(k);
        return k;
    }

    /** Ad-soyad, rol ve aktiflik değişir; kullanıcı adı ve parola değişmez. */
    public Degisiklik guncelle(String kullaniciAdi, String adSoyad, Rol rol, boolean aktif) {
        Kullanici eski = getir(kullaniciAdi);
        String yeniAd = adSoyadDenetle(adSoyad);
        Objects.requireNonNull(rol, "rol");
        boolean yoneticilikBitiyor = eski.rol() == Rol.YONETICI && eski.aktif() && (rol != Rol.YONETICI || !aktif);
        if (yoneticilikBitiyor && aktifYoneticiSayisi() == 1) {
            throw new IsKuraliIhlali(IsKuraliKodu.SON_YONETICI,
                    "'" + eski.kullaniciAdi() + "' son aktif yönetici: rolü değiştirilemez, pasifleştirilemez. Önce başka bir yönetici ekleyin.");
        }
        Kullanici yeni = new Kullanici(eski.kullaniciAdi(), yeniAd, rol, eski.parola(), aktif);
        kayitlar.guncelle(yeni);
        return new Degisiklik(eski, yeni);
    }

    /** Yöneticinin parola sıfırlaması: eski parola sorulmaz. */
    public Kullanici parolaBelirle(String kullaniciAdi, String yeniParola) {
        Kullanici k = getir(kullaniciAdi);
        parolaDenetle(k.kullaniciAdi(), yeniParola);
        Kullanici yeni = k.parolaIle(ParolaOzeti.olustur(yeniParola, rastgele));
        kayitlar.guncelle(yeni);
        return yeni;
    }

    /** Kişinin kendi parolasını değiştirmesi: önce mevcut parola doğrulanır. */
    public Kullanici parolaDegistir(String kullaniciAdi, String eskiParola, String yeniParola) {
        Kullanici k = getir(kullaniciAdi);
        if (eskiParola == null || !k.parola().dogrula(eskiParola)) {
            throw new IsKuraliIhlali(IsKuraliKodu.PAROLA_YANLIS, "Mevcut parola yanlış.");
        }
        return parolaBelirle(kullaniciAdi, yeniParola);
    }

    private Kullanici getir(String kullaniciAdi) {
        String ad = adiDuzelt(kullaniciAdi);
        return kayitlar.bul(ad).orElseThrow(() ->
                new IsKuraliIhlali(IsKuraliKodu.KULLANICI_BULUNAMADI, "'" + ad + "' adlı kullanıcı yok."));
    }

    private long aktifYoneticiSayisi() {
        return kayitlar.hepsi().stream().filter(k -> k.aktif() && k.rol() == Rol.YONETICI).count();
    }

    private static String adiDuzelt(String ad) {
        return ad == null ? "" : ad.strip().toLowerCase(Locale.ROOT);
    }

    private static String adSoyadDenetle(String adSoyad) {
        if (adSoyad == null || adSoyad.isBlank()) {
            throw new IsKuraliIhlali(IsKuraliKodu.AD_SOYAD_BOS, "Ad soyad boş olamaz.");
        }
        return adSoyad.strip();
    }

    private static void parolaDenetle(String kullaniciAdi, String parola) {
        if (parola == null || parola.length() < PAROLA_EN_AZ || parola.strip().equalsIgnoreCase(kullaniciAdi)) {
            throw new IsKuraliIhlali(IsKuraliKodu.PAROLA_ZAYIF,
                    "Parola en az " + PAROLA_EN_AZ + " karakter olmalı ve kullanıcı adıyla aynı olmamalı.");
        }
    }
}
