package siirtfistik.cekirdek.kurallar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import siirtfistik.cekirdek.model.Rol;

/** Yetki tablosu (S22 VARSAYIM): tablo eksiksiz ve beklenen hücreler doğru. */
class YetkiKuraliTest {

    @Test
    void bekci_herRolunTablodaSatiriVar() {
        assertEquals(EnumSet.allOf(Rol.class), Set.copyOf(YetkiKurali.tanimliRoller()),
                "Yeni bir rol eklendi ama YetkiKurali tablosuna satırı yazılmadı");
    }

    @Test
    void bekci_herIslemiEnAzBirRolYapabilir() {
        for (YetkiliIslem islem : YetkiliIslem.values()) {
            assertFalse(YetkiKurali.yapabilenRoller(islem).isEmpty(), islem + " işlemini kimse yapamıyor");
        }
    }

    @Test
    void yonetici_herSeyiYapar() {
        assertEquals(List.of(YetkiliIslem.values()), YetkiKurali.izinliIslemler(Rol.YONETICI));
    }

    @Test
    void depoSorumlusu_yalnizcaOkur() {
        assertTrue(YetkiKurali.izinliIslemler(Rol.DEPO_SORUMLUSU).isEmpty());
    }

    @ParameterizedTest(name = "{0} {1} → {2}")
    @CsvSource({
        "KANTAR_GOREVLISI, KANTAR_TARTIMI, true",
        "KANTAR_GOREVLISI, URETICI_KAYDI, true",
        "KANTAR_GOREVLISI, FIYAT_GIRISI, false",
        "KANTAR_GOREVLISI, KALITE_ANALIZI, false",
        "KALITE_KONTROLCU, KALITE_ANALIZI, true",
        "KALITE_KONTROLCU, KANTAR_TARTIMI, false",
        "MUHASEBE, FIYAT_GIRISI, true",
        "MUHASEBE, ODEME_KAYDI, true",
        "MUHASEBE, AVANS_KAYDI, true",
        "MUHASEBE, KANTAR_TARTIMI, false",
        "MUHASEBE, KALITE_ANALIZI, false",
        "DEPO_SORUMLUSU, ODEME_KAYDI, false",
        "YONETICI, KULLANICI_YONETIMI, true",
        "MUHASEBE, KULLANICI_YONETIMI, false",
        "KANTAR_GOREVLISI, KULLANICI_YONETIMI, false",
        "YONETICI, YEDEKLEME, true",
        "MUHASEBE, YEDEKLEME, false",
        "DEPO_SORUMLUSU, YEDEKLEME, false",
    })
    void tablo(Rol rol, YetkiliIslem islem, boolean izinli) {
        assertEquals(izinli, YetkiKurali.izinliMi(rol, islem));
    }

    @Test
    void yapabilenRoller_kantarTartimi() {
        assertEquals(List.of(Rol.KANTAR_GOREVLISI, Rol.YONETICI), YetkiKurali.yapabilenRoller(YetkiliIslem.KANTAR_TARTIMI));
    }
}
