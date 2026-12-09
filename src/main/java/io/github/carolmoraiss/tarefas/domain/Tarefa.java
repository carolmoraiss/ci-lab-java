package io.github.carolmoraiss.tarefas.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "tarefa")
public class Tarefa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(length = 500)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusTarefa status;

    @Column(nullable = false)
    private Integer prioridade;

    @Column(name = "criada_em", nullable = false)
    private Instant criadaEm;

    @Column(name = "concluida_em")
    private Instant concluidaEm;

    protected Tarefa() {
        // exigido pelo JPA
    }

    public Tarefa(String titulo, String descricao, Integer prioridade, Instant criadaEm) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.prioridade = prioridade;
        this.criadaEm = criadaEm;
        this.status = StatusTarefa.PENDENTE;
    }

    public void concluir(Instant agora) {
        this.status = StatusTarefa.CONCLUIDA;
        this.concluidaEm = agora;
    }

    public void iniciar() {
        this.status = StatusTarefa.EM_ANDAMENTO;
        this.concluidaEm = null;
    }

    public void reabrir() {
        this.status = StatusTarefa.PENDENTE;
        this.concluidaEm = null;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public StatusTarefa getStatus() {
        return status;
    }

    public Integer getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(Integer prioridade) {
        this.prioridade = prioridade;
    }

    public Instant getCriadaEm() {
        return criadaEm;
    }

    public Instant getConcluidaEm() {
        return concluidaEm;
    }
}
