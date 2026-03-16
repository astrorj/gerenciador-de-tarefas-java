package com.carin.projetojava.taskmanager;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class TaskRepository {

    private final List<Task> tasks = new ArrayList<>();

    public void limpar() {
        tasks.clear();
    }

    public Task salvar(Task task) {
        tasks.add(task);
        return task;
    }

    public List<Task> listarTodas() {
        return new ArrayList<>(tasks);
    }

    public Optional<Task> buscarPorId(String id) {
        return tasks.stream()
                .filter(t -> t.getId().equals(id))
                .findFirst();
    }

    public List<Task> buscarPorStatus(TaskStatus status) {
        return tasks.stream()
                .filter(t -> t.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Task> buscarPorPrioridade(TaskPriority prioridade) {
        return tasks.stream()
                .filter(t -> t.getPrioridade() == prioridade)
                .collect(Collectors.toList());
    }

    /** Lista tarefas com filtro opcional por prioridade e/ou status (null = sem filtro). */
    public List<Task> listarComFiltro(TaskPriority prioridade, TaskStatus status) {
        return tasks.stream()
                .filter(t -> (prioridade == null || t.getPrioridade() == prioridade)
                        && (status == null || t.getStatus() == status))
                .collect(Collectors.toList());
    }

    public boolean removerPorId(String id) {
        return tasks.removeIf(t -> t.getId().equals(id));
    }
}

