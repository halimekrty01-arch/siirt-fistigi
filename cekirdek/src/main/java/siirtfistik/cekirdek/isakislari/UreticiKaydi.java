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
 * "Yeni üretici kaydet" iş akışı (Gİ-01, K12). Formdaki metinleri değer
 * tiplerine çevirir, kuralları denetler, kaydı ekler.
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

    /** Boş ya da yalnızca boşluk olan metni "girilmedi" sayar; diğerini kırparak döner. */
    private static Optional<String> bosIse(String metin) {
        return metin == null || metin.isBlank() ? Optional.empty() : Optional.of(metin.strip());
    }
}
