package com.carin.projetojava.taskmanager;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {

    private final TaskService service;
    private final TaskStorage storage;
    private final Scanner scanner;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public ConsoleUI(TaskService service, TaskStorage storage) {
        this.service = service;
        this.storage = storage;
        this.scanner = new Scanner(System.in);
    }

    public void iniciar() {
        service.carregarTarefas(storage.carregar());
        boolean executando = true;
        while (executando) {
            exibirMenu();
            String opcao = scanner.nextLine();
            switch (opcao) {
                case "1" -> criarTarefa();
                case "2" -> listarTarefas(null, null);
                case "3" -> listarComFiltro();
                case "4" -> atualizarStatus();
                case "5" -> editarTarefa();
                case "6" -> removerTarefa();
                case "0" -> {
                    salvarDados();
                    executando = false;
                }
                default -> System.out.println(Messages.get("msg.invalidOption"));
            }
        }
        System.out.println(Messages.get("app.goodbye"));
    }

    private void salvarDados() {
        storage.salvar(service.listarTodas());
    }

    private void exibirMenu() {
        System.out.println();
        System.out.println(Messages.get("menu.title"));
        System.out.println("1 - " + Messages.get("menu.create"));
        System.out.println("2 - " + Messages.get("menu.list"));
        System.out.println("3 - " + Messages.get("menu.listFilter"));
        System.out.println("4 - " + Messages.get("menu.updateStatus"));
        System.out.println("5 - " + Messages.get("menu.edit"));
        System.out.println("6 - " + Messages.get("menu.remove"));
        System.out.println("0 - " + Messages.get("menu.exit"));
        System.out.print(Messages.get("menu.choose") + " ");
    }

    private void criarTarefa() {
        System.out.print(Messages.get("label.title") + ": ");
        String titulo = scanner.nextLine();

        System.out.print(Messages.get("label.description") + ": ");
        String descricao = scanner.nextLine();

        System.out.println(Messages.get("prompt.priorityOptions") + " ");
        String prioridadeInput = scanner.nextLine();
        TaskPriority prioridade = parsePrioridade(prioridadeInput);

        try {
            Task task = service.criarTarefa(titulo, descricao, prioridade);
            System.out.println(Messages.get("msg.taskCreated") + " " + task.getId());
            salvarDados();
        } catch (IllegalArgumentException e) {
            System.out.println(Messages.get("error.title") + ": " + e.getMessage());
        }
    }

    private void listarTarefas(TaskPriority prioridade, TaskStatus status) {
        List<Task> tasks = (prioridade != null || status != null)
                ? service.listarFiltradas(prioridade, status)
                : service.listarTodas();
        if (tasks.isEmpty()) {
            System.out.println(Messages.get("msg.noTasks"));
            return;
        }
        System.out.println();
        System.out.println(Messages.get("list.title"));
        for (Task t : tasks) {
            System.out.printf("%s: %s%n", Messages.get("label.id"), t.getId());
            System.out.printf("%s: %s%n", Messages.get("label.title"), t.getTitulo());
            System.out.printf("%s: %s%n", Messages.get("label.description"), t.getDescricao());
            System.out.printf("%s: %s%n", Messages.get("label.priority"), Messages.priority(t.getPrioridade()));
            System.out.printf("%s: %s%n", Messages.get("label.status"), Messages.status(t.getStatus()));
            System.out.printf("%s: %s%n", Messages.get("label.createdAt"), formatter.format(t.getCriadaEm()));
            if (t.getConcluidaEm() != null) {
                System.out.printf("%s: %s%n", Messages.get("label.completedAt"), formatter.format(t.getConcluidaEm()));
            }
            System.out.println("------------------------------");
        }
    }

    private void listarComFiltro() {
        System.out.println(Messages.get("prompt.filterPriority") + " ");
        String pInput = scanner.nextLine();
        TaskPriority prioridade = "0".equals(pInput.trim()) ? null : parsePrioridade(pInput);

        System.out.println(Messages.get("prompt.filterStatus") + " ");
        String sInput = scanner.nextLine();
        TaskStatus status = "0".equals(sInput.trim()) ? null : parseStatus(sInput);

        listarTarefas(prioridade, status);
    }

    private static TaskPriority parsePrioridade(String input) {
        return switch (input != null ? input.trim() : "") {
            case "1" -> TaskPriority.BAIXA;
            case "2" -> TaskPriority.MEDIA;
            case "3" -> TaskPriority.ALTA;
            case "4" -> TaskPriority.CRITICA;
            default -> TaskPriority.MEDIA;
        };
    }

    private static TaskStatus parseStatus(String input) {
        return switch (input != null ? input.trim() : "") {
            case "1" -> TaskStatus.PENDENTE;
            case "2" -> TaskStatus.EM_ANDAMENTO;
            case "3" -> TaskStatus.CONCLUIDA;
            case "4" -> TaskStatus.CANCELADA;
            default -> TaskStatus.PENDENTE;
        };
    }

    private void atualizarStatus() {
        System.out.print(Messages.get("prompt.enterId") + " ");
        String id = scanner.nextLine();

        System.out.println(Messages.get("prompt.statusOptions") + " ");
        TaskStatus status = parseStatus(scanner.nextLine());

        try {
            service.atualizarStatus(id, status);
            System.out.println(Messages.get("msg.statusUpdated"));
            salvarDados();
        } catch (IllegalArgumentException e) {
            System.out.println(Messages.get("error.title") + ": " + e.getMessage());
        }
    }

    private void editarTarefa() {
        System.out.print(Messages.get("prompt.enterId") + " ");
        String id = scanner.nextLine();

        System.out.print(Messages.get("label.title") + ": ");
        String titulo = scanner.nextLine();
        System.out.print(Messages.get("label.description") + ": ");
        String descricao = scanner.nextLine();

        try {
            service.atualizarTituloDescricao(id, titulo, descricao);
            System.out.println(Messages.get("msg.taskUpdated"));
            salvarDados();
        } catch (IllegalArgumentException e) {
            System.out.println(Messages.get("error.title") + ": " + e.getMessage());
        }
    }

    private void removerTarefa() {
        System.out.print(Messages.get("prompt.enterIdToRemove") + " ");
        String id = scanner.nextLine();
        if (service.remover(id)) {
            System.out.println(Messages.get("msg.taskRemoved"));
            salvarDados();
        } else {
            System.out.println(Messages.get("msg.taskNotFound"));
        }
    }
}
