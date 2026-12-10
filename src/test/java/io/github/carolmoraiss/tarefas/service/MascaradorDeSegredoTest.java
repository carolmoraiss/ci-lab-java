package io.github.carolmoraiss.tarefas.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Teste unitario puro: nenhum Spring, nenhum banco, milissegundos. */
class MascaradorDeSegredoTest {

    @Test
    @DisplayName("mostra so os 4 ultimos caracteres")
    void mascaraOMiolo() {
        assertThat(MascaradorDeSegredo.mascarar("chave-super-secreta-9f3a"))
                .isEqualTo("****9f3a");
    }

    @Test
    @DisplayName("o segredo original nunca aparece no resultado")
    void naoVazaOSegredo() {
        String segredo = "chave-super-secreta-9f3a";

        String mascarado = MascaradorDeSegredo.mascarar(segredo);

        assertThat(mascarado).doesNotContain("chave-super-secreta");
        assertThat(mascarado).hasSize(8);
    }

    @ParameterizedTest
    @ValueSource(strings = {"a", "ab", "abc", "abcd"})
    @DisplayName("segredo curto nao revela nada")
    void segredoCurtoFicaTodoOculto(String curto) {
        assertThat(MascaradorDeSegredo.mascarar(curto)).isEqualTo("****");
    }

    @Test
    @DisplayName("ausencia de segredo e dita com todas as letras")
    void semSegredo() {
        assertThat(MascaradorDeSegredo.mascarar(null)).isEqualTo("(nao configurado)");
        assertThat(MascaradorDeSegredo.mascarar("   ")).isEqualTo("(nao configurado)");
    }
}
