package com.carin.projetojava.taskmanager.web;

import com.carin.projetojava.taskmanager.Task;
import com.carin.projetojava.taskmanager.TaskPriority;
import com.carin.projetojava.taskmanager.TaskService;
import com.carin.projetojava.taskmanager.TaskStatus;
import com.carin.projetojava.taskmanager.TaskStorage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;
    private final TaskStorage taskStorage;

    public TaskController(TaskService taskService, TaskStorage taskStorage) {
        this.taskService = taskService;
        this.taskStorage = taskStorage;
    }

    @GetMapping
    public List<TaskResponse> list(
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(required = false) TaskStatus status) {
        List<Task> tasks = (priority != null || status != null)
                ? taskService.listarFiltradas(priority, status)
                : taskService.listarTodas();
        return tasks.stream().map(TaskResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getById(@PathVariable String id) {
        return taskService.buscarPorId(id)
                .map(TaskResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<TaskResponse> create(@RequestBody CreateTaskRequest request) {
        try {
            Task task = taskService.criarTarefa(
                    request.titulo(),
                    request.descricao() != null ? request.descricao() : "",
                    request.prioridade() != null ? request.prioridade() : TaskPriority.MEDIA);
            taskStorage.salvar(taskService.listarTodas());
            return ResponseEntity.status(HttpStatus.CREATED).body(TaskResponse.from(task));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> update(@PathVariable String id, @RequestBody UpdateTaskRequest request) {
        try {
            Task task = taskService.atualizarTituloDescricao(id, request.titulo(), request.descricao());
            taskStorage.salvar(taskService.listarTodas());
            return ResponseEntity.ok(TaskResponse.from(task));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponse> updateStatus(@PathVariable String id, @RequestBody UpdateStatusRequest request) {
        if (request.status() == null) {
            return ResponseEntity.badRequest().build();
        }
        try {
            Task task = taskService.atualizarStatus(id, request.status());
            taskStorage.salvar(taskService.listarTodas());
            return ResponseEntity.ok(TaskResponse.from(task));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        if (taskService.remover(id)) {
            taskStorage.salvar(taskService.listarTodas());
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
