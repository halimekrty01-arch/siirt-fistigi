package siirtfistik.cekirdek.hesaplayicilar;

import java.util.Objects;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;

/**
 * Kantar ölçümünden net ağırlığı hesaplar (Gİ-05; K16 zincirinin ilk halkası).
 *
 * <p>Saf hesaplayıcı (K12, K23): durumu yok, veritabanı/dosya/saat kullanmaz;
 * aynı girdi her zaman aynı sonucu verir. Bu yüzden {@code static} ve
 * örneklenemez.
 *
 * <p>VARSAYIM (DOĞRULANMALI) — S4, K16:
 * <ul>
 *   <li>Nem ve yabancı madde düşümleri AYNI TABANDAN (brüt − dara) hesaplanır,
 *       zincirleme değil.</li>
 *   <li>Ölçülen oranın tamamı düşülür; "standart nem" eşiği yok.</li>
 *   <li>Her düşüm ayrı ayrı grama yuvarlanır ({@link Agirlik#yuzdesi}).</li>
 *   <li>Net 0 kg ya da altıysa fiş geçersizdir.</li>
 * </ul>
 * Kurallar aşağıdaki sırayla denetlenir; ilk çiğnenen bildirilir.
 */
public final class NetAgirlikHesaplayici {

    private NetAgirlikHesaplayici() {
    }

    /**
     * @throws IsKuraliIhlali        bir iş kuralı çiğnenirse (kod ihlali söyler)
     * @throws NullPointerException olcum null ise
     */
    public static NetAgirlikSonucu hesapla(TartimOlcumu olcum) {
        Objects.requireNonNull(olcum, "olcum");
        Agirlik tartimNeti = tartimNeti(olcum.brut(), olcum.dara());
        // Aynı taban: iki düşüm de tartimNeti üzerinden (zincirleme değil).
        Agirlik nemDusumu = tartimNeti.yuzdesi(olcum.nemOrani());
        Agirlik yabanciMaddeDusumu = tartimNeti.yuzdesi(olcum.yabanciMaddeOrani());
        Agirlik net = tartimNeti.cikar(nemDusumu).cikar(yabanciMaddeDusumu);

        if (net.kucukVeyaEsittir(Agirlik.SIFIR)) {
            throw new IsKuraliIhlali(IsKuraliKodu.NET_AGIRLIK_SIFIR_VEYA_EKSI,
                    "Düşümlerden sonra net ağırlık sıfırdan büyük olmalıdır: " + net
                            + " (nem " + olcum.nemOrani() + ", yabancı madde "
                            + olcum.yabanciMaddeOrani() + ")");
        }
        return new NetAgirlikSonucu(tartimNeti, nemDusumu, yabanciMaddeDusumu, net);
    }

    /**
     * Kantardaki ilk aşama: tartım neti = brüt − dara (K35). Brüt ve dara
     * kuralları YALNIZCA burada denetlenir; {@link #hesapla} de bunu çağırır.
     *
     * @throws IsKuraliIhlali brüt ≤ 0, dara &lt; 0 ya da dara ≥ brüt ise
     */
    public static Agirlik tartimNeti(Agirlik brut, Agirlik dara) {
        Objects.requireNonNull(brut, "brut");
        Objects.requireNonNull(dara, "dara");
        if (brut.kucukVeyaEsittir(Agirlik.SIFIR)) {
            throw new IsKuraliIhlali(IsKuraliKodu.BRUT_SIFIR_VEYA_EKSI,
                    "Brüt ağırlık sıfırdan büyük olmalıdır: " + brut);
        }
        if (dara.kucuktur(Agirlik.SIFIR)) {
            throw new IsKuraliIhlali(IsKuraliKodu.DARA_EKSI,
                    "Dara eksi olamaz: " + dara);
        }
        if (dara.buyukVeyaEsittir(brut)) {
            throw new IsKuraliIhlali(IsKuraliKodu.DARA_BRUTTEN_BUYUK_VEYA_ESIT,
                    "Dara (" + dara + ") brütten (" + brut + ") küçük olmalıdır.");
        }
        return brut.cikar(dara);
    }
}
