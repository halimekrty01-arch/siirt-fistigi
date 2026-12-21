package siirtfistik.api.ortak;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Bekçi (K45): {@code docs/API_SOZLESMESI.md} kodla eşit kalır.
 *
 * <ul>
 *   <li>Spring'e kayıtlı her {@code /api} uç noktası (yöntem + adres) belgede bir
 *       satırdır; belgedeki her satır da kodda vardır.</li>
 *   <li>{@link IsKuraliKodu}'nun her değeri hata kodları tablosundadır; tablodaki
 *       {@code alan} sütunu {@link HataYakalayici#alan} ile aynıdır.</li>
 *   <li>Makinece okunabilir sözleşme {@code docs/openapi.json} (belgeden üretilir,
 *       {@code npm run openapi}) da aynı uç noktaları ve aynı hata kodlarını taşır.</li>
 * </ul>
 *
 * Kırılırsa yapılacak iş: belgeyi koda göre güncellemek (ya da kod yanlışsa
 * kodu düzeltmek). Hata mesajı eksik ve fazla satırları ayrı ayrı listeler.
 */
@SpringBootTest
class ApiSozlesmesiTest {

    /** Uç nokta satırı: {@code | GET | `/api/...` | ...}. */
    private static final Pattern UC_NOKTA = Pattern.compile("^\\| (GET|POST|PUT|PATCH|DELETE) \\| `(/api[^`]*)` \\|",
            Pattern.MULTILINE);

    /** Hata kodu satırı: {@code | `KOD` | 422 | `alan` ya da — | ...}. */
    private static final Pattern HATA_KODU = Pattern.compile("^\\| `([A-Z_]+)` \\| (\\d{3}) \\| (?:`(\\w+)`|—) \\|",
            Pattern.MULTILINE);

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping eslemeler;

    private static String belge() throws IOException {
        return Files.readString(docs("API_SOZLESMESI.md"), StandardCharsets.UTF_8);
    }

    /** Maven api modülünü api/ klasöründe çalıştırır; IDE proje kökünde. */
    private static Path docs(String ad) {
        return Files.exists(Path.of("../docs", ad)) ? Path.of("../docs", ad) : Path.of("docs", ad);
    }

    private TreeSet<String> koddakiUcNoktalar() {
        TreeSet<String> kodda = new TreeSet<>();
        for (RequestMappingInfo bilgi : eslemeler.getHandlerMethods().keySet()) {
            for (String adres : bilgi.getPatternValues()) {
                if (adres.startsWith("/api")) {
                    bilgi.getMethodsCondition().getMethods().forEach(y -> kodda.add(y.name() + " " + adres));
                }
            }
        }
        return kodda;
    }

    @Test
    void openapiJson_ayniUcNoktalar_ayniHataKodlari() throws IOException {
        JsonNode sozlesme = JsonMapper.builder().build().readTree(Files.readString(docs("openapi.json"), StandardCharsets.UTF_8));

        TreeSet<String> sozlesmede = new TreeSet<>();
        for (Map.Entry<String, JsonNode> adres : sozlesme.get("paths").properties()) {
            for (Map.Entry<String, JsonNode> yontem : adres.getValue().properties()) {
                sozlesmede.add(yontem.getKey().toUpperCase(java.util.Locale.ROOT) + " " + adres.getKey());
            }
        }
        TreeSet<String> kodda = koddakiUcNoktalar();
        assertEquals(new TreeSet<>(), fark(kodda, sozlesmede),
                "Kodda olup docs/openapi.json'da olmayan uç noktalar (belgeyi güncelleyip `npm run openapi`)");
        assertEquals(new TreeSet<>(), fark(sozlesmede, kodda), "docs/openapi.json'da olup kodda olmayan uç noktalar");

        TreeSet<String> enumda = new TreeSet<>();
        sozlesme.at("/components/schemas/HataYaniti/properties/kod/enum").forEach(k -> enumda.add(k.asString()));
        TreeSet<String> beklenen = new TreeSet<>(Set.of("GECERSIZ_ISTEK", "KAYIT_CAKISMASI", "BEKLENMEYEN_HATA",
                "GIRIS_BASARISIZ", "OTURUM_GEREKLI", "YETKI_YOK", "COK_FAZLA_DENEME"));
        for (IsKuraliKodu kod : IsKuraliKodu.values()) {
            beklenen.add(kod.name());
        }
        assertEquals(beklenen, enumda, "docs/openapi.json'daki hata kodları IsKuraliKodu + yedi ortak kod olmalı");
    }

    @Test
    void herUcNoktaBelgede_belgedekiHerUcNoktaKodda() throws IOException {
        TreeSet<String> kodda = koddakiUcNoktalar();

        TreeSet<String> belgede = new TreeSet<>();
        Matcher m = UC_NOKTA.matcher(belge());
        while (m.find()) {
            belgede.add(m.group(1) + " " + m.group(2));
        }

        assertEquals(new TreeSet<>(), fark(kodda, belgede),
                "Kodda olup docs/API_SOZLESMESI.md'de olmayan uç noktalar (belgeye ekleyin)");
        assertEquals(new TreeSet<>(), fark(belgede, kodda),
                "Belgede olup kodda olmayan uç noktalar (belgeden çıkarın ya da adresi düzeltin)");
    }

    @Test
    void herHataKoduBelgede_alanVeDurumKodlaAyni() throws IOException {
        Map<String, String> belgede = new TreeMap<>();
        Matcher m = HATA_KODU.matcher(belge());
        while (m.find()) {
            assertEquals("422", m.group(2), m.group(1) + ": iş kuralı ihlali 422 döner (HataYakalayici)");
            belgede.put(m.group(1), m.group(3) == null ? "—" : m.group(3));
        }

        Map<String, String> kodda = new TreeMap<>();
        for (IsKuraliKodu kod : IsKuraliKodu.values()) {
            String alan = HataYakalayici.alan(kod);
            kodda.put(kod.name(), alan == null ? "—" : alan);
        }

        assertEquals(new TreeSet<>(), fark(kodda.keySet(), belgede.keySet()),
                "IsKuraliKodu'nda olup belgenin hata kodları tablosunda olmayan kodlar");
        assertEquals(new TreeSet<>(), fark(belgede.keySet(), kodda.keySet()),
                "Belgede olup IsKuraliKodu'nda olmayan kodlar");
        assertEquals(kodda, belgede, "Belgedeki 'Alan' sütunu HataYakalayici.alan ile aynı olmalı");
    }

    private static TreeSet<String> fark(Set<String> a, Set<String> b) {
        TreeSet<String> sonuc = new TreeSet<>(a);
        sonuc.removeAll(b);
        return sonuc;
    }
}
