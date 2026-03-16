package com.carin.projetojava.taskmanager;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Task {

    private final String id;
    private String titulo;
    private String descricao;
    private TaskPriority prioridade;
    private TaskStatus status;
    private LocalDateTime criadaEm;
    private LocalDateTime atualizadaEm;
    private LocalDateTime concluidaEm;

    public Task(String titulo, String descricao, TaskPriority prioridade) {
        this.id = UUID.randomUUID().toString();
        this.titulo = titulo;
        this.descricao = descricao;
        this.prioridade = prioridade;
        this.status = TaskStatus.PENDENTE;
        this.criadaEm = LocalDateTime.now();
        this.atualizadaEm = this.criadaEm;
    }

    /** Construtor para carregar tarefa do armazenamento (preserva id e datas). */
    public Task(String id, String titulo, String descricao, TaskPriority prioridade,
                TaskStatus status, LocalDateTime criadaEm, LocalDateTime atualizadaEm, LocalDateTime concluidaEm) {
        this.id = id != null ? id : UUID.randomUUID().toString();
        this.titulo = titulo;
        this.descricao = descricao;
        this.prioridade = prioridade;
        this.status = status != null ? status : TaskStatus.PENDENTE;
        this.criadaEm = criadaEm != null ? criadaEm : LocalDateTime.now();
        this.atualizadaEm = atualizadaEm != null ? atualizadaEm : this.criadaEm;
        this.concluidaEm = concluidaEm;
    }

    public String getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
        touch();
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
        touch();
    }

    public TaskPriority getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(TaskPriority prioridade) {
        this.prioridade = prioridade;
        touch();
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
        if (status == TaskStatus.CONCLUIDA) {
            this.concluidaEm = LocalDateTime.now();
        }
        touch();
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }

    public LocalDateTime getAtualizadaEm() {
        return atualizadaEm;
    }

    public LocalDateTime getConcluidaEm() {
        return concluidaEm;
    }

    private void touch() {
        this.atualizadaEm = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Task task = (Task) o;
        return Objects.equals(id, task.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Task{" +
                "id='" + id + '\'' +
                ", titulo='" + titulo + '\'' +
                ", prioridade=" + prioridade +
                ", status=" + status +
                '}';
    }
}

