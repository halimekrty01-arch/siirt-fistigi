package siirtfistik.cekirdek.kurallar;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import siirtfistik.cekirdek.model.GunlukFiyat;
import siirtfistik.cekirdek.model.KaliteAnalizi;
import siirtfistik.cekirdek.model.KantarFisi;

/**
 * Bir fişe HANGİ günlük fiyatın uygulanacağı (Gİ-10; K37). Saf kural: G/Ç yok,
 * fiyat listesini çağıran verir (K12).
 *
 * <p>Fiyat seçimiyle ilgili iki VARSAYIM (DOĞRULANMALI) kodda yalnızca burada:
 * <ul>
 *   <li>S7 — fişin <b>teslim (tartım) günündeki</b> fiyat uygulanır, ödeme
 *       gününki değil ({@link #fiyatGunu});</li>
 *   <li>S6 — fiyat kalite sınıfına bağlıdır: tarih + sınıf → fiyat
 *       ({@link #sec}). "Baz fiyat × sınıf çarpanı" seçilirse değişecek yer burası.</li>
 * </ul>
 * O gün o sınıf için fiyat yoksa önceki günün fiyatına <b>bakılmaz</b>; hesap
 * yapılmaz (Gİ-10).
 */
public final class FiyatBelirlemeKurali {

    private FiyatBelirlemeKurali() {
    }

    /** Fişe fiyatı uygulanacak gün: teslim (tartım) günü — VARSAYIM S7. */
    public static LocalDate fiyatGunu(KantarFisi fis) {
        Objects.requireNonNull(fis, "fis");
        return fis.tartimZamani().toLocalDate();
    }

    /**
     * Verilen fiyatlar arasından fişe uygulanacak olanı seçer.
     *
     * @param fiyatlar en azından {@link #fiyatGunu} gününün fiyatları
     * @throws IsKuraliIhlali {@link IsKuraliKodu#FIYAT_BULUNAMADI} — o gün o sınıfın fiyatı yoksa
     */
    public static GunlukFiyat sec(KantarFisi fis, KaliteAnalizi analiz, List<GunlukFiyat> fiyatlar) {
        Objects.requireNonNull(analiz, "analiz");
        Objects.requireNonNull(fiyatlar, "fiyatlar");
        if (analiz.fisId() != fis.id()) {
            throw new IllegalArgumentException("Analiz başka bir fişe ait: #" + analiz.fisId());
        }
        LocalDate gun = fiyatGunu(fis);
        return fiyatlar.stream()
                .filter(f -> f.tarih().equals(gun) && f.kaliteSinifiKodu().equals(analiz.kaliteSinifiKodu()))
                .findFirst()
                .orElseThrow(() -> new IsKuraliIhlali(IsKuraliKodu.FIYAT_BULUNAMADI,
                        gun + " günü için '" + analiz.kaliteSinifiKodu()
                                + "' sınıfının fiyatı girilmemiş; fiş tutarı hesaplanamaz."));
    }
}
