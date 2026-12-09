package io.github.carolmoraiss.tarefas.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CriarTarefaRequest(

        @NotBlank
        @Size(max = 120)
        String titulo,

        @Size(max = 500)
        String descricao,

        @Min(1)
        @Max(5)
        Integer prioridade) {

    public int prioridadeOuPadrao() {
        return prioridade == null ? 3 : prioridade;
    }
}
