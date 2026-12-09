package io.github.carolmoraiss.tarefas.domain;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TarefaRepository extends JpaRepository<Tarefa, Long> {

    List<Tarefa> findAllByStatusOrderByPrioridadeAscIdAsc(StatusTarefa status);

    List<Tarefa> findAllByOrderByPrioridadeAscIdAsc();
}
