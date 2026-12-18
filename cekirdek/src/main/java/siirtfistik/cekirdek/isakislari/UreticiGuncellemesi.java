package siirtfistik.cekirdek.isakislari;

import java.util.Objects;
import siirtfistik.cekirdek.model.Uretici;

/** Güncellemenin sonucu: eski ve yeni kayıt (işlem özetindeki "eski → yeni" için; K47). */
public record UreticiGuncellemesi(Uretici eski, Uretici yeni) {

    public UreticiGuncellemesi {
        Objects.requireNonNull(eski, "eski");
        Objects.requireNonNull(yeni, "yeni");
    }
}
