package io.github.carolmoraiss.tarefas.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Da consequencia ao segredo: so quem apresentar o cabecalho X-API-Key com o
 * valor certo pode apagar uma tarefa. Leitura e criacao seguem livres.
 *
 * <p>Sem isso, APP_API_KEY seria so um texto parado na configuracao e nao
 * daria para testar nada de verdade na pipeline.
 *
 * <p>Nao leva {@code @Component} de proposito: quem o registra e
 * {@link FiltrosConfig}. Assim ele nao e carregado em teste de slice
 * ({@code @WebMvcTest}), que nao tem as propriedades da aplicacao.
 */
public class ApiKeyFilter extends OncePerRequestFilter {

    private static final String CABECALHO = "X-API-Key";

    private final AppProperties propriedades;

    public ApiKeyFilter(AppProperties propriedades) {
        this.propriedades = propriedades;
    }

    /** So protege DELETE. Os demais metodos nem passam por aqui. */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest requisicao) {
        return !"DELETE".equalsIgnoreCase(requisicao.getMethod());
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest requisicao,
            HttpServletResponse resposta,
            FilterChain corrente) throws ServletException, IOException {

        if (!chaveConfere(requisicao.getHeader(CABECALHO))) {
            resposta.setStatus(HttpStatus.UNAUTHORIZED.value());
            resposta.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
            // A resposta NAO diz qual era a chave esperada, nem se ela estava
            // "quase certa". Mensagem de erro tambem vaza segredo.
            resposta.getWriter().write("""
                    {"status":401,"title":"Unauthorized",\
                    "detail":"Cabecalho X-API-Key ausente ou invalido"}""");
            return;
        }

        corrente.doFilter(requisicao, resposta);
    }

    /**
     * Compara em tempo constante. Um {@code equals} comum devolve false assim
     * que acha o primeiro caractere diferente, e a diferenca de tempo entre
     * "errou na 1a letra" e "errou na 20a" permite descobrir a chave por
     * tentativa. {@link MessageDigest#isEqual} sempre percorre tudo.
     */
    private boolean chaveConfere(String recebida) {
        if (recebida == null) {
            return false;
        }
        return MessageDigest.isEqual(
                recebida.getBytes(StandardCharsets.UTF_8),
                propriedades.apiKey().getBytes(StandardCharsets.UTF_8));
    }
}
