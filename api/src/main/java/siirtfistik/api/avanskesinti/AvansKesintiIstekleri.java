package siirtfistik.api.avanskesinti;

/**
 * Avans ve kesinti formlarının gövdeleri. Alanlar metin: okuma ve biçim
 * hatası 400 ile alanına döner (K33); iş kuralları cekirdek'te.
 */
final class AvansKesintiIstekleri {

    private AvansKesintiIstekleri() {
    }

    /** @param tutar TL, ör. "6000" ya da "4000,50" — yalnızca nakit (VARSAYIM S18) */
    record AvansIstegi(Long ureticiId, String verilisTarihi, String tutar) {
    }

    /** @param bitis boşsa süresiz */
    record KesintiIstegi(String tur, String oran, String baslangic, String bitis) {
    }

    record BitirIstegi(String bitis) {
    }

    record OnizlemeIstegi(String brut, String tarih) {
    }
}
