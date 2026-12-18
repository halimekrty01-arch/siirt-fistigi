package siirtfistik.cekirdek.isakislari;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import siirtfistik.cekirdek.hesaplayicilar.FisTutari;
import siirtfistik.cekirdek.hesaplayicilar.OdemeDokumu;
import siirtfistik.cekirdek.hesaplayicilar.OdemeHesaplayici;
import siirtfistik.cekirdek.kayitlar.ICalismaBirimi;
import siirtfistik.cekirdek.kayitlar.IFisFiyatiKayitlari;
import siirtfistik.cekirdek.kayitlar.IKantarFisiKayitlari;
import siirtfistik.cekirdek.kayitlar.IKesintiParametresiKayitlari;
import siirtfistik.cekirdek.kayitlar.IOdemeKayitlari;
import siirtfistik.cekirdek.kayitlar.IUreticiKayitlari;
import siirtfistik.cekirdek.kurallar.FisDurumGecisi;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.FisDurumu;
import siirtfistik.cekirdek.model.KantarFisi;
import siirtfistik.cekirdek.model.Odeme;

/**
 * "Üreticiye ödeme yap" iş akışı (Gİ-15, Gİ-16, Gİ-17; K16, K39).
 *
 * <p>Ödemeye giren fişler: üreticinin <b>"Fiyatlandı"</b> durumundaki bütün
 * fişleri — tek seferde (VARSAYIM S11). Kalitesi ya da fiyatı belirlenmemiş
 * fişler girmez, bekler. Ödeme tarihi bugündür (sunucu saati); kesinti oranı
 * bu güne göre seçilir (S14). Geçmiş tarihli ödeme yok — VARSAYIM.
 *
 * <p>Ödeme kaydedilince fişler "Ödemeye Hazır"a ilerler; ödeme kaydının tek
 * durumu "hesaplandı"dır — onay, "ödendi" ve iptal AÇIK (S20, S28; kullanıcı
 * kararı 2026-12-18). Net ödeme 0 olsa da kayıt oluşur ve fişler kapanır (Gİ-17).
 * Her şey yazmadan ÖNCE hesaplanır; kural ihlalinde hiçbir şey yazılmaz.
 */
public final class UreticiOdemesi {

    private final IUreticiKayitlari ureticiler;
    private final IKantarFisiKayitlari fisler;
    private final IFisFiyatiKayitlari fisFiyatlari;
    private final IKesintiParametresiKayitlari kesintiler;
    private final AvansDurumu avansDurumu;
    private final IOdemeKayitlari odemeler;
    private final Clock saat;
    private final ICalismaBirimi birim;

    /** @param birim ödeme ve fişlerin "Ödemeye Hazır" olması tek işlemde yazılır (K43) */
    public UreticiOdemesi(IUreticiKayitlari ureticiler, IKantarFisiKayitlari fisler, IFisFiyatiKayitlari fisFiyatlari,
            IKesintiParametresiKayitlari kesintiler, AvansDurumu avansDurumu, IOdemeKayitlari odemeler, Clock saat,
            ICalismaBirimi birim) {
        this.ureticiler = Objects.requireNonNull(ureticiler, "ureticiler");
        this.fisler = Objects.requireNonNull(fisler, "fisler");
        this.fisFiyatlari = Objects.requireNonNull(fisFiyatlari, "fisFiyatlari");
        this.kesintiler = Objects.requireNonNull(kesintiler, "kesintiler");
        this.avansDurumu = Objects.requireNonNull(avansDurumu, "avansDurumu");
        this.odemeler = Objects.requireNonNull(odemeler, "odemeler");
        this.saat = Objects.requireNonNull(saat, "saat");
        this.birim = Objects.requireNonNull(birim, "birim");
    }

    /** Üreticinin henüz ödenmemiş, fiyatlandırılmış fişleri (tartım sırasıyla). */
    public List<KantarFisi> odenecekFisler(long ureticiId) {
        return fisler.ureticininFisleri(ureticiId).stream()
                .filter(f -> f.durum() == FisDurumu.FIYATLANDI)
                .toList();
    }

    /**
     * Henüz fiyatlandırılmamış (kalite ya da fiyat bekleyen) fişler: bu ödemeye girmez, bekler.
     * Olmayan üretici için boş liste değil {@code URETICI_BULUNAMADI} (K46).
     */
    public List<KantarFisi> odemeyeGirmeyenFisler(long ureticiId) {
        ureticiKayitli(ureticiId);
        return fisler.ureticininFisleri(ureticiId).stream()
                .filter(f -> f.durum().fiyatBekliyor())
                .toList();
    }

    /**
     * Kaydetmeden döküm (ekrandaki önizleme). Aynı denetimlerden geçer.
     *
     * @throws IsKuraliIhlali üretici yoksa, ödenecek fiş yoksa ya da kesintiler brütü aşarsa
     */
    public OdemeDokumu onizle(long ureticiId) {
        return hesapla(ureticiId, odenecek(ureticiId));
    }

    /** @throws IsKuraliIhlali bir kural çiğnenirse; bu durumda hiçbir şey kaydedilmez */
    public OdemeSonucu kaydet(long ureticiId) {
        return birim.tekIslemde(() -> kaydetIslemde(ureticiId));
    }

    private OdemeSonucu kaydetIslemde(long ureticiId) {
        List<KantarFisi> odenecek = odenecek(ureticiId);
        OdemeDokumu d = hesapla(ureticiId, odenecek);
        LocalDateTime simdi = LocalDateTime.now(saat).truncatedTo(ChronoUnit.SECONDS);
        List<KantarFisi> ilerlemis = odenecek.stream()
                .map(f -> FisDurumGecisi.gecir(f, FisDurumu.ODEMEYE_HAZIR, simdi))
                .toList();
        Odeme odeme = new Odeme(odemeler.yeniId(), ureticiId, d.odemeTarihi(),
                odenecek.stream().map(KantarFisi::id).toList(), d.odemeBrutu(), d.kesintiler(),
                d.avansMahsuplari(), d.netOdeme());

        odemeler.ekle(odeme);
        ilerlemis.forEach(fisler::guncelle);
        return new OdemeSonucu(odeme, ilerlemis);
    }

    private void ureticiKayitli(long ureticiId) {
        if (ureticiler.bul(ureticiId).isEmpty()) {
            throw new IsKuraliIhlali(IsKuraliKodu.URETICI_BULUNAMADI, "Üretici #" + ureticiId + " kayıtlı değil.");
        }
    }

    private List<KantarFisi> odenecek(long ureticiId) {
        ureticiKayitli(ureticiId);
        List<KantarFisi> l = odenecekFisler(ureticiId);
        if (l.isEmpty()) {
            throw new IsKuraliIhlali(IsKuraliKodu.ODENECEK_FIS_YOK,
                    "Üretici #" + ureticiId + " için ödenecek (fiyatlandırılmış) fiş yok.");
        }
        return l;
    }

    private OdemeDokumu hesapla(long ureticiId, List<KantarFisi> odenecek) {
        List<FisTutari> tutarlar = odenecek.stream()
                .map(f -> new FisTutari(f.id(), fisFiyatlari.fisinFiyati(f.id())
                        .orElseThrow(() -> new IllegalStateException("Fiş #" + f.id() + " 'Fiyatlandı' ama fiyatı yok."))
                        .tutar()))
                .toList();
        return OdemeHesaplayici.hesapla(tutarlar, LocalDate.now(saat), kesintiler.hepsi(),
                avansDurumu.acikAvanslar(ureticiId));
    }
}
