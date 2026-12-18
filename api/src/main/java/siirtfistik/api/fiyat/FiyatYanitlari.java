package siirtfistik.api.fiyat;

import siirtfistik.cekirdek.degerler.BirimFiyat;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.model.FisFiyati;
import siirtfistik.cekirdek.model.GunlukFiyat;

/** Fiyat modülünün dışarıya gösterilen hâlleri; sayılar yalın metin ("285.50", "35246.69"). */
final class FiyatYanitlari {

    private FiyatYanitlari() {
    }

    record GunlukFiyatYaniti(String tarih, String kaliteSinifiKodu, String birimFiyat) {
        static GunlukFiyatYaniti kaynak(GunlukFiyat f) {
            return new GunlukFiyatYaniti(f.tarih().toString(), f.kaliteSinifiKodu(), metin(f.birimFiyat()));
        }
    }

    record FisFiyatiYaniti(long fisId, String zaman, String fiyatTarihi, String kaliteSinifiKodu,
            String net, String birimFiyat, String tutar) {
        static FisFiyatiYaniti kaynak(FisFiyati f) {
            return new FisFiyatiYaniti(f.fisId(), f.zaman().toString(), f.fiyatTarihi().toString(),
                    f.kaliteSinifiKodu(), f.net().kilogram().toPlainString(), metin(f.birimFiyat()), metin(f.tutar()));
        }
    }

    static String metin(BirimFiyat b) {
        return b.tlKgDegeri().toPlainString();
    }

    static String metin(Para p) {
        return p.tutar().toPlainString();
    }
}
