package io.github.carolmoraiss.tarefas.api.dto;

import io.github.carolmoraiss.tarefas.domain.StatusTarefa;
import io.github.carolmoraiss.tarefas.domain.Tarefa;
import java.time.Instant;

public record TarefaResponse(
        Long id,
        String titulo,
        String descricao,
        StatusTarefa status,
        Integer prioridade,
        Instant criadaEm,
        Instant concluidaEm) {

    public static TarefaResponse de(Tarefa tarefa) {
        return new TarefaResponse(
                tarefa.getId(),
                tarefa.getTitulo(),
                tarefa.getDescricao(),
                tarefa.getStatus(),
                tarefa.getPrioridade(),
                tarefa.getCriadaEm(),
                tarefa.getConcluidaEm());
    }
}
