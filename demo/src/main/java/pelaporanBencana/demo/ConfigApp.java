package pelaporanBencana.demo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigApp {

    @Bean
    public String password() {
        return "rahasia";
    }

}
