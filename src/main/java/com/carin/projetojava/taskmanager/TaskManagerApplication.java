package com.carin.projetojava.taskmanager;

import java.nio.file.Path;

public class TaskManagerApplication {

    public static void main(String[] args) {
        Path storagePath = Path.of(System.getProperty("user.home"), ".task-manager-cli", "tasks.json");

        TaskRepository repository = new TaskRepository();
        TaskService service = new TaskService(repository);
        TaskStorage storage = new TaskStorage(storagePath);
        ConsoleUI ui = new ConsoleUI(service, storage);

        ui.iniciar();
    }
}

