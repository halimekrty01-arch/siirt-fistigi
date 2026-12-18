package siirtfistik.cekirdek.isakislari;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import siirtfistik.cekirdek.kayitlar.ICalismaBirimi;
import siirtfistik.cekirdek.kayitlar.IFisFiyatiKayitlari;
import siirtfistik.cekirdek.kayitlar.IGunlukFiyatKayitlari;
import siirtfistik.cekirdek.kayitlar.IKaliteAnaliziKayitlari;
import siirtfistik.cekirdek.kayitlar.IKantarFisiKayitlari;
import siirtfistik.cekirdek.kurallar.FisDurumGecisi;
import siirtfistik.cekirdek.kurallar.FiyatBelirlemeKurali;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.FisDurumu;
import siirtfistik.cekirdek.model.FisFiyati;
import siirtfistik.cekirdek.model.GunlukFiyat;
import siirtfistik.cekirdek.model.KaliteAnalizi;
import siirtfistik.cekirdek.model.KantarFisi;

/**
 * "Fişi fiyatlandır" iş akışı (Gİ-10, Gİ-11; K16, K37).
 *
 * <p>Denetim sırası (ilk çiğnenen bildirilir, K22): fiş var mı → fiş "Kalite
 * Belirlendi" mi → {@link FiyatBelirlemeKurali} (o gün o sınıfın fiyatı var mı).
 * Tutar = kesin net × birim fiyat, kuruşa bir kez yuvarlanır
 * ({@code BirimFiyat.tutar}, Gİ-11). Sonra fiş fiyatı eklenir ve fiş
 * "Fiyatlandı"ya ilerler.
 *
 * <p>Fiyatlandırma kullanıcının fiş başına bilerek yaptığı iştir; fiyat
 * girilince kendiliğinden olmaz (K37). Her şey yazmadan ÖNCE hesaplanır;
 * kural ihlalinde hiçbir şey yazılmaz.
 */
public final class FisFiyatlandirma {

    private final IKantarFisiKayitlari fisler;
    private final IKaliteAnaliziKayitlari analizler;
    private final IGunlukFiyatKayitlari gunlukFiyatlar;
    private final IFisFiyatiKayitlari fisFiyatlari;
    private final Clock saat;
    private final ICalismaBirimi birim;

    /** @param birim fiş fiyatı ve fiş durumu tek işlemde yazılır (K43) */
    public FisFiyatlandirma(IKantarFisiKayitlari fisler, IKaliteAnaliziKayitlari analizler,
            IGunlukFiyatKayitlari gunlukFiyatlar, IFisFiyatiKayitlari fisFiyatlari, Clock saat, ICalismaBirimi birim) {
        this.fisler = Objects.requireNonNull(fisler, "fisler");
        this.analizler = Objects.requireNonNull(analizler, "analizler");
        this.gunlukFiyatlar = Objects.requireNonNull(gunlukFiyatlar, "gunlukFiyatlar");
        this.fisFiyatlari = Objects.requireNonNull(fisFiyatlari, "fisFiyatlari");
        this.saat = Objects.requireNonNull(saat, "saat");
        this.birim = Objects.requireNonNull(birim, "birim");
    }

    /**
     * Kaydetmeden fiş tutarını hesaplar (ekrandaki önizleme). Aynı denetimlerden geçer.
     *
     * @throws IsKuraliIhlali bir kural çiğnenirse
     */
    public FisFiyati onizle(long fisId) {
        return hesapla(fis(fisId), simdi());
    }

    /** @throws IsKuraliIhlali bir kural çiğnenirse; bu durumda hiçbir şey kaydedilmez */
    public FiyatlandirmaSonucu fiyatlandir(long fisId) {
        return birim.tekIslemde(() -> fiyatlandirIslemde(fisId));
    }

    private FiyatlandirmaSonucu fiyatlandirIslemde(long fisId) {
        KantarFisi fis = fis(fisId);
        LocalDateTime simdi = simdi();
        FisFiyati fiyat = hesapla(fis, simdi);
        KantarFisi ilerlemis = FisDurumGecisi.gecir(fis, FisDurumu.FIYATLANDI, simdi);

        fisFiyatlari.ekle(fiyat);
        fisler.guncelle(ilerlemis);
        return new FiyatlandirmaSonucu(fiyat, ilerlemis);
    }

    private FisFiyati hesapla(KantarFisi fis, LocalDateTime simdi) {
        if (fis.durum() != FisDurumu.KALITE_BELIRLENDI) {
            throw new IsKuraliIhlali(IsKuraliKodu.FIS_FIYAT_BEKLEMIYOR,
                    "Fiş #" + fis.id() + " fiyatlandırılamaz (durumu: " + fis.durum()
                            + "); önce kalitesi belirlenmeli, fiyat bir kez uygulanır.");
        }
        KaliteAnalizi analiz = analizler.fisinAnalizi(fis.id()).orElseThrow(() -> new IllegalStateException(
                "Fiş #" + fis.id() + " 'Kalite Belirlendi' ama analizi yok."));
        GunlukFiyat gunluk = FiyatBelirlemeKurali.sec(fis, analiz,
                gunlukFiyatlar.gununFiyatlari(FiyatBelirlemeKurali.fiyatGunu(fis)));
        return new FisFiyati(fis.id(), simdi, gunluk.tarih(), gunluk.kaliteSinifiKodu(), analiz.net(),
                gunluk.birimFiyat(), gunluk.birimFiyat().tutar(analiz.net()));
    }

    private KantarFisi fis(long fisId) {
        return fisler.bul(fisId).orElseThrow(() -> new IsKuraliIhlali(IsKuraliKodu.FIS_BULUNAMADI,
                "Kantar fişi #" + fisId + " yok."));
    }

    private LocalDateTime simdi() {
        return LocalDateTime.now(saat).truncatedTo(ChronoUnit.SECONDS);
    }
}
