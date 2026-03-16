package com.carin.projetojava.taskmanager.web;

import com.carin.projetojava.taskmanager.TaskRepository;
import com.carin.projetojava.taskmanager.TaskService;
import com.carin.projetojava.taskmanager.TaskStorage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;

@Configuration
public class TaskManagerWebConfig {

    @Value("${taskmanager.storage-path:}")
    private String storagePath;

    @Bean
    public TaskStorage taskStorage() {
        Path path = storagePath != null && !storagePath.isBlank()
                ? Path.of(storagePath)
                : Path.of(System.getProperty("user.home"), ".task-manager-cli", "tasks.json");
        return new TaskStorage(path);
    }

    @Bean
    public TaskRepository taskRepository() {
        return new TaskRepository();
    }

    @Bean
    public TaskService taskService(TaskRepository taskRepository, TaskStorage taskStorage) {
        TaskService service = new TaskService(taskRepository);
        service.carregarTarefas(taskStorage.carregar());
        return service;
    }
}
