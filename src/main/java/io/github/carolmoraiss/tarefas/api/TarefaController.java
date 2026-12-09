package io.github.carolmoraiss.tarefas.api;

import io.github.carolmoraiss.tarefas.api.dto.CriarTarefaRequest;
import io.github.carolmoraiss.tarefas.api.dto.TarefaResponse;
import io.github.carolmoraiss.tarefas.domain.StatusTarefa;
import io.github.carolmoraiss.tarefas.service.TarefaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tarefas")
public class TarefaController {

    private final TarefaService servico;

    public TarefaController(TarefaService servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<TarefaResponse> listar(@RequestParam(required = false) StatusTarefa status) {
        return servico.listar(status).stream().map(TarefaResponse::de).toList();
    }

    @GetMapping("/{id}")
    public TarefaResponse buscar(@PathVariable Long id) {
        return TarefaResponse.de(servico.buscar(id));
    }

    @PostMapping
    public ResponseEntity<TarefaResponse> criar(@Valid @RequestBody CriarTarefaRequest requisicao) {
        TarefaResponse criada = TarefaResponse.de(servico.criar(requisicao));
        return ResponseEntity.created(URI.create("/api/tarefas/" + criada.id())).body(criada);
    }

    @PatchMapping("/{id}/status")
    public TarefaResponse alterarStatus(@PathVariable Long id, @RequestParam StatusTarefa valor) {
        return TarefaResponse.de(servico.alterarStatus(id, valor));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        servico.remover(id);
        return ResponseEntity.noContent().build();
    }
}
