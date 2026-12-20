package siirtfistik.api.oturum;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/**
 * Bekçi (K54): GET dışındaki her {@code /api} uç noktası bir {@link Yetki}
 * işlemiyle işaretli olmalı (oturum uç noktaları hariç). Yeni bir kayıt uç
 * noktası işaretsiz eklenirse bu test kırılır.
 */
@SpringBootTest
class YetkiIsaretiTest {

    @Autowired
    private RequestMappingHandlerMapping eslemeler;

    @Test
    void herYazmaUcNoktasiIsaretli() {
        Set<String> isaretsiz = new TreeSet<>();
        for (var e : eslemeler.getHandlerMethods().entrySet()) {
            RequestMappingInfo bilgi = e.getKey();
            HandlerMethod yontem = e.getValue();
            for (String adres : bilgi.getPatternValues()) {
                if (!adres.startsWith("/api") || adres.startsWith("/api/oturum")) {
                    continue;
                }
                bilgi.getMethodsCondition().getMethods().stream()
                        .filter(y -> !y.name().equals("GET"))
                        .filter(y -> !yontem.hasMethodAnnotation(Yetki.class))
                        .forEach(y -> isaretsiz.add(y.name() + " " + adres));
            }
        }
        assertEquals(new TreeSet<>(), isaretsiz, "@Yetki işareti olmayan yazma uç noktaları");
    }
}
