package siirtfistik.cekirdek.hesaplayicilar;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.model.KesintiParametresi;
import siirtfistik.cekirdek.model.Odeme.AvansMahsubu;

/**
 * K16 hesap zincirini birleştirir (Gİ-15, Gİ-16; K23, K39). Saf hesap: G/Ç yok.
 *
 * <p>Kesinti kuralı içermez — {@link KesintiHesaplayici}'yı çağırır. Burada
 * yalnızca mahsup kuralı var, hepsi VARSAYIM (DOĞRULANMALI), S10:
 * <ul>
 *   <li>ödeme brütü = fiş tutarlarının toplamı (her fiş zaten ayrı yuvarlanmış, S9);</li>
 *   <li>avanslar <b>en eskisinden</b> başlanarak mahsup edilir (aynı gün: küçük
 *       avans no önce); bir avans kısmen mahsup edilebilir;</li>
 *   <li>net ödeme 0'ın altına düşmez; mahsup edilemeyen kalan avansta açık
 *       kalır, sonraki ödemede düşülür; faiz yok.</li>
 * </ul>
 * Toplama ve çıkarma kuruşu bozmaz; bu sınıfta yeni yuvarlama yok.
 */
public final class OdemeHesaplayici {

    private OdemeHesaplayici() {
    }

    /**
     * @param fisler   ödemeye giren fişler (boş olamaz)
     * @param avanslar üreticinin açık avansları ve kalanları
     * @throws IllegalArgumentException fiş listesi boşsa ya da bir kalan avans eksiyse
     * @throws siirtfistik.cekirdek.kurallar.IsKuraliIhlali kesintiler brütü aşarsa
     */
    public static OdemeDokumu hesapla(List<FisTutari> fisler, LocalDate odemeTarihi,
            List<KesintiParametresi> parametreler, List<AcikAvans> avanslar) {
        Objects.requireNonNull(fisler, "fisler");
        Objects.requireNonNull(avanslar, "avanslar");
        if (fisler.isEmpty()) {
            throw new IllegalArgumentException("Ödemeye en az bir fiş girmelidir.");
        }

        Para brut = Para.hepsiniTopla(fisler.stream().map(FisTutari::tutar).toList());
        KesintiSonucu kesinti = KesintiHesaplayici.hesapla(brut, odemeTarihi, parametreler);
        Para netAlacak = kesinti.kalan();

        List<AcikAvans> sirali = avanslar.stream()
                .sorted(Comparator.comparing(AcikAvans::verilisTarihi).thenComparingLong(AcikAvans::avansId))
                .toList();
        List<AvansMahsubu> mahsuplar = new ArrayList<>();
        Para kalanAlacak = netAlacak;
        for (AcikAvans a : sirali) {
            if (a.kalan().kucuktur(Para.SIFIR)) {
                throw new IllegalArgumentException("Avans #" + a.avansId() + " kalanı eksi: " + a.kalan());
            }
            if (!kalanAlacak.buyuktur(Para.SIFIR)) {
                break;
            }
            Para mahsup = a.kalan().kucuktur(kalanAlacak) ? a.kalan() : kalanAlacak;
            if (mahsup.buyuktur(Para.SIFIR)) {
                mahsuplar.add(new AvansMahsubu(a.avansId(), mahsup));
                kalanAlacak = kalanAlacak.cikar(mahsup);
            }
        }
        Para mahsupToplami = Para.hepsiniTopla(mahsuplar.stream().map(AvansMahsubu::tutar).toList());

        return new OdemeDokumu(odemeTarihi, fisler, brut, kesinti.satirlar(), kesinti.toplam(), netAlacak,
                mahsuplar, mahsupToplami, kalanAlacak);
    }
}
