package io.github.carolmoraiss.tarefas.service;

import io.github.carolmoraiss.tarefas.api.TarefaNaoEncontradaException;
import io.github.carolmoraiss.tarefas.api.dto.CriarTarefaRequest;
import io.github.carolmoraiss.tarefas.domain.StatusTarefa;
import io.github.carolmoraiss.tarefas.domain.Tarefa;
import io.github.carolmoraiss.tarefas.domain.TarefaRepository;
import java.time.Clock;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TarefaService {

    private final TarefaRepository repositorio;
    private final Clock relogio;

    public TarefaService(TarefaRepository repositorio, Clock relogio) {
        this.repositorio = repositorio;
        this.relogio = relogio;
    }

    public List<Tarefa> listar(StatusTarefa status) {
        return status == null
                ? repositorio.findAllByOrderByPrioridadeAscIdAsc()
                : repositorio.findAllByStatusOrderByPrioridadeAscIdAsc(status);
    }

    public Tarefa buscar(Long id) {
        return repositorio.findById(id).orElseThrow(() -> new TarefaNaoEncontradaException(id));
    }

    @Transactional
    public Tarefa criar(CriarTarefaRequest requisicao) {
        Tarefa tarefa = new Tarefa(
                requisicao.titulo(),
                requisicao.descricao(),
                requisicao.prioridadeOuPadrao(),
                relogio.instant());
        return repositorio.save(tarefa);
    }

    @Transactional
    public Tarefa alterarStatus(Long id, StatusTarefa novoStatus) {
        Tarefa tarefa = buscar(id);
        switch (novoStatus) {
            case PENDENTE -> tarefa.reabrir();
            case EM_ANDAMENTO -> tarefa.iniciar();
            case CONCLUIDA -> tarefa.concluir(relogio.instant());
        }
        return repositorio.save(tarefa);
    }

    @Transactional
    public void remover(Long id) {
        if (!repositorio.existsById(id)) {
            throw new TarefaNaoEncontradaException(id);
        }
        repositorio.deleteById(id);
    }
}
