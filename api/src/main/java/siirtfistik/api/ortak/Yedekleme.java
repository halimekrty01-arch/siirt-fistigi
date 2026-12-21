package siirtfistik.api.ortak;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import siirtfistik.veri.sqlite.SqliteYedekleme;

/**
 * Veritabanı yedekleri (K56, GİO-05: "günlük yedek; geri yükleme ≤ 1 saat").
 *
 * <ul>
 *   <li><b>Günlük otomatik yedek:</b> saatte bir bakılır; bugünün yedeği
 *       yoksa {@code yedekler/siirtfistik-YYYY-AA-GG.db} yazılır. Gün,
 *       uygulamanın saatinden (K7, K49). En yeni {@code saklanan} (varsayılan
 *       7) dosya tutulur, eskiler silinir — VARSAYIM (DOĞRULANMALI), S37.</li>
 *   <li><b>Anlık yedek:</b> Yönetici istediği an indirir (yeni dosya,
 *       saklanmaz).</li>
 * </ul>
 *
 * <p>Klasör varsayılanı veritabanı dosyasının yanındaki {@code yedekler/}.
 * Bellek içi veritabanında (testler) otomatik yedek yoktur. Geri yükleme
 * uygulama kapalıyken dosya değiştirerek yapılır (çalışırken asıl dosyanın
 * altından çekmek veri kaybına yol açar); adımlar
 * {@code docs/CALISTIRMA_VE_DAGITIM.md}'de.
 */
@Component
@EnableScheduling
public class Yedekleme {

    /** Otomatik yedek adı; indirme adresinde yalnızca bu biçim kabul edilir (klasör dışına çıkılamaz). */
    static final Pattern GUNLUK_AD = Pattern.compile("siirtfistik-\\d{4}-\\d{2}-\\d{2}\\.db");

    public record YedekDosyasi(String ad, long boyutBayt, LocalDateTime zaman) {
    }

    private static final Logger GUNLUK = LoggerFactory.getLogger(Yedekleme.class);

    private final DataSource ds;
    private final Clock saat;
    private final Optional<Path> klasor;
    private final int saklanan;

    Yedekleme(DataSource ds, Clock saat,
            @Value("${siirtfistik.veritabani:siirtfistik.db}") String veritabani,
            @Value("${siirtfistik.yedek-klasoru:}") String yedekKlasoru,
            @Value("${siirtfistik.otomatik-yedek:true}") boolean otomatik,
            @Value("${siirtfistik.yedek-sayisi:7}") int saklanan) {
        this.ds = ds;
        this.saat = saat;
        this.saklanan = Math.max(1, saklanan);
        if (!otomatik || Yapilandirma.BELLEK.equals(veritabani)) {
            this.klasor = Optional.empty();
        } else if (!yedekKlasoru.isBlank()) {
            this.klasor = Optional.of(Path.of(yedekKlasoru).toAbsolutePath());
        } else {
            Path ust = Path.of(veritabani).toAbsolutePath().getParent();
            this.klasor = Optional.of((ust == null ? Path.of("") : ust).resolve("yedekler"));
        }
    }

    public Optional<Path> klasor() {
        return klasor;
    }

    public int saklanan() {
        return saklanan;
    }

    /** Saatte bir; ilk bakış açılıştan bir dakika sonra (açılışı yavaşlatmaz). */
    @Scheduled(initialDelayString = "PT1M", fixedDelayString = "PT1H")
    void zamanliGorev() {
        try {
            gunlukYedekAl();
        } catch (RuntimeException e) {
            GUNLUK.error("Günlük yedek alınamadı", e);
        }
    }

    /** Bugünün yedeği yoksa alır, sonra eskileri temizler. Alındıysa dosyayı döner. */
    public Optional<Path> gunlukYedekAl() {
        if (klasor.isEmpty()) {
            return Optional.empty();
        }
        Path hedef = klasor.get().resolve("siirtfistik-" + LocalDate.now(saat) + ".db");
        Optional<Path> alinan = Optional.empty();
        if (!Files.exists(hedef)) {
            Path gecici = hedef.resolveSibling(hedef.getFileName() + ".yaziliyor");
            sil(gecici);
            SqliteYedekleme.yedekAl(ds, gecici);
            try {
                Files.move(gecici, hedef);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            alinan = Optional.of(hedef);
        }
        eskileriSil();
        return alinan;
    }

    /** Klasördeki otomatik yedekler, en yeni başta. */
    public List<YedekDosyasi> liste() {
        if (klasor.isEmpty() || !Files.isDirectory(klasor.get())) {
            return List.of();
        }
        try (Stream<Path> dosyalar = Files.list(klasor.get())) {
            return dosyalar.filter(p -> GUNLUK_AD.matcher(p.getFileName().toString()).matches())
                    .sorted(Comparator.comparing((Path p) -> p.getFileName().toString()).reversed())
                    .map(this::bilgi)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Adı verilen otomatik yedek; ad biçime uymuyorsa ya da dosya yoksa boş. */
    public Optional<Path> bul(String ad) {
        if (klasor.isEmpty() || !GUNLUK_AD.matcher(ad).matches()) {
            return Optional.empty();
        }
        Path p = klasor.get().resolve(ad);
        return Files.isRegularFile(p) ? Optional.of(p) : Optional.empty();
    }

    /** Şu anki verinin kopyası (geçici dosyada); çağıran okuyup siler. */
    public Path anlikYedek() {
        try {
            Path gecici = Files.createTempFile("siirtfistik-yedek-", ".db");
            Files.delete(gecici);
            SqliteYedekleme.yedekAl(ds, gecici);
            return gecici;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void eskileriSil() {
        List<YedekDosyasi> hepsi = liste();
        hepsi.stream().skip(saklanan).forEach(y -> sil(klasor.get().resolve(y.ad())));
    }

    private YedekDosyasi bilgi(Path p) {
        try {
            Instant degisme = Files.getLastModifiedTime(p).toInstant();
            ZoneId bolge = saat.getZone();
            return new YedekDosyasi(p.getFileName().toString(), Files.size(p), LocalDateTime.ofInstant(degisme, bolge));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void sil(Path p) {
        try {
            Files.deleteIfExists(p);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
