package io.github.carolmoraiss.tarefas.api.dto;

/**
 * Diagnostico de configuracao. Serve para responder, sem vazar nada:
 * "a aplicacao recebeu o segredo? e o certo?".
 *
 * @param ambiente       de onde a aplicacao acha que esta rodando
 * @param apiKeyPresente se a chave chegou
 * @param apiKeyMascarada ultimos caracteres da chave, para conferencia
 * @param bancoHost      host e porta do banco - SEM usuario e SEM senha
 */
public record ConfiguracaoResponse(
        String ambiente,
        boolean apiKeyPresente,
        String apiKeyMascarada,
        String bancoHost) {
}
