package com.carin.projetojava.taskmanager;

import javax.swing.*;
import java.nio.file.Path;

public class TaskManagerGuiApplication {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Path storagePath = Path.of(System.getProperty("user.home"), ".task-manager-cli", "tasks.json");

            TaskRepository repository = new TaskRepository();
            TaskService service = new TaskService(repository);
            TaskStorage storage = new TaskStorage(storagePath);

            TaskManagerFrame frame = new TaskManagerFrame(service, storage);
            frame.setVisible(true);
        });
    }
}

