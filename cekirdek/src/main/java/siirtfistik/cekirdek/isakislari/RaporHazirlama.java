package siirtfistik.cekirdek.isakislari;

import java.util.List;
import java.util.Objects;
import siirtfistik.cekirdek.hesaplayicilar.Donem;
import siirtfistik.cekirdek.hesaplayicilar.GunlukAlimHesaplayici;
import siirtfistik.cekirdek.hesaplayicilar.GunlukAlimOzeti;
import siirtfistik.cekirdek.hesaplayicilar.KesintiOzeti;
import siirtfistik.cekirdek.hesaplayicilar.KesintiOzetiHesaplayici;
import siirtfistik.cekirdek.hesaplayicilar.RaporTeslimati;
import siirtfistik.cekirdek.hesaplayicilar.UreticiDokumu;
import siirtfistik.cekirdek.hesaplayicilar.UreticiDokumuHesaplayici;
import siirtfistik.cekirdek.kayitlar.IAvansKayitlari;
import siirtfistik.cekirdek.kayitlar.IFisFiyatiKayitlari;
import siirtfistik.cekirdek.kayitlar.IKaliteAnaliziKayitlari;
import siirtfistik.cekirdek.kayitlar.IKantarFisiKayitlari;
import siirtfistik.cekirdek.kayitlar.IOdemeKayitlari;
import siirtfistik.cekirdek.kayitlar.IUreticiKayitlari;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.FisFiyati;
import siirtfistik.cekirdek.model.KaliteAnalizi;
import siirtfistik.cekirdek.model.KantarFisi;

/**
 * Raporları hazırlar (Gİ-21; K41): kayıtları okur, saf hesaplayıcıları çağırır.
 * Hiçbir şey yazmaz. Dönem denetimi {@link Donem}'de (RAPOR_TARIHLERI_GECERSIZ).
 * Hangi raporların istendiği AÇIK (S13); bu üçü kullanıcı kararıyla (2026-12-18).
 */
public final class RaporHazirlama {

    private final IUreticiKayitlari ureticiler;
    private final IKantarFisiKayitlari fisler;
    private final IKaliteAnaliziKayitlari analizler;
    private final IFisFiyatiKayitlari fisFiyatlari;
    private final IAvansKayitlari avanslar;
    private final IOdemeKayitlari odemeler;

    public RaporHazirlama(IUreticiKayitlari ureticiler, IKantarFisiKayitlari fisler, IKaliteAnaliziKayitlari analizler,
            IFisFiyatiKayitlari fisFiyatlari, IAvansKayitlari avanslar, IOdemeKayitlari odemeler) {
        this.ureticiler = Objects.requireNonNull(ureticiler, "ureticiler");
        this.fisler = Objects.requireNonNull(fisler, "fisler");
        this.analizler = Objects.requireNonNull(analizler, "analizler");
        this.fisFiyatlari = Objects.requireNonNull(fisFiyatlari, "fisFiyatlari");
        this.avanslar = Objects.requireNonNull(avanslar, "avanslar");
        this.odemeler = Objects.requireNonNull(odemeler, "odemeler");
    }

    /** @throws IsKuraliIhlali üretici yoksa */
    public UreticiDokumu ureticiDokumu(long ureticiId, Donem donem) {
        if (ureticiler.bul(ureticiId).isEmpty()) {
            throw new IsKuraliIhlali(IsKuraliKodu.URETICI_BULUNAMADI, "Üretici #" + ureticiId + " kayıtlı değil.");
        }
        return UreticiDokumuHesaplayici.hesapla(ureticiId, donem, teslimatlar(fisler.ureticininFisleri(ureticiId)),
                avanslar.ureticininAvanslari(ureticiId), odemeler.ureticininOdemeleri(ureticiId));
    }

    public GunlukAlimOzeti gunlukAlim(Donem donem) {
        return GunlukAlimHesaplayici.hesapla(donem, teslimatlar(fisler.hepsi()));
    }

    public KesintiOzeti kesintiOzeti(Donem donem) {
        return KesintiOzetiHesaplayici.hesapla(donem, odemeler.hepsi());
    }

    private List<RaporTeslimati> teslimatlar(List<KantarFisi> l) {
        return l.stream().map(f -> new RaporTeslimati(f.id(), f.ureticiId(), f.tartimZamani().toLocalDate(), f.durum(),
                f.tartimNeti(),
                analizler.fisinAnalizi(f.id()).map(KaliteAnalizi::kaliteSinifiKodu),
                analizler.fisinAnalizi(f.id()).map(KaliteAnalizi::net),
                fisFiyatlari.fisinFiyati(f.id()).map(FisFiyati::tutar))).toList();
    }
}
