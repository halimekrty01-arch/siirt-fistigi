package siirtfistik.api.avanskesinti;

import java.time.LocalDate;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.model.Avans;
import siirtfistik.cekirdek.model.KesintiParametresi;
import siirtfistik.cekirdek.model.Odeme.KesintiSatiri;

/** Avans ve kesintilerin dışarıya gösterilen hâlleri; sayılar yalın metin ("4000.50", "0.20"). */
final class AvansKesintiYanitlari {

    private AvansKesintiYanitlari() {
    }

    record AvansYaniti(long id, long ureticiId, String verilisTarihi, String tutar) {
        static AvansYaniti kaynak(Avans a) {
            return new AvansYaniti(a.id(), a.ureticiId(), a.verilisTarihi().toString(), metin(a.tutar()));
        }
    }

    /** @param bitis süresizse null */
    record KesintiParametresiYaniti(long id, String tur, String oran, String baslangic, String bitis) {
        static KesintiParametresiYaniti kaynak(KesintiParametresi p) {
            return new KesintiParametresiYaniti(p.id(), p.tur(), metin(p.oran()), p.baslangic().toString(),
                    p.bitis().map(LocalDate::toString).orElse(null));
        }
    }

    record KesintiSatiriYaniti(String tur, String oran, String tutar) {
        static KesintiSatiriYaniti kaynak(KesintiSatiri s) {
            return new KesintiSatiriYaniti(s.tur(), metin(s.oran()), metin(s.tutar()));
        }
    }

    static String metin(Para p) {
        return p.tutar().toPlainString();
    }

    static String metin(Oran o) {
        return o.yuzdeDegeri().toPlainString();
    }
}
