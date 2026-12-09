package io.github.carolmoraiss.tarefas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import io.github.carolmoraiss.tarefas.api.TarefaNaoEncontradaException;
import io.github.carolmoraiss.tarefas.api.dto.CriarTarefaRequest;
import io.github.carolmoraiss.tarefas.domain.StatusTarefa;
import io.github.carolmoraiss.tarefas.domain.Tarefa;
import io.github.carolmoraiss.tarefas.domain.TarefaRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Teste unitario: roda em milissegundos, sem Spring e sem banco. */
@ExtendWith(MockitoExtension.class)
class TarefaServiceTest {

    private static final Instant AGORA = Instant.parse("2026-12-09T12:00:00Z");

    @Mock
    private TarefaRepository repositorio;

    private TarefaService servicoCom(TarefaRepository repositorio) {
        return new TarefaService(repositorio, Clock.fixed(AGORA, ZoneOffset.UTC));
    }

    @Test
    @DisplayName("tarefa nova nasce pendente, com a data do relogio injetado")
    void criaTarefaPendente() {
        when(repositorio.save(any(Tarefa.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        Tarefa criada = servicoCom(repositorio).criar(new CriarTarefaRequest("Estudar Actions", null, 1));

        assertThat(criada.getStatus()).isEqualTo(StatusTarefa.PENDENTE);
        assertThat(criada.getPrioridade()).isEqualTo(1);
        assertThat(criada.getCriadaEm()).isEqualTo(AGORA);
        assertThat(criada.getConcluidaEm()).isNull();
    }

    @Test
    @DisplayName("prioridade ausente cai no padrao 3")
    void usaPrioridadePadrao() {
        when(repositorio.save(any(Tarefa.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        Tarefa criada = servicoCom(repositorio).criar(new CriarTarefaRequest("Sem prioridade", null, null));

        assertThat(criada.getPrioridade()).isEqualTo(3);
    }

    @Test
    @DisplayName("concluir grava a data de conclusao")
    void concluiTarefa() {
        Tarefa existente = new Tarefa("Escrever o ci.yml", null, 2, AGORA);
        when(repositorio.findById(7L)).thenReturn(Optional.of(existente));
        when(repositorio.save(any(Tarefa.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        Tarefa concluida = servicoCom(repositorio).alterarStatus(7L, StatusTarefa.CONCLUIDA);

        assertThat(concluida.getStatus()).isEqualTo(StatusTarefa.CONCLUIDA);
        assertThat(concluida.getConcluidaEm()).isEqualTo(AGORA);
    }

    @Test
    @DisplayName("reabrir limpa a data de conclusao")
    void reabreTarefa() {
        Tarefa existente = new Tarefa("Revisar pipeline", null, 2, AGORA);
        existente.concluir(AGORA);
        when(repositorio.findById(7L)).thenReturn(Optional.of(existente));
        when(repositorio.save(any(Tarefa.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        Tarefa reaberta = servicoCom(repositorio).alterarStatus(7L, StatusTarefa.PENDENTE);

        assertThat(reaberta.getStatus()).isEqualTo(StatusTarefa.PENDENTE);
        assertThat(reaberta.getConcluidaEm()).isNull();
    }

    @Test
    @DisplayName("id inexistente estoura TarefaNaoEncontradaException")
    void falhaQuandoNaoExiste() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicoCom(repositorio).buscar(99L))
                .isInstanceOf(TarefaNaoEncontradaException.class)
                .hasMessageContaining("99");
    }
}
