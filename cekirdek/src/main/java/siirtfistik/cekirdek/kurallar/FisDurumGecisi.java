package siirtfistik.cekirdek.kurallar;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import siirtfistik.cekirdek.model.DurumKaydi;
import siirtfistik.cekirdek.model.FisDurumu;
import siirtfistik.cekirdek.model.KantarFisi;

/**
 * Fişin durum değiştirme kuralı (K35). Saf kural: G/Ç ve saat yok, zamanı
 * çağıran verir (K7, K23).
 *
 * <p>VARSAYIM (DOĞRULANMALI) — S24: fiş yalnızca aşağıdaki tabloda yazan
 * geçişleri yapabilir; geri dönüş, adım atlama ve iptal yoktur (iptal AÇIK).
 *
 * <p>Geçişler durumların yazılış sırasından değil, bu açık tablodan okunur
 * (K44). Yeni bir durum eklenirse buraya satırı yazılmalıdır;
 * {@code FisDurumGecisiTest} eksik satırı yakalar.
 */
public final class FisDurumGecisi {

    /** Her durumdan gidilebilecek durumlar. Boş küme: son durum. */
    private static final Map<FisDurumu, Set<FisDurumu>> GECISLER = Collections.unmodifiableMap(new EnumMap<>(Map.of(
            FisDurumu.TARTILDI, Set.of(FisDurumu.KALITE_BEKLIYOR),
            FisDurumu.KALITE_BEKLIYOR, Set.of(FisDurumu.KALITE_BELIRLENDI),
            FisDurumu.KALITE_BELIRLENDI, Set.of(FisDurumu.FIYATLANDI),
            FisDurumu.FIYATLANDI, Set.of(FisDurumu.ODEMEYE_HAZIR),
            FisDurumu.ODEMEYE_HAZIR, Set.of())));

    private FisDurumGecisi() {
    }

    /** Tabloda satırı olan durumlar (bekçi test bunu {@link FisDurumu#values()} ile karşılaştırır). */
    static Set<FisDurumu> tanimliDurumlar() {
        return GECISLER.keySet();
    }

    /** {@code simdiki} durumdan geçilebilecek durumlar; tanımsız durum için boş. */
    public static Set<FisDurumu> gecilebilecekler(FisDurumu simdiki) {
        return GECISLER.getOrDefault(Objects.requireNonNull(simdiki, "simdiki"), Set.of());
    }

    /**
     * @return yeni durumu geçmişine eklenmiş fiş (eski kayıt değişmez)
     * @throws IsKuraliIhlali geçiş tabloda yoksa
     */
    public static KantarFisi gecir(KantarFisi fis, FisDurumu hedef, LocalDateTime zaman) {
        Objects.requireNonNull(fis, "fis");
        Objects.requireNonNull(hedef, "hedef");
        Objects.requireNonNull(zaman, "zaman");
        FisDurumu simdiki = fis.durum();
        if (!gecilebilecekler(simdiki).contains(hedef)) {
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
