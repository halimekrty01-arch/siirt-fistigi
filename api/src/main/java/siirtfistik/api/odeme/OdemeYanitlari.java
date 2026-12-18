package siirtfistik.api.odeme;

import java.util.List;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.hesaplayicilar.OdemeDokumu;
import siirtfistik.cekirdek.model.Odeme;

/** Ödemenin dışarıya gösterilen hâlleri; sayılar yalın metin ("8000.00"). Hesap yok (K9). */
final class OdemeYanitlari {

    private OdemeYanitlari() {
    }

    record FisTutariYaniti(long fisId, String tutar) {
    }

    record KesintiSatiriYaniti(String tur, String oran, String tutar) {
        static KesintiSatiriYaniti kaynak(Odeme.KesintiSatiri s) {
            return new KesintiSatiriYaniti(s.tur(), metin(s.oran()), metin(s.tutar()));
        }
    }

    record AvansMahsubuYaniti(long avansId, String tutar) {
        static AvansMahsubuYaniti kaynak(Odeme.AvansMahsubu m) {
            return new AvansMahsubuYaniti(m.avansId(), metin(m.tutar()));
        }
    }

    /** K16 zincirinin her halkası (Gİ-15); hepsi cekirdek'teki OdemeHesaplayici'dan. */
    record OdemeDokumuYaniti(long ureticiId, String odemeTarihi, List<FisTutariYaniti> fisler, String odemeBrutu,
            List<KesintiSatiriYaniti> kesintiler, String kesintiToplami, String netAlacak,
            List<AvansMahsubuYaniti> avansMahsuplari, String mahsupToplami, String netOdeme) {

        static OdemeDokumuYaniti kaynak(long ureticiId, OdemeDokumu d) {
            return new OdemeDokumuYaniti(ureticiId, d.odemeTarihi().toString(),
                    d.fisler().stream().map(f -> new FisTutariYaniti(f.fisId(), metin(f.tutar()))).toList(),
                    metin(d.odemeBrutu()),
                    d.kesintiler().stream().map(KesintiSatiriYaniti::kaynak).toList(),
                    metin(d.kesintiToplami()), metin(d.netAlacak()),
                    d.avansMahsuplari().stream().map(AvansMahsubuYaniti::kaynak).toList(),
                    metin(d.mahsupToplami()), metin(d.netOdeme()));
        }
    }

    /**
     * Kaydedilmiş ödeme. {@code durum} her zaman "HESAPLANDI": onay, "ödendi" ve
     * iptal AÇIK (S20, S28).
     */
    record OdemeYaniti(long id, long ureticiId, String odemeTarihi, String durum, List<FisTutariYaniti> fisler,
            String odemeBrutu, List<KesintiSatiriYaniti> kesintiler, List<AvansMahsubuYaniti> avansMahsuplari,
            String netOdeme) {
    }

    /** Ödemeye girmeyen, kalite ya da fiyat bekleyen fiş. */
    record BekleyenFisYaniti(long fisId, String tartimZamani, String durum, String neden) {
    }

    /**
     * Üretici kartı için (K39). {@code netOdeme}: şimdi ödeme yapılsa üreticinin
     * eline geçecek tutar (fiş tutarları − kesintiler − avans mahsubu); hesap
     * yapılamıyorsa null ve {@code aciklama} nedenini söyler.
     */
    record HesapOzetiYaniti(long ureticiId, int odenecekFisSayisi, int bekleyenFisSayisi, String acikAvans,
            String netOdeme, String aciklama) {
    }

    static String metin(Para p) {
        return p.tutar().toPlainString();
    }

    static String metin(Oran o) {
        return o.yuzdeDegeri().toPlainString();
    }
}
