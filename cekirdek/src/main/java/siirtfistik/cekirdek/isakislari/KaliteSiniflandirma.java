package siirtfistik.cekirdek.isakislari;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.hesaplayicilar.NetAgirlikHesaplayici;
import siirtfistik.cekirdek.hesaplayicilar.NetAgirlikSonucu;
import siirtfistik.cekirdek.hesaplayicilar.TartimOlcumu;
import siirtfistik.cekirdek.kayitlar.ICalismaBirimi;
import siirtfistik.cekirdek.kayitlar.IDepoGirisiKayitlari;
import siirtfistik.cekirdek.kayitlar.IKaliteAnaliziKayitlari;
import siirtfistik.cekirdek.kayitlar.IKaliteSinifiKayitlari;
import siirtfistik.cekirdek.kayitlar.IKantarFisiKayitlari;
import siirtfistik.cekirdek.kurallar.FisDurumGecisi;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.DepoGirisi;
import siirtfistik.cekirdek.model.FisDurumu;
import siirtfistik.cekirdek.model.KaliteAnalizi;
import siirtfistik.cekirdek.model.KantarFisi;

/**
 * "Fişe kalite analizi gir" iş akışı (Gİ-05, Gİ-07, Gİ-22; K35, K36).
 *
 * <p>Denetim sırası (ilk çiğnenen bildirilir, K22):
 * fiş var mı → fiş "Kalite Bekliyor" mu → sınıf var ve aktif mi →
 * {@link NetAgirlikHesaplayici#hesapla} (net &gt; 0). Hepsi geçerse analiz
 * eklenir, fiş "Kalite Belirlendi"ye ilerler ve kesin net, sınıfıyla birlikte
 * depo stokuna girer (Gİ-19; K40, kullanıcı kararı 2026-12-18). Girişin tarihi
 * fişin teslim (tartım) günüdür — VARSAYIM (DOĞRULANMALI), S4.
 *
 * <p>Üç kayıt değişir (analiz + fiş + depo girişi). Her şey yazmadan ÖNCE hesaplanır ve
 * denetlenir; böylece kural ihlalinde hiçbir şey yazılmaz. Üç yazma
 * {@link ICalismaBirimi#tekIslemde} ile tek işlemdedir: biri başarısız olursa
 * hepsi geri alınır (K43).
 */
public final class KaliteSiniflandirma {

    private final IKantarFisiKayitlari fisler;
    private final IKaliteSinifiKayitlari siniflar;
    private final IKaliteAnaliziKayitlari analizler;
    private final IDepoGirisiKayitlari depoGirisleri;
    private final Clock saat;
    private final ICalismaBirimi birim;

    /** @param birim analiz, fiş durumu ve depo girişi tek işlemde yazılır (K43) */
    public KaliteSiniflandirma(IKantarFisiKayitlari fisler, IKaliteSinifiKayitlari siniflar,
            IKaliteAnaliziKayitlari analizler, IDepoGirisiKayitlari depoGirisleri, Clock saat, ICalismaBirimi birim) {
        this.fisler = Objects.requireNonNull(fisler, "fisler");
        this.siniflar = Objects.requireNonNull(siniflar, "siniflar");
        this.analizler = Objects.requireNonNull(analizler, "analizler");
        this.depoGirisleri = Objects.requireNonNull(depoGirisleri, "depoGirisleri");
        this.saat = Objects.requireNonNull(saat, "saat");
        this.birim = Objects.requireNonNull(birim, "birim");
    }

    /**
     * Kaydetmeden kesin neti hesaplar (formdaki canlı önizleme).
     *
     * @throws IsKuraliIhlali fiş yoksa ya da net ≤ 0 çıkarsa
     */
    public NetAgirlikSonucu onizle(long fisId, Oran nemOrani, Oran yabanciMaddeOrani) {
        return hesapla(fis(fisId), nemOrani, yabanciMaddeOrani);
    }

    /**
     * @throws IsKuraliIhlali bir kural çiğnenirse; bu durumda hiçbir şey kaydedilmez
     */
    public KaliteSonucu kaydet(YeniKaliteAnalizi girdi) {
        Objects.requireNonNull(girdi, "girdi");
        return birim.tekIslemde(() -> kaydetIslemde(girdi));
    }

    private KaliteSonucu kaydetIslemde(YeniKaliteAnalizi girdi) {
        KantarFisi fis = fis(girdi.fisId());
        if (fis.durum() != FisDurumu.KALITE_BEKLIYOR) {
            throw new IsKuraliIhlali(IsKuraliKodu.FIS_KALITE_BEKLEMIYOR,
                    "Fiş #" + fis.id() + " kalite beklemiyor (durumu: " + fis.durum()
                            + "); analiz yalnızca bir kez girilir.");
        }
        String kod = girdi.kaliteSinifiKodu() == null ? "" : girdi.kaliteSinifiKodu().strip();
        if (siniflar.bul(kod).filter(s -> s.aktif()).isEmpty()) {
            throw new IsKuraliIhlali(IsKuraliKodu.KALITE_SINIFI_BULUNAMADI,
                    "Kalite sınıfı '" + kod + "' parametrelerde yok ya da kullanımdan kaldırılmış.");
        }
        NetAgirlikSonucu sonuc = hesapla(fis, girdi.nemOrani(), girdi.yabanciMaddeOrani());

        LocalDateTime simdi = LocalDateTime.now(saat).truncatedTo(ChronoUnit.SECONDS);
        KantarFisi ilerlemis = FisDurumGecisi.gecir(fis, FisDurumu.KALITE_BELIRLENDI, simdi);
        KaliteAnalizi analiz = new KaliteAnalizi(fis.id(), simdi, kod, girdi.nemOrani(),
                girdi.yabanciMaddeOrani(), sonuc.nemDusumu(), sonuc.yabanciMaddeDusumu(), sonuc.net());
        if (depoGirisleri.fisinGirisi(fis.id()).isPresent()) {
            // "Kalite Bekliyor" denetimi bunu zaten önler; buraya gelinirse veri bozuktur.
            throw new IllegalStateException("Fiş #" + fis.id() + " depoya zaten girmiş.");
        }
        DepoGirisi giris = new DepoGirisi(depoGirisleri.yeniId(), fis.tartimZamani().toLocalDate(), fis.id(), kod,
                sonuc.net());

        analizler.ekle(analiz);
        fisler.guncelle(ilerlemis);
        depoGirisleri.ekle(giris);
        return new KaliteSonucu(analiz, ilerlemis, giris);
    }

    private KantarFisi fis(long fisId) {
        return fisler.bul(fisId).orElseThrow(() -> new IsKuraliIhlali(IsKuraliKodu.FIS_BULUNAMADI,
                "Kantar fişi #" + fisId + " yok."));
    }

    private static NetAgirlikSonucu hesapla(KantarFisi fis, Oran nem, Oran yabanciMadde) {
        return NetAgirlikHesaplayici.hesapla(new TartimOlcumu(fis.brut(), fis.dara(), nem, yabanciMadde));
    }
}
