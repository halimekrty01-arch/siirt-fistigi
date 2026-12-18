package siirtfistik.cekirdek.isakislari;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.kayitlar.IAvansKayitlari;
import siirtfistik.cekirdek.kayitlar.IUreticiKayitlari;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.Avans;

/**
 * "Avans ver" iş akışı (Gİ-12; K38).
 *
 * <p>Denetim sırası: üretici var mı → tutar &gt; 0 mı → veriliş tarihi
 * bugünden sonra mı. Avans yalnızca nakit TL tutarıdır; ayni avans (gübre,
 * ilaç) AÇIK — VARSAYIM (DOĞRULANMALI) S18. Geleceğe avans yazılamaz —
 * VARSAYIM. Avansın düzeltilmesi/iptali AÇIK (S27).
 */
public final class AvansKaydi {

    private final IUreticiKayitlari ureticiler;
    private final IAvansKayitlari avanslar;
    private final Clock saat;

    public AvansKaydi(IUreticiKayitlari ureticiler, IAvansKayitlari avanslar, Clock saat) {
        this.ureticiler = Objects.requireNonNull(ureticiler, "ureticiler");
        this.avanslar = Objects.requireNonNull(avanslar, "avanslar");
        this.saat = Objects.requireNonNull(saat, "saat");
    }

    /** @throws IsKuraliIhlali bir kural çiğnenirse; bu durumda hiçbir şey kaydedilmez */
    public Avans kaydet(YeniAvans girdi) {
        Objects.requireNonNull(girdi, "girdi");
        if (ureticiler.bul(girdi.ureticiId()).isEmpty()) {
            throw new IsKuraliIhlali(IsKuraliKodu.URETICI_BULUNAMADI, "Üretici #" + girdi.ureticiId() + " kayıtlı değil.");
        }
        if (!girdi.tutar().buyuktur(Para.SIFIR)) {
            throw new IsKuraliIhlali(IsKuraliKodu.AVANS_TUTARI_GECERSIZ, "Avans tutarı sıfırdan büyük olmalıdır.");
        }
        LocalDate bugun = LocalDate.now(saat);
        if (girdi.verilisTarihi().isAfter(bugun)) {
            throw new IsKuraliIhlali(IsKuraliKodu.AVANS_TARIHI_GELECEKTE,
                    "Avans veriliş tarihi (" + girdi.verilisTarihi() + ") bugünden (" + bugun + ") sonra olamaz.");
        }
        Avans a = new Avans(avanslar.yeniId(), girdi.ureticiId(), girdi.verilisTarihi(), girdi.tutar());
        avanslar.ekle(a);
        return a;
    }
}
