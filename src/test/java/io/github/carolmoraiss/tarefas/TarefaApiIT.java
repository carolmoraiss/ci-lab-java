package io.github.carolmoraiss.tarefas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.carolmoraiss.tarefas.domain.TarefaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Teste de integracao: sobe a aplicacao inteira contra um PostgreSQL de verdade e
 * roda o Flyway. Precisa do banco de pe (docker compose up -d, ou o service
 * container do job de integracao na CI). Por isso o nome termina em IT: o
 * surefire ignora, o failsafe roda.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TarefaApiIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TarefaRepository repositorio;

    /** Lida da mesma fonte que a aplicacao usa: .env local ou secret na CI. */
    @Value("${app.api-key}")
    private String apiKey;

    @BeforeEach
    void limpa() {
        repositorio.deleteAll();
    }

    @Test
    @DisplayName("o Flyway aplicou as tres migrations")
    void migrationsAplicadas() {
        Integer aplicadas = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM flyway_schema_history WHERE success = true", Integer.class);

        assertThat(aplicadas).isEqualTo(3);
    }

    @Test
    @DisplayName("a coluna prioridade da V2 existe com o default 3")
    void colunaPrioridadeExiste() {
        String padrao = jdbcTemplate.queryForObject(
                """
                SELECT column_default FROM information_schema.columns
                 WHERE table_name = 'tarefa' AND column_name = 'prioridade'
                """,
                String.class);

        assertThat(padrao).isEqualTo("3");
    }

    @Test
    @DisplayName("a V3 semeou as tres etiquetas")
    void etiquetasSemeadas() {
        Integer total = jdbcTemplate.queryForObject("SELECT count(*) FROM etiqueta", Integer.class);

        assertThat(total).isEqualTo(3);
    }

    @Test
    @DisplayName("ciclo completo: cria, lista, conclui e remove")
    void cicloDeVida() throws Exception {
        String corpo = mockMvc.perform(post("/api/tarefas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"Escrever o ci.yml","descricao":"com service container","prioridade":2}
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        long id = Long.parseLong(corpo.replaceAll(".*\"id\"\\s*:\\s*(\\d+).*", "$1"));

        mockMvc.perform(get("/api/tarefas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("PENDENTE"));

        mockMvc.perform(patch("/api/tarefas/{id}/status", id).param("valor", "CONCLUIDA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONCLUIDA"))
                .andExpect(jsonPath("$.concluidaEm").isNotEmpty());

        mockMvc.perform(get("/api/tarefas").param("status", "PENDENTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        // DELETE agora exige a chave. Ela vem de APP_API_KEY: do .env na sua
        // maquina, de um secret do repositorio na CI.
        mockMvc.perform(delete("/api/tarefas/{id}", id).header("X-API-Key", apiKey))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/tarefas/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("o actuator responde UP com o banco ligado")
    void healthUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
