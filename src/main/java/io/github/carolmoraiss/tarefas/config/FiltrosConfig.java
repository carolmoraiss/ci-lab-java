package io.github.carolmoraiss.tarefas.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registra os filtros da aplicacao.
 *
 * <p>Registrar aqui, em vez de anotar o filtro com {@code @Component}, tem
 * duas vantagens: as URLs protegidas ficam explicitas num lugar so, e os
 * testes de slice continuam leves, porque uma classe {@code @Configuration}
 * nao e carregada por {@code @WebMvcTest}.
 */
@Configuration
public class FiltrosConfig {

    @Bean
    public FilterRegistrationBean<ApiKeyFilter> apiKeyFilter(AppProperties propriedades) {
        FilterRegistrationBean<ApiKeyFilter> registro =
                new FilterRegistrationBean<>(new ApiKeyFilter(propriedades));
        registro.addUrlPatterns("/api/tarefas/*");
        registro.setName("apiKeyFilter");
        return registro;
    }
}
