package io.github.carolmoraiss.tarefas.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.carolmoraiss.tarefas.api.dto.CriarTarefaRequest;
import io.github.carolmoraiss.tarefas.domain.Tarefa;
import io.github.carolmoraiss.tarefas.service.TarefaService;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Teste de slice: sobe so a camada web, sem banco. O service e mockado. */
@WebMvcTest(TarefaController.class)
class TarefaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TarefaService servico;

    @Test
    @DisplayName("POST valido devolve 201 com Location")
    void criaTarefa() throws Exception {
        when(servico.criar(any(CriarTarefaRequest.class)))
                .thenReturn(new Tarefa("Estudar Actions", "matrix e cache", 1, Instant.EPOCH));

        mockMvc.perform(post("/api/tarefas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"Estudar Actions","descricao":"matrix e cache","prioridade":1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Estudar Actions"))
                .andExpect(jsonPath("$.status").value("PENDENTE"));
    }

    @Test
    @DisplayName("titulo vazio devolve 400 sem chegar no service")
    void recusaTituloVazio() throws Exception {
        mockMvc.perform(post("/api/tarefas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"  ","prioridade":1}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("prioridade fora de 1..5 devolve 400")
    void recusaPrioridadeInvalida() throws Exception {
        mockMvc.perform(post("/api/tarefas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"Tarefa","prioridade":9}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("id inexistente devolve 404")
    void devolveNotFound() throws Exception {
        when(servico.buscar(99L)).thenThrow(new TarefaNaoEncontradaException(99L));

        mockMvc.perform(get("/api/tarefas/99")).andExpect(status().isNotFound());
    }
}
