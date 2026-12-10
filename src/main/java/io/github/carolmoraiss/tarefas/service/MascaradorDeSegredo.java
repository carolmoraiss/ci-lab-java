package io.github.carolmoraiss.tarefas.service;

/**
 * Esconde o miolo de um segredo, deixando visivel so o suficiente para alguem
 * conferir "e a chave certa?" sem conseguir usar a chave.
 *
 * <p>Regra pratica: segredo nunca aparece inteiro em log, em resposta HTTP nem
 * em mensagem de erro. Mas mostrar NADA tambem atrapalha - quando a producao
 * cai, voce precisa saber se a chave que chegou e a que voce cadastrou.
 * Mostrar os ultimos caracteres resolve os dois lados.
 */
public final class MascaradorDeSegredo {

    private static final int VISIVEIS = 4;
    private static final String OCULTO = "****";

    private MascaradorDeSegredo() {
        // classe utilitaria
    }

    /**
     * Devolve o segredo mascarado.
     *
     * <p>Exemplos:
     * <pre>
     *   "chave-super-secreta-9f3a" -> "****9f3a"
     *   "abc"                      -> "****"       (curto demais para revelar)
     *   null ou vazio              -> "(nao configurado)"
     * </pre>
     */
    public static String mascarar(String segredo) {
        if (segredo == null || segredo.isBlank()) {
            return "(nao configurado)";
        }
        if (segredo.length() <= VISIVEIS) {
            return OCULTO;
        }
        return OCULTO + segredo.substring(segredo.length() - VISIVEIS);
    }
}
