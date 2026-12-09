package io.github.carolmoraiss.tarefas.api;

public class TarefaNaoEncontradaException extends RuntimeException {

    public TarefaNaoEncontradaException(Long id) {
        super("Tarefa " + id + " nao encontrada");
    }
}
