package com.carin.projetojava.taskmanager.web;

import com.carin.projetojava.taskmanager.TaskPriority;

public record CreateTaskRequest(String titulo, String descricao, TaskPriority prioridade) {
}
