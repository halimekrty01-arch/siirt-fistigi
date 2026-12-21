package siirtfistik.api.ortak;

import java.util.List;
import org.springframework.stereotype.Component;
import siirtfistik.cekirdek.kayitlar.IIslemKaydiKayitlari;
import siirtfistik.cekirdek.model.IslemKaydi;

/**
 * İşlem Günlüğü (K33 → K55): kayıt yapan her uç noktanın özeti, kim yaptığıyla
 * birlikte veritabanına yazılır; uygulama kapanıp açılınca da durur. Yalnızca
 * eklenir. "Düzeltmenin izi" sorusu (GİO-08, S20) yine AÇIK: düzeltme akışı yok.
 *
 * <p>Günlük, iş kaydından sonra ayrı bir işlemde yazılır: iş kaydı olup günlük
 * yazılamazsa (disk dolu vb.) istek 500 döner ama iş kaydı geri alınmaz —
 * VARSAYIM (DOĞRULANMALI), S36.
 */
@Component
public class IslemGunlugu {

    /** {@code GET /api/islemler} varsayılan ve en çok satır sayısı. */
    public static final int VARSAYILAN_SINIR = 500;
    public static final int EN_COK = 5000;

    private final IIslemKaydiKayitlari kayitlar;

    public IslemGunlugu(IIslemKaydiKayitlari kayitlar) {
        this.kayitlar = kayitlar;
    }

    public void ekle(IslemOzeti ozet) {
        kayitlar.ekle(new IslemKaydi(0, ozet.zaman(), ozet.model(), ozet.islem(), ozet.kayitId(),
                ozet.alanlar().stream().map(a -> new IslemKaydi.Alan(a.alan(), a.deger())).toList(),
                ozet.kurallar(), ozet.yapan()));
    }

    /** En yeni işlem başta. */
    public List<IslemOzeti> hepsi() {
        return sorgula(null, null, VARSAYILAN_SINIR);
    }

    public List<IslemOzeti> sorgula(String yapan, String model, int enFazla) {
        return kayitlar.enYeniler(yapan, model, enFazla).stream()
                .map(k -> new IslemOzeti(k.zaman(), k.model(), k.islem(), k.kayitId(),
                        k.alanlar().stream().map(a -> new IslemOzeti.AlanDegeri(a.alan(), a.deger())).toList(),
                        k.kurallar(), k.yapan()))
                .toList();
    }
}
