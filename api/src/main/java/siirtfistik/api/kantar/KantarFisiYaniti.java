package siirtfistik.api.kantar;

import java.util.List;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.model.KantarFisi;

/**
 * Fişin dışarıya gösterilen hâli. Ağırlıklar metin ("1234.567", KS-01),
 * zamanlar ISO metni ("2026-09-10T14:30:15", saat dilimi Türkiye).
 */
public record KantarFisiYaniti(
        long id,
        long ureticiId,
        String tartimZamani,
        String plakaVeyaPartiNo,
        String brut,
        String dara,
        String tartimNeti,
        String durum,
        List<DurumKaydiYaniti> durumGecmisi) {

    public record DurumKaydiYaniti(String durum, String zaman) {
    }

    static KantarFisiYaniti kaynak(KantarFisi f) {
        return new KantarFisiYaniti(
                f.id(),
                f.ureticiId(),
                f.tartimZamani().toString(),
                f.plakaVeyaPartiNo().orElse(null),
                metin(f.brut()),
                metin(f.dara()),
                metin(f.tartimNeti()),
                f.durum().name(),
                f.durumGecmisi().stream()
                        .map(d -> new DurumKaydiYaniti(d.durum().name(), d.zaman().toString()))
                        .toList());
    }

    /** KS-01: yalın sayı metni, birim yok, nokta ayırıcı, 3 ondalık ("1234.567"). */
    static String metin(Agirlik a) {
        return a.kilogram().toPlainString();
    }
}
