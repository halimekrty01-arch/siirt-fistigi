package siirtfistik.api.ortak;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import siirtfistik.api.oturum.Yetki;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.kurallar.YetkiliIslem;

/**
 * Yedekler (K56). Hepsi Yönetici ister, ayar kapalıyken de ({@code herZaman}):
 * yedekte üreticilerin kimlik ve IBAN bilgileri açık durur (S21).
 * İndirmeler İşlem Günlüğü'ne yazılır (kim, ne zaman veriyi dışarı aldı).
 */
@RestController
class YedekController {

    record YedekDurumu(boolean otomatik, String klasor, int saklanan, List<Yedekleme.YedekDosyasi> yedekler) {
    }

    private static final MediaType SQLITE = MediaType.parseMediaType("application/vnd.sqlite3");
    private static final DateTimeFormatter DOSYA_ZAMANI = DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss");

    private final Yedekleme yedekleme;
    private final IslemGunlugu gunluk;
    private final Clock saat;

    YedekController(Yedekleme yedekleme, IslemGunlugu gunluk, Clock saat) {
        this.yedekleme = yedekleme;
        this.gunluk = gunluk;
        this.saat = saat;
    }

    @GetMapping("/api/yedekler")
    @Yetki(value = YetkiliIslem.YEDEKLEME, herZaman = true)
    YedekDurumu durum() {
        return new YedekDurumu(yedekleme.klasor().isPresent(),
                yedekleme.klasor().map(Path::toString).orElse(null), yedekleme.saklanan(), yedekleme.liste());
    }

    /** Şu anki verinin kopyası; dosya adı indirme zamanını taşır. */
    @GetMapping("/api/yedekler/simdi")
    @Yetki(value = YetkiliIslem.YEDEKLEME, herZaman = true)
    ResponseEntity<byte[]> simdi() {
        Path gecici = yedekleme.anlikYedek();
        try {
            byte[] icerik = Files.readAllBytes(gecici);
            String ad = "siirtfistik-" + LocalDateTime.now(saat).format(DOSYA_ZAMANI) + ".db";
            kaydet("ANLIK_YEDEK_INDIRILDI", ad, icerik.length);
            return dosya(ad, icerik);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } finally {
            try {
                Files.deleteIfExists(gecici);
            } catch (IOException e) {
                // geçici dosya; işletim sistemi temizler
            }
        }
    }

    @GetMapping("/api/yedekler/{ad}")
    @Yetki(value = YetkiliIslem.YEDEKLEME, herZaman = true)
    ResponseEntity<byte[]> indir(@PathVariable String ad) {
        Path p = yedekleme.bul(ad).orElseThrow(() ->
                new KayitBulunamadi(IsKuraliKodu.YEDEK_BULUNAMADI, "Bu adla yedek yok: " + ad));
        try {
            byte[] icerik = Files.readAllBytes(p);
            kaydet("YEDEK_INDIRILDI", ad, icerik.length);
            return dosya(ad, icerik);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void kaydet(String islem, String ad, long boyut) {
        gunluk.ekle(new IslemOzeti(LocalDateTime.now(saat), "Yedek", islem, 0,
                List.of(new IslemOzeti.AlanDegeri("dosya", ad), new IslemOzeti.AlanDegeri("boyutBayt", Long.toString(boyut))),
                List.of("Yalnız Yönetici (S21: yedekte kişisel veri var)", "Tutarlı anlık kopya (VACUUM INTO)")));
    }

    private static ResponseEntity<byte[]> dosya(String ad, byte[] icerik) {
        return ResponseEntity.ok()
                .contentType(SQLITE)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(ad).build().toString())
                .body(icerik);
    }
}
