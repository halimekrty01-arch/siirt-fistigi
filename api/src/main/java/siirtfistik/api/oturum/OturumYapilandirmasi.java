package siirtfistik.api.oturum;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Yetki denetimini yalnızca {@code /api} adreslerine bağlar (K54). */
@Configuration
class OturumYapilandirmasi implements WebMvcConfigurer {

    private final YetkiDenetimi denetim;

    OturumYapilandirmasi(YetkiDenetimi denetim) {
        this.denetim = denetim;
    }

    @Override
    public void addInterceptors(InterceptorRegistry kayit) {
        kayit.addInterceptor(denetim).addPathPatterns("/api/**");
    }
}
