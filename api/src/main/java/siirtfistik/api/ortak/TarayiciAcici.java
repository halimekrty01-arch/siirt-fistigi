package siirtfistik.api.ortak;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * Paketlenmiş uygulama açılınca (K53): adresleri pencereye yazar ve varsayılan
 * tarayıcıda uygulamayı açar. Yalnızca {@code siirtfistik.tarayici-ac=true}
 * iken çalışır (paketleyici bunu verir); testlerde ve geliştirmede kapalıdır.
 *
 * <p>Aynı ağdaki başka bir cihaz (hocanın bilgisayarı, telefon) için yerel ağ
 * adresleri de yazılır. Tarayıcı açılamazsa uygulama yine çalışır; adres
 * pencerede durur.
 *
 * <p>Paket kipinde iki durum daha ({@link #paketKipi}): uygulama zaten açıksa
 * ikinci çift tıklama yeni sunucu açmaz, açık olanı tarayıcıda gösterir
 * ({@link #zatenAciksaGoster}); açılış başarısız olursa pencere hemen
 * kapanmaz, mesaj okunabilsin diye bekler ({@link #hatayiGosterVeBekle}).
 */
@Component
@ConditionalOnProperty(name = "siirtfistik.tarayici-ac", havingValue = "true")
public class TarayiciAcici implements ApplicationListener<ApplicationReadyEvent> {

    private static final Logger GUNLUK = LoggerFactory.getLogger(TarayiciAcici.class);

    private final Environment ortam;

    TarayiciAcici(Environment ortam) {
        this.ortam = ortam;
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent olay) {
        String port = ortam.getProperty("local.server.port", "8080");
        String adres = "http://localhost:" + port;
        StringBuilder metin = new StringBuilder()
                .append(System.lineSeparator())
                .append("=================================================================").append(System.lineSeparator())
                .append("  Siirt Fistigi Alim ve Uretici Odeme Sistemi calisiyor").append(System.lineSeparator())
                .append("  Bu bilgisayarda:      ").append(adres).append(System.lineSeparator());
        for (String ag : yerelAgAdresleri()) {
            metin.append("  Ayni agdaki cihazlar: http://").append(ag).append(':').append(port).append(System.lineSeparator());
        }
        metin.append("  Kapatmak icin bu pencereyi kapatin.").append(System.lineSeparator())
                .append("=================================================================");
        // Konsol kod sayfası Türkçe karakterleri bozabildiği için metin ASCII.
        GUNLUK.info("{}", metin);
        tarayicidaAc(adres);
    }

    /** Komut satırı ({@code --ad=deger}) önce, sonra sistem ayarı ({@code -Dad=deger}). */
    private static String ayar(String[] argumanlar, String ad, String varsayilan) {
        String deger = System.getProperty(ad, varsayilan);
        for (String a : argumanlar) {
            if (a.startsWith("--" + ad + "=")) {
                deger = a.substring(ad.length() + 3);
            }
        }
        return deger;
    }

    /** Paketlenmiş uygulama olarak mı açıldı? ({@code siirtfistik.tarayici-ac=true}) */
    public static boolean paketKipi(String[] argumanlar) {
        return "true".equals(ayar(argumanlar, "siirtfistik.tarayici-ac", "false"));
    }

    /**
     * Aynı portta bu uygulama zaten cevap veriyorsa onu tarayıcıda açar ve
     * {@code true} döner; o zaman yeni sunucu başlatılmaz.
     */
    public static boolean zatenAciksaGoster(String[] argumanlar) {
        String adres = "http://localhost:" + ayar(argumanlar, "server.port", "8080");
        try (HttpClient istemci = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(1)).build()) {
            HttpResponse<String> yanit = istemci.send(
                    HttpRequest.newBuilder(URI.create(adres + "/api/durum")).timeout(Duration.ofSeconds(2)).build(),
                    HttpResponse.BodyHandlers.ofString());
            if (yanit.statusCode() != 200 || !yanit.body().contains("calisiyor")) {
                return false;
            }
        } catch (IOException e) {
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
        System.out.println("Uygulama zaten acik; tarayicida gosteriliyor: " + adres);
        tarayicidaAc(adres);
        bekle(4);
        return true;
    }

    /** Açılış başarısızsa: mesajı yazar ve pencere kapanmadan önce bekler. */
    public static void hatayiGosterVeBekle(RuntimeException hata) {
        System.out.println();
        System.out.println("Uygulama baslatilamadi: " + hata.getMessage());
        System.out.println("Port baska bir programca kullaniliyor olabilir (BENI_OKU.txt).");
        System.out.println("Bu pencere 60 saniye sonra kapanacak.");
        bekle(60);
    }

    private static void bekle(int saniye) {
        try {
            Thread.sleep(Duration.ofSeconds(saniye));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void tarayicidaAc(String adres) {
        String isletim = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        List<String> komut = isletim.contains("win")
                ? List.of("rundll32", "url.dll,FileProtocolHandler", adres)
                : isletim.contains("mac") ? List.of("open", adres) : List.of("xdg-open", adres);
        try {
            new ProcessBuilder(komut).start();
        } catch (IOException e) {
            GUNLUK.warn("Tarayici acilamadi; adresi elle acin: {}", adres);
        }
    }

    /** Bu bilgisayarın yerel ağdaki IPv4 adresleri (döngü ve kapalı arayüzler hariç). */
    private static List<String> yerelAgAdresleri() {
        List<String> adresler = new ArrayList<>();
        try {
            for (NetworkInterface arayuz : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!arayuz.isUp() || arayuz.isLoopback() || arayuz.isVirtual()) {
                    continue;
                }
                for (InetAddress a : Collections.list(arayuz.getInetAddresses())) {
                    if (a instanceof Inet4Address && a.isSiteLocalAddress()) {
                        adresler.add(a.getHostAddress());
                    }
                }
            }
        } catch (SocketException e) {
            // Ağ bilgisi alınamazsa yalnız localhost adresi yazılır.
        }
        return adresler;
    }
}
