package siirtfistik.cekirdek.kurallar;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import siirtfistik.cekirdek.model.DurumKaydi;
import siirtfistik.cekirdek.model.FisDurumu;
import siirtfistik.cekirdek.model.KantarFisi;

/**
 * Fişin durum değiştirme kuralı (K35). Saf kural: G/Ç ve saat yok, zamanı
 * çağıran verir (K7, K23).
 *
 * <p>VARSAYIM (DOĞRULANMALI) — S24: fiş yalnızca {@link FisDurumu} sırasındaki
 * bir sonraki duruma geçer; geri dönüş, adım atlama ve iptal yoktur.
 */
public final class FisDurumGecisi {

    private FisDurumGecisi() {
    }

    /**
     * @return yeni durumu geçmişine eklenmiş fiş (eski kayıt değişmez)
     * @throws IsKuraliIhlali hedef, şu anki durumun hemen sonraki değilse
     */
    public static KantarFisi gecir(KantarFisi fis, FisDurumu hedef, LocalDateTime zaman) {
        Objects.requireNonNull(fis, "fis");
        Objects.requireNonNull(hedef, "hedef");
        Objects.requireNonNull(zaman, "zaman");
        FisDurumu simdiki = fis.durum();
        if (hedef.ordinal() != simdiki.ordinal() + 1) {
            throw new IsKuraliIhlali(IsKuraliKodu.DURUM_GECISI_GECERSIZ,
                    "Fiş #" + fis.id() + " " + simdiki + " durumundan " + hedef
                            + " durumuna geçemez; yalnızca bir sonraki duruma ilerlenir.");
        }
        List<DurumKaydi> gecmis = new ArrayList<>(fis.durumGecmisi());
        gecmis.add(new DurumKaydi(hedef, zaman));
        return new KantarFisi(fis.id(), fis.ureticiId(), fis.tartimZamani(), fis.plakaVeyaPartiNo(),
                fis.brut(), fis.dara(), fis.tartimNeti(), gecmis);
    }
}
