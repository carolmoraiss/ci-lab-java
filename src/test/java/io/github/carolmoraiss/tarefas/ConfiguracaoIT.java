package io.github.carolmoraiss.tarefas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.carolmoraiss.tarefas.config.AppProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Prova que variaveis de ambiente e segredos chegaram ate a aplicacao.
 *
 * <p>Na sua maquina os valores vem do arquivo .env. Na pipeline nao existe
 * .env: la eles chegam como variavel de ambiente alimentada pelos secrets do
 * repositorio. O teste e o mesmo nos dois lugares - e e justamente isso que
 * se quer provar.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ConfiguracaoIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppProperties propriedades;

    @Test
    @DisplayName("as propriedades da aplicacao foram preenchidas")
    void propriedadesChegaram() {
        assertThat(propriedades.ambiente()).isNotBlank();
        assertThat(propriedades.apiKey()).isNotBlank();
    }

    @Test
    @DisplayName("o endpoint de diagnostico nunca devolve o segredo inteiro")
    void diagnosticoNaoVazaSegredo() throws Exception {
        String corpo = mockMvc.perform(get("/api/configuracao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.apiKeyPresente").value(true))
                .andExpect(jsonPath("$.apiKeyMascarada").value(org.hamcrest.Matchers.startsWith("****")))
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThat(corpo).doesNotContain(propriedades.apiKey());
    }

    @Test
    @DisplayName("a url do banco aparece sem usuario e sem senha")
    void diagnosticoNaoVazaCredencialDoBanco() throws Exception {
        String corpo = mockMvc.perform(get("/api/configuracao"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThat(corpo).doesNotContain("password");
        assertThat(corpo).contains("/tarefas");
    }

    @Test
    @DisplayName("DELETE sem a chave devolve 401")
    void deleteSemChaveEhRecusado() throws Exception {
        long id = criarTarefa();

        mockMvc.perform(delete("/api/tarefas/{id}", id))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("DELETE com a chave errada devolve 401")
    void deleteComChaveErradaEhRecusado() throws Exception {
        long id = criarTarefa();

        mockMvc.perform(delete("/api/tarefas/{id}", id).header("X-API-Key", "chave-errada"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("a resposta de 401 nao conta qual era a chave certa")
    void respostaDeErroNaoVazaChave() throws Exception {
        long id = criarTarefa();

        String corpo = mockMvc.perform(delete("/api/tarefas/{id}", id))
                .andExpect(status().isUnauthorized())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThat(corpo).doesNotContain(propriedades.apiKey());
    }

    @Test
    @DisplayName("DELETE com a chave certa funciona")
    void deleteComChaveCertaFunciona() throws Exception {
        long id = criarTarefa();

        mockMvc.perform(delete("/api/tarefas/{id}", id)
                        .header("X-API-Key", propriedades.apiKey()))
                .andExpect(status().isNoContent());
    }

    private long criarTarefa() throws Exception {
        String corpo = mockMvc.perform(post("/api/tarefas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"Tarefa para apagar","prioridade":3}
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return Long.parseLong(corpo.replaceAll(".*\"id\"\\s*:\\s*(\\d+).*", "$1"));
    }
}
