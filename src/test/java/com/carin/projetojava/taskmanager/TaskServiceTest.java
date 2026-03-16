package com.carin.projetojava.taskmanager;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskServiceTest {

    @Test
    void deveCriarTarefaComDadosValidos() {
        TaskService service = new TaskService(new TaskRepository());

        Task task = service.criarTarefa("Estudar Java", "Rever conceitos de coleções", TaskPriority.ALTA);

        assertNotNull(task.getId());
        assertEquals("Estudar Java", task.getTitulo());
        assertEquals(TaskPriority.ALTA, task.getPrioridade());
        assertEquals(TaskStatus.PENDENTE, task.getStatus());
    }

    @Test
    void naoDeveCriarTarefaComTituloVazio() {
        TaskService service = new TaskService(new TaskRepository());

        assertThrows(IllegalArgumentException.class, () ->
                service.criarTarefa("  ", "Descrição qualquer", TaskPriority.BAIXA)
        );
    }
}

