package siirtfistik.cekirdek.isakislari;

import java.util.List;
import java.util.Objects;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.hesaplayicilar.AcikAvans;
import siirtfistik.cekirdek.kayitlar.IAvansKayitlari;
import siirtfistik.cekirdek.kayitlar.IOdemeKayitlari;
import siirtfistik.cekirdek.kayitlar.IUreticiKayitlari;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.Avans;
import siirtfistik.cekirdek.model.Odeme;

/**
 * Üreticinin avans durumu (Gİ-12, Gİ-16; K38, K39): her avansın kalanı =
 * avans tutarı − önceki ödemelerde ondan mahsup edilenler. Mahsup edilen
 * tutar avansta saklanmaz, ödemelerin {@code avansMahsuplari}'ndan çıkar.
 *
 * <p>Olmayan üretici için "0 TL" denmez, {@code URETICI_BULUNAMADI} bildirilir:
 * "yok" ≠ 0 (K41, K46).
 */
public final class AvansDurumu {

    private final IUreticiKayitlari ureticiler;
    private final IAvansKayitlari avanslar;
    private final IOdemeKayitlari odemeler;

    public AvansDurumu(IUreticiKayitlari ureticiler, IAvansKayitlari avanslar, IOdemeKayitlari odemeler) {
        this.ureticiler = Objects.requireNonNull(ureticiler, "ureticiler");
        this.avanslar = Objects.requireNonNull(avanslar, "avanslar");
        this.odemeler = Objects.requireNonNull(odemeler, "odemeler");
    }

    /** Kalanı sıfırdan büyük avanslar, veriliş tarihine göre (en eski başta). */
    public List<AcikAvans> acikAvanslar(long ureticiId) {
        ureticiKayitli(ureticiId);
        List<Odeme> gecmis = odemeler.ureticininOdemeleri(ureticiId);
        return avanslar.ureticininAvanslari(ureticiId).stream()
                .map(a -> new AcikAvans(a.id(), a.verilisTarihi(), a.tutar().cikar(mahsupEdilen(a, gecmis))))
                .filter(a -> a.kalan().buyuktur(Para.SIFIR))
                .toList();
    }

    public Para acikAvansToplami(long ureticiId) {
        return Para.hepsiniTopla(acikAvanslar(ureticiId).stream().map(AcikAvans::kalan).toList());
    }

    /** Bu üreticinin avanslarından bugüne kadar mahsup edilen toplam. */
    public Para mahsupEdilenToplam(long ureticiId) {
        ureticiKayitli(ureticiId);
        return Para.hepsiniTopla(odemeler.ureticininOdemeleri(ureticiId).stream()
                .flatMap(o -> o.avansMahsuplari().stream())
                .map(Odeme.AvansMahsubu::tutar)
                .toList());
    }

    private void ureticiKayitli(long ureticiId) {
        if (ureticiler.bul(ureticiId).isEmpty()) {
            throw new IsKuraliIhlali(IsKuraliKodu.URETICI_BULUNAMADI, "Üretici #" + ureticiId + " kayıtlı değil.");
        }
    }

    private static Para mahsupEdilen(Avans a, List<Odeme> gecmis) {
        return Para.hepsiniTopla(gecmis.stream()
                .flatMap(o -> o.avansMahsuplari().stream())
                .filter(m -> m.avansId() == a.id())
                .map(Odeme.AvansMahsubu::tutar)
                .toList());
    }
}
