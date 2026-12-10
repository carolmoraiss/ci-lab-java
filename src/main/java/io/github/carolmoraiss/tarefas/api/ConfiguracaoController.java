package io.github.carolmoraiss.tarefas.api;

import io.github.carolmoraiss.tarefas.api.dto.ConfiguracaoResponse;
import io.github.carolmoraiss.tarefas.config.AppProperties;
import io.github.carolmoraiss.tarefas.service.MascaradorDeSegredo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint de diagnostico: mostra QUE a configuracao chegou, sem mostrar
 * QUAL e. E o primeiro lugar onde voce olha quando a pipeline passa mas a
 * aplicacao se comporta como se o segredo nao existisse.
 */
@RestController
@RequestMapping("/api/configuracao")
public class ConfiguracaoController {

    private final AppProperties propriedades;
    private final String urlDoBanco;

    public ConfiguracaoController(
            AppProperties propriedades,
            @Value("${spring.datasource.url}") String urlDoBanco) {
        this.propriedades = propriedades;
        this.urlDoBanco = urlDoBanco;
    }

    @GetMapping
    public ConfiguracaoResponse mostrar() {
        return new ConfiguracaoResponse(
                propriedades.ambiente(),
                !propriedades.apiKey().isBlank(),
                MascaradorDeSegredo.mascarar(propriedades.apiKey()),
                hostDoBanco());
    }

    /**
     * Extrai so host:porta/base da URL JDBC. A URL inteira pode conter
     * usuario e senha em query string, entao nunca devolvemos ela crua.
     */
    private String hostDoBanco() {
        int inicio = urlDoBanco.indexOf("//");
        if (inicio < 0) {
            return "(desconhecido)";
        }
        String resto = urlDoBanco.substring(inicio + 2);
        int fimQuery = resto.indexOf('?');
        return fimQuery < 0 ? resto : resto.substring(0, fimQuery);
    }
}
