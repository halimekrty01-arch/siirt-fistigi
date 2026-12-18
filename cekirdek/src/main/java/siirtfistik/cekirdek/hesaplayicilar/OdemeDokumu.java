package siirtfistik.cekirdek.hesaplayicilar;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.model.Odeme.AvansMahsubu;
import siirtfistik.cekirdek.model.Odeme.KesintiSatiri;

/**
 * {@link OdemeHesaplayici}'nın sonucu: K16 zincirinin her halkası ayrı satır (Gİ-15).
 * fiş tutarları → ödeme brütü → kesintiler → net alacak → avans mahsupları → net ödeme.
 */
public record OdemeDokumu(
        LocalDate odemeTarihi,
        List<FisTutari> fisler,
        Para odemeBrutu,
        List<KesintiSatiri> kesintiler,
        Para kesintiToplami,
        Para netAlacak,
        List<AvansMahsubu> avansMahsuplari,
        Para mahsupToplami,
        Para netOdeme) {

    public OdemeDokumu {
        Objects.requireNonNull(odemeTarihi, "odemeTarihi");
        Objects.requireNonNull(odemeBrutu, "odemeBrutu");
        Objects.requireNonNull(kesintiToplami, "kesintiToplami");
        Objects.requireNonNull(netAlacak, "netAlacak");
        Objects.requireNonNull(mahsupToplami, "mahsupToplami");
        Objects.requireNonNull(netOdeme, "netOdeme");
        fisler = List.copyOf(Objects.requireNonNull(fisler, "fisler"));
        kesintiler = List.copyOf(Objects.requireNonNull(kesintiler, "kesintiler"));
        avansMahsuplari = List.copyOf(Objects.requireNonNull(avansMahsuplari, "avansMahsuplari"));
    }
}
