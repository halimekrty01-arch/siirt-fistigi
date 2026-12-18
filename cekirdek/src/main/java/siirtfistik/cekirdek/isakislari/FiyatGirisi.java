package siirtfistik.cekirdek.isakislari;

import java.util.Objects;
import siirtfistik.cekirdek.kayitlar.IGunlukFiyatKayitlari;
import siirtfistik.cekirdek.kayitlar.IKaliteSinifiKayitlari;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.GunlukFiyat;

/**
 * "Günlük fiyat gir" iş akışı (Gİ-09; K37).
 *
 * <p>Denetim sırası: sınıf var ve aktif mi → o gün o sınıf için fiyat zaten
 * var mı. İkinci fiyat reddedilir: günde tek fiyat — VARSAYIM (DOĞRULANMALI)
 * S16; girilen fiyatın düzeltilmesi AÇIK (S26). Geçmiş ya da gelecek güne
 * fiyat girmek şimdilik serbest (S26).
 */
public final class FiyatGirisi {

    private final IKaliteSinifiKayitlari siniflar;
    private final IGunlukFiyatKayitlari fiyatlar;

    public FiyatGirisi(IKaliteSinifiKayitlari siniflar, IGunlukFiyatKayitlari fiyatlar) {
        this.siniflar = Objects.requireNonNull(siniflar, "siniflar");
        this.fiyatlar = Objects.requireNonNull(fiyatlar, "fiyatlar");
    }

    /** @throws IsKuraliIhlali bir kural çiğnenirse; bu durumda hiçbir şey kaydedilmez */
    public GunlukFiyat gir(YeniGunlukFiyat girdi) {
        Objects.requireNonNull(girdi, "girdi");
        String kod = girdi.kaliteSinifiKodu() == null ? "" : girdi.kaliteSinifiKodu().strip();
        if (siniflar.bul(kod).filter(s -> s.aktif()).isEmpty()) {
            throw new IsKuraliIhlali(IsKuraliKodu.KALITE_SINIFI_BULUNAMADI,
                    "Kalite sınıfı '" + kod + "' parametrelerde yok ya da kullanımdan kaldırılmış.");
        }
        if (fiyatlar.bul(girdi.tarih(), kod).isPresent()) {
            throw new IsKuraliIhlali(IsKuraliKodu.FIYAT_ZATEN_GIRILMIS,
                    girdi.tarih() + " günü '" + kod + "' sınıfının fiyatı zaten girilmiş; günde tek fiyat.");
        }
        GunlukFiyat fiyat = new GunlukFiyat(girdi.tarih(), kod, girdi.birimFiyat());
        fiyatlar.ekle(fiyat);
        return fiyat;
    }
}
