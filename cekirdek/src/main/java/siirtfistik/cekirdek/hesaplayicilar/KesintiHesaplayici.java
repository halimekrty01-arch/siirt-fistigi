package siirtfistik.cekirdek.hesaplayicilar;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.KesintiParametresi;
import siirtfistik.cekirdek.model.Odeme.KesintiSatiri;

/**
 * Para kesintilerinin hesabı (Gİ-14; K14, K16, K23). Saf hesap: G/Ç ve durum
 * yok; parametre listesini çağıran verir.
 *
 * <p>Kurallar — hepsi VARSAYIM (DOĞRULANMALI), kodda yalnızca burada:
 * <ul>
 *   <li>Her kesinti <b>ödeme brütü</b> üzerinden hesaplanır, birbirinin
 *       ardından değil; avans kesinti matrahını azaltmaz (S8, S10).</li>
 *   <li>Her tür için <b>bir kez</b> yuvarlanır ({@code Para.yuzdesi}): fiş
 *       başına hesaplanıp toplanmaz (S9).</li>
 *   <li>Oran, <b>ödeme günü</b> geçerli olan kayıttan alınır; başlangıç ve
 *       bitiş günleri dahil, bitiş boşsa süresiz (S14, K14).</li>
 *   <li>Kesintiler toplamı brütü aşarsa hesap yapılmaz.</li>
 * </ul>
 * Kesinti (TL) ağırlık düşümü (kg) değildir; düşümler {@link NetAgirlikHesaplayici}'da.
 */
public final class KesintiHesaplayici {

    private KesintiHesaplayici() {
    }

    /** Parametre o gün geçerli mi (uç günler dahil, bitiş boşsa süresiz). */
    public static boolean gecerliMi(KesintiParametresi p, LocalDate gun) {
        return !gun.isBefore(p.baslangic()) && p.bitis().map(b -> !gun.isAfter(b)).orElse(true);
    }

    /**
     * @param odemeBrutu  ödemeye giren fiş tutarlarının toplamı (≥ 0)
     * @param odemeTarihi oranların seçileceği gün
     * @throws IsKuraliIhlali {@link IsKuraliKodu#KESINTI_TOPLAMI_BRUTU_ASIYOR}
     * @throws IllegalArgumentException brüt eksiyse
     * @throws IllegalStateException aynı tür için o gün iki geçerli oran varsa (parametre girişi bunu engeller)
     */
    public static KesintiSonucu hesapla(Para odemeBrutu, LocalDate odemeTarihi, List<KesintiParametresi> parametreler) {
        Objects.requireNonNull(odemeBrutu, "odemeBrutu");
        Objects.requireNonNull(odemeTarihi, "odemeTarihi");
        Objects.requireNonNull(parametreler, "parametreler");
        if (odemeBrutu.kucuktur(Para.SIFIR)) {
            throw new IllegalArgumentException("Ödeme brütü eksi olamaz: " + odemeBrutu);
        }

        List<KesintiSatiri> satirlar = new ArrayList<>();
        List<String> gorulenTurler = new ArrayList<>();
        for (KesintiParametresi p : parametreler) {
            if (!gecerliMi(p, odemeTarihi)) {
                continue;
            }
            if (gorulenTurler.contains(p.tur())) {
                throw new IllegalStateException(odemeTarihi + " günü '" + p.tur() + "' için birden fazla geçerli oran var.");
            }
            gorulenTurler.add(p.tur());
            satirlar.add(new KesintiSatiri(p.tur(), p.oran(), odemeBrutu.yuzdesi(p.oran())));
        }

        Para toplam = Para.hepsiniTopla(satirlar.stream().map(KesintiSatiri::tutar).toList());
        if (toplam.buyuktur(odemeBrutu)) {
            throw new IsKuraliIhlali(IsKuraliKodu.KESINTI_TOPLAMI_BRUTU_ASIYOR,
                    "Kesintiler toplamı (" + toplam + ") ödeme brütünü (" + odemeBrutu + ") aşıyor.");
        }
        return new KesintiSonucu(odemeBrutu, satirlar, toplam, odemeBrutu.cikar(toplam));
    }
}
