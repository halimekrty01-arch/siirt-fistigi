package siirtfistik.cekirdek.isakislari;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.hesaplayicilar.NetAgirlikHesaplayici;
import siirtfistik.cekirdek.kayitlar.IKantarFisiKayitlari;
import siirtfistik.cekirdek.kayitlar.IUreticiKayitlari;
import siirtfistik.cekirdek.kurallar.FisDurumGecisi;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.DurumKaydi;
import siirtfistik.cekirdek.model.FisDurumu;
import siirtfistik.cekirdek.model.KantarFisi;

/**
 * "Kantarda tart" iş akışı (Gİ-04, Gİ-06, Gİ-22; K35).
 *
 * <p>Denetim sırası: üretici kayıtlı mı → brüt/dara kuralları
 * ({@link NetAgirlikHesaplayici#tartimNeti}). Bir kural çiğnenirse fiş
 * kaydedilmez (Gİ-22).
 *
 * <p>VARSAYIM (DOĞRULANMALI):
 * <ul>
 *   <li>S15: aynı üreticinin aynı gün birden fazla tartımı serbesttir; her biri ayrı fiştir.</li>
 *   <li>S16: tartım zamanı enjekte edilen saatten alınır, elle girilmez; saniyeye kırpılır.</li>
 *   <li>S24: fiş kaydedilince "Tartıldı" olur ve aynı anda "Kalite Bekliyor"a geçer.</li>
 * </ul>
 */
public final class KantarTartimi {

    private final IKantarFisiKayitlari fisler;
    private final IUreticiKayitlari ureticiler;
    private final Clock saat;

    public KantarTartimi(IKantarFisiKayitlari fisler, IUreticiKayitlari ureticiler, Clock saat) {
        this.fisler = Objects.requireNonNull(fisler, "fisler");
        this.ureticiler = Objects.requireNonNull(ureticiler, "ureticiler");
        this.saat = Objects.requireNonNull(saat, "saat");
    }

    /**
     * Fişi oluşturur ve kaydeder.
     *
     * @throws IsKuraliIhlali üretici yoksa ya da brüt/dara kuralı çiğnenirse; hiçbir şey kaydedilmez
     */
    public TartimSonucu tart(YeniTartim girdi) {
        Objects.requireNonNull(girdi, "girdi");
        if (ureticiler.bul(girdi.ureticiId()).isEmpty()) {
            throw new IsKuraliIhlali(IsKuraliKodu.URETICI_BULUNAMADI,
                    "Üretici #" + girdi.ureticiId() + " kayıtlı değil.");
        }
        Agirlik tartimNeti = NetAgirlikHesaplayici.tartimNeti(girdi.brut(), girdi.dara());

        LocalDateTime simdi = LocalDateTime.now(saat).truncatedTo(ChronoUnit.SECONDS);
        int oncekiSayi = ayniGunTartimSayisi(girdi.ureticiId(), simdi.toLocalDate());
        Optional<String> plaka = girdi.plakaVeyaPartiNo() == null || girdi.plakaVeyaPartiNo().isBlank()
                ? Optional.empty()
                : Optional.of(girdi.plakaVeyaPartiNo().strip());

        KantarFisi tartildi = new KantarFisi(fisler.yeniId(), girdi.ureticiId(), simdi, plaka,
                girdi.brut(), girdi.dara(), tartimNeti, List.of(new DurumKaydi(FisDurumu.TARTILDI, simdi)));
        KantarFisi fis = FisDurumGecisi.gecir(tartildi, FisDurumu.KALITE_BEKLIYOR, simdi);
        fisler.ekle(fis);
        return new TartimSonucu(fis, oncekiSayi);
    }

    /** Bugün (saate göre) bu üreticinin kaç tartımı var; önizleme ve uyarı için. */
    public int bugunkuTartimSayisi(long ureticiId) {
        return ayniGunTartimSayisi(ureticiId, LocalDate.now(saat));
    }

    private int ayniGunTartimSayisi(long ureticiId, LocalDate gun) {
        return (int) fisler.ureticininFisleri(ureticiId).stream()
                .filter(f -> f.tartimZamani().toLocalDate().equals(gun))
                .count();
    }
}
