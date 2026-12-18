package siirtfistik.cekirdek.isakislari;

import java.util.Objects;
import java.util.Optional;
import siirtfistik.cekirdek.degerler.Iban;
import siirtfistik.cekirdek.degerler.KimlikNo;
import siirtfistik.cekirdek.degerler.Telefon;
import siirtfistik.cekirdek.kayitlar.IUreticiKayitlari;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.Uretici;

/**
 * Üretici kaydetme (Gİ-01) ve güncelleme (Gİ-02, K47) iş akışı (K12).
 * Formdaki metinleri değer tiplerine çevirir, kuralları denetler, kaydı yazar.
 *
 * <p>Denetim sırası: ad-soyad → kimlik no → telefon → IBAN → benzersizlik.
 * İlk çiğnenen kural bildirilir (K22).
 */
public final class UreticiKaydi {

    private final IUreticiKayitlari kayitlar;

    public UreticiKaydi(IUreticiKayitlari kayitlar) {
        this.kayitlar = Objects.requireNonNull(kayitlar, "kayitlar");
    }

    /**
     * @return eklenen üretici (sistemin verdiği id ile)
     * @throws IsKuraliIhlali bir kural çiğnenirse; bu durumda hiçbir şey eklenmez
     */
    public Uretici kaydet(YeniUretici yeni) {
        Objects.requireNonNull(yeni, "yeni");
        String adSoyad = bosIse(yeni.adSoyad()).orElseThrow(() -> new IsKuraliIhlali(
                IsKuraliKodu.AD_SOYAD_BOS, "Ad-soyad / ünvan boş olamaz."));
        KimlikNo kimlik = KimlikNo.ayristir(yeni.kimlikNo());
        Optional<Telefon> telefon = bosIse(yeni.telefon()).map(Telefon::ayristir);
        Optional<Iban> iban = bosIse(yeni.iban()).map(Iban::ayristir);
        Optional<String> koyBolge = bosIse(yeni.koyBolge());

        if (kayitlar.kimlikNoIleBul(kimlik).isPresent()) {
            throw new IsKuraliIhlali(IsKuraliKodu.KIMLIK_NO_ZATEN_KAYITLI,
                    "Bu kimlik numarasıyla (" + kimlik.maskeli() + ") kayıtlı bir üretici zaten var.");
        }

        Uretici uretici = new Uretici(kayitlar.yeniId(), adSoyad, kimlik, yeni.kayitTuru(), telefon, koyBolge, iban);
        kayitlar.ekle(uretici);
        return uretici;
    }

    /**
     * Üreticinin bilgilerini değiştirir (Gİ-02). Yeni kayıttaki denetimlerin
     * aynısından geçer. Kimlik no ve numara değişmez (VARSAYIM, S3). Geçmiş
     * fişler ve ödemeler üreticiyi numarasıyla gösterdiği için onlarda saklanan
     * bir değer değişmez.
     *
     * @throws IsKuraliIhlali üretici yoksa ya da bir kural çiğnenirse; bu durumda hiçbir şey yazılmaz
     */
    public UreticiGuncellemesi guncelle(long id, UreticiDegisikligi degisiklik) {
        Objects.requireNonNull(degisiklik, "degisiklik");
        Uretici eski = kayitlar.bul(id).orElseThrow(() -> new IsKuraliIhlali(
                IsKuraliKodu.URETICI_BULUNAMADI, "Üretici #" + id + " kayıtlı değil."));
        String adSoyad = bosIse(degisiklik.adSoyad()).orElseThrow(() -> new IsKuraliIhlali(
                IsKuraliKodu.AD_SOYAD_BOS, "Ad-soyad / ünvan boş olamaz."));
        Optional<Telefon> telefon = bosIse(degisiklik.telefon()).map(Telefon::ayristir);
        Optional<Iban> iban = degisiklik.ibanDegisir() ? bosIse(degisiklik.iban()).map(Iban::ayristir) : eski.iban();
        Optional<String> koyBolge = bosIse(degisiklik.koyBolge());

        Uretici yeni = new Uretici(eski.id(), adSoyad, eski.kimlikNo(), degisiklik.kayitTuru(), telefon, koyBolge, iban);
        kayitlar.guncelle(yeni);
        return new UreticiGuncellemesi(eski, yeni);
    }

    /** Boş ya da yalnızca boşluk olan metni "girilmedi" sayar; diğerini kırparak döner. */
    private static Optional<String> bosIse(String metin) {
        return metin == null || metin.isBlank() ? Optional.empty() : Optional.of(metin.strip());
    }
}
