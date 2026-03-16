package com.carin.projetojava.taskmanager.web;

import com.carin.projetojava.taskmanager.Task;
import com.carin.projetojava.taskmanager.TaskPriority;
import com.carin.projetojava.taskmanager.TaskStatus;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record TaskResponse(
        String id,
        String titulo,
        String descricao,
        String prioridade,
        String status,
        String criadaEm,
        String atualizadaEm,
        String concluidaEm
) {
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitulo(),
                task.getDescricao(),
                task.getPrioridade() != null ? task.getPrioridade().name() : null,
                task.getStatus() != null ? task.getStatus().name() : null,
                format(task.getCriadaEm()),
                format(task.getAtualizadaEm()),
                format(task.getConcluidaEm())
        );
    }

    private static String format(LocalDateTime dt) {
        return dt != null ? dt.format(ISO) : null;
    }
}
