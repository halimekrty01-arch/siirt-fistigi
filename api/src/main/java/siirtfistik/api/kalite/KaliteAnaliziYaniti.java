package siirtfistik.api.kalite;

import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.model.KaliteAnalizi;

/** Kalite analizinin dışarıya gösterilen hâli; sayılar yalın metin (KS-01). */
public record KaliteAnaliziYaniti(
        long fisId,
        String zaman,
        String kaliteSinifiKodu,
        String nemOrani,
        String yabanciMaddeOrani,
        String nemDusumu,
        String yabanciMaddeDusumu,
        String net) {

    static KaliteAnaliziYaniti kaynak(KaliteAnalizi a) {
        return new KaliteAnaliziYaniti(a.fisId(), a.zaman().toString(), a.kaliteSinifiKodu(),
                metin(a.nemOrani()), metin(a.yabanciMaddeOrani()),
                metin(a.nemDusumu()), metin(a.yabanciMaddeDusumu()), metin(a.net()));
    }

    static String metin(Agirlik a) {
        return a.kilogram().toPlainString();
    }

    static String metin(Oran o) {
        return o.yuzdeDegeri().toPlainString();
    }
}
