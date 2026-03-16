package com.carin.projetojava.taskmanager;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TaskStorage {

    private final Path arquivo;
    private final ObjectMapper mapper;

    public TaskStorage(Path arquivo) {
        this.arquivo = arquivo;
        this.mapper = new ObjectMapper();
        this.mapper.findAndRegisterModules();
    }

    public List<Task> carregar() {
        if (!Files.exists(arquivo)) {
            return new ArrayList<>();
        }
        try {
            String json = Files.readString(arquivo);
            if (json.isBlank()) {
                return new ArrayList<>();
            }
            return mapper.readValue(json, new TypeReference<List<TaskSnapshot>>() {
            }).stream()
                    .map(this::toTask)
                    .toList();
        } catch (IOException e) {
            throw new RuntimeException("Erro ao carregar tarefas do arquivo: " + arquivo, e);
        }
    }

    public void salvar(List<Task> tasks) {
        List<TaskSnapshot> snapshots = tasks.stream()
                .map(this::toSnapshot)
                .toList();

        try {
            String json = mapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(snapshots);
            Files.createDirectories(arquivo.getParent());
            Files.writeString(arquivo, json);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao salvar tarefas no arquivo: " + arquivo, e);
        }
    }

    private TaskSnapshot toSnapshot(Task task) {
        TaskSnapshot snapshot = new TaskSnapshot();
        snapshot.id = task.getId();
        snapshot.titulo = task.getTitulo();
        snapshot.descricao = task.getDescricao();
        snapshot.prioridade = task.getPrioridade();
        snapshot.status = task.getStatus();
        snapshot.criadaEm = task.getCriadaEm();
        snapshot.atualizadaEm = task.getAtualizadaEm();
        snapshot.concluidaEm = task.getConcluidaEm();
        return snapshot;
    }

    private Task toTask(TaskSnapshot snapshot) {
        return new Task(
                snapshot.id,
                snapshot.titulo,
                snapshot.descricao,
                snapshot.prioridade != null ? snapshot.prioridade : TaskPriority.MEDIA,
                snapshot.status,
                snapshot.criadaEm,
                snapshot.atualizadaEm,
                snapshot.concluidaEm
        );
    }

    private static class TaskSnapshot {
        public String id;
        public String titulo;
        public String descricao;
        public TaskPriority prioridade;
        public TaskStatus status;
        public LocalDateTime criadaEm;
        public LocalDateTime atualizadaEm;
        public LocalDateTime concluidaEm;
    }
}

