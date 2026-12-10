package io.github.carolmoraiss.tarefas.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Configuracao da aplicacao, lida do bloco "app:" do application.yml.
 *
 * <p>Esta e a forma recomendada de ler configuracao no Spring: um record com
 * os campos tipados, validado na subida. Se faltar alguma coisa, a aplicacao
 * nao inicia - e a mensagem de erro diz exatamente qual propriedade faltou.
 *
 * <p>Compare com a alternativa ruim: espalhar {@code @Value("${app.api-key}")}
 * por varias classes. Ali o erro so aparece quando aquele trecho roda, que
 * pode ser semanas depois do deploy.
 */
@Validated
@ConfigurationProperties(prefix = "app")
public record AppProperties(

        /** Onde a aplicacao esta rodando: local, ci, homologacao... Nao e segredo. */
        @NotBlank String ambiente,

        /** Segredo. Nunca logar, nunca devolver inteiro numa resposta HTTP. */
        @NotBlank String apiKey) {

    /**
     * Pega a armadilha mais perigosa desta configuracao.
     *
     * <p>Quando uma variavel de ambiente nao existe, o Spring NAO estoura: ele
     * deixa o texto literal {@code ${APP_API_KEY}} como valor. Esse texto nao e
     * vazio, entao passa no {@code @NotBlank} e a aplicacao sobe com um segredo
     * de mentira. O erro so apareceria la na frente, como "chave invalida".
     *
     * <p>Aqui a gente recusa logo na subida, dizendo qual variavel faltou.
     */
    public AppProperties {
        exigirVariavelResolvida("APP_AMBIENTE", ambiente);
        exigirVariavelResolvida("APP_API_KEY", apiKey);
    }

    private static void exigirVariavelResolvida(String variavel, String valor) {
        if (valor != null && valor.startsWith("${")) {
            throw new IllegalStateException(
                    "A variavel de ambiente " + variavel + " nao foi definida. "
                            + "Na sua maquina: copie .env.example para .env. "
                            + "Na pipeline: cadastre o secret e repasse em env:.");
        }
    }
}
