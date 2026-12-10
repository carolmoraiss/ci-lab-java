package io.github.carolmoraiss.tarefas;

import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@ConfigurationPropertiesScan
public class TarefasApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(TarefasApiApplication.class, args);
    }

    @Bean
    public Clock relogio() {
        return Clock.systemUTC();
    }
}
