package com.carin.projetojava.taskmanager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class TaskService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskService.class);

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task criarTarefa(String titulo, String descricao, TaskPriority prioridade) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("Título da tarefa é obrigatório.");
        }
        if (prioridade == null) {
            prioridade = TaskPriority.MEDIA;
        }

        Task task = new Task(titulo.trim(), descricao == null ? "" : descricao.trim(), prioridade);
        repository.salvar(task);
        LOGGER.info("Tarefa criada: {}", task);
        return task;
    }

    public List<Task> listarTodas() {
        return repository.listarTodas();
    }

    public Optional<Task> buscarPorId(String id) {
        return repository.buscarPorId(id);
    }

    /** Lista tarefas com filtro opcional (null = sem filtro). */
    public List<Task> listarFiltradas(TaskPriority prioridade, TaskStatus status) {
        return repository.listarComFiltro(prioridade, status);
    }

    /** Carrega tarefas no repositório (ex.: ao iniciar a partir do arquivo). */
    public void carregarTarefas(java.util.List<Task> tarefas) {
        repository.limpar();
        if (tarefas != null) {
            tarefas.forEach(repository::salvar);
        }
    }

    public Task atualizarTituloDescricao(String id, String titulo, String descricao) {
        Task task = repository.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Tarefa não encontrada para o id: " + id));
        if (titulo != null && !titulo.isBlank()) {
            task.setTitulo(titulo.trim());
        }
        if (descricao != null) {
            task.setDescricao(descricao.trim());
        }
        LOGGER.info("Tarefa atualizada: {}", id);
        return task;
    }

    public Task atualizarStatus(String id, TaskStatus novoStatus) {
        Task task = repository.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Tarefa não encontrada para o id: " + id));
        task.setStatus(novoStatus);
        LOGGER.info("Status atualizado para {} na tarefa {}", novoStatus, id);
        return task;
    }

    public boolean remover(String id) {
        boolean removida = repository.removerPorId(id);
        if (removida) {
            LOGGER.info("Tarefa removida: {}", id);
        } else {
            LOGGER.warn("Falha ao remover tarefa, id não encontrado: {}", id);
        }
        return removida;
    }
}

