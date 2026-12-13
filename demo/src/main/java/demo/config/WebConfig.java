package demo.config;

import demo.repository.PetugasRepository;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final PetugasRepository petugasRepo;

    public WebConfig(PetugasRepository petugasRepo) {
        this.petugasRepo = petugasRepo;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // registry.addInterceptor(new PetugasInterceptor(petugasRepo)).addPathPatterns("/petugas/**");

        // Kalau kamu sudah punya LoginInterceptor untuk admin, tambahkan barisnya di sini juga:
        // registry.addInterceptor(new LoginInterceptor()).addPathPatterns("/admin/**");
    }
}