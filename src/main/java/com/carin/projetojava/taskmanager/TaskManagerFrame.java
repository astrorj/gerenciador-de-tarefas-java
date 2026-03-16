package com.carin.projetojava.taskmanager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TaskManagerFrame extends JFrame {

    private final TaskService service;
    private final TaskStorage storage;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final JComboBox<String> filterPriorityCombo;
    private final JComboBox<String> filterStatusCombo;

    public TaskManagerFrame(TaskService service, TaskStorage storage) {
        super(Messages.get("app.title"));
        this.service = service;
        this.storage = storage;

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(900, 500);
        setLocationRelativeTo(null);

        String[] colunas = {
                Messages.get("label.id"),
                Messages.get("label.title"),
                Messages.get("label.description"),
                Messages.get("label.priority"),
                Messages.get("label.status"),
                Messages.get("label.createdAt"),
                Messages.get("label.completedAt")
        };
        tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JScrollPane scrollPane = new JScrollPane(table);

        filterPriorityCombo = new JComboBox<>(new String[]{
                Messages.get("filter.all"),
                "BAIXA", "MEDIA", "ALTA", "CRITICA"
        });
        filterStatusCombo = new JComboBox<>(new String[]{
                Messages.get("filter.all"),
                "PENDENTE", "EM_ANDAMENTO", "CONCLUIDA", "CANCELADA"
        });
        filterPriorityCombo.addActionListener(e -> aplicarFiltroETabela());
        filterStatusCombo.addActionListener(e -> aplicarFiltroETabela());

        JPanel botoesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdicionar = new JButton(Messages.get("btn.add"));
        JButton btnEditar = new JButton(Messages.get("btn.edit"));
        JButton btnConcluir = new JButton(Messages.get("btn.markCompleted"));
        JButton btnEmAndamento = new JButton(Messages.get("btn.markInProgress"));
        JButton btnRemover = new JButton(Messages.get("btn.remove"));
        JButton btnAtualizar = new JButton(Messages.get("btn.reload"));

        btnAdicionar.addActionListener(e -> adicionarTarefa());
        btnEditar.addActionListener(e -> editarSelecionada());
        btnConcluir.addActionListener(e -> alterarStatusSelecionada(TaskStatus.CONCLUIDA));
        btnEmAndamento.addActionListener(e -> alterarStatusSelecionada(TaskStatus.EM_ANDAMENTO));
        btnRemover.addActionListener(e -> removerSelecionada());
        btnAtualizar.addActionListener(e -> aplicarFiltroETabela());

        botoesPanel.add(btnAdicionar);
        botoesPanel.add(btnEditar);
        botoesPanel.add(btnEmAndamento);
        botoesPanel.add(btnConcluir);
        botoesPanel.add(btnRemover);
        botoesPanel.add(btnAtualizar);
        botoesPanel.add(new JLabel(Messages.get("filter.byPriority") + " "));
        botoesPanel.add(filterPriorityCombo);
        botoesPanel.add(new JLabel(Messages.get("filter.byStatus") + " "));
        botoesPanel.add(filterStatusCombo);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(botoesPanel, BorderLayout.NORTH);
        getContentPane().add(scrollPane, BorderLayout.CENTER);

        service.carregarTarefas(storage.carregar());
        aplicarFiltroETabela();
    }

    private TaskPriority getFilterPriority() {
        String sel = (String) filterPriorityCombo.getSelectedItem();
        if (sel == null || Messages.get("filter.all").equals(sel)) return null;
        try {
            return TaskPriority.valueOf(sel);
        } catch (Exception e) {
            return null;
        }
    }

    private TaskStatus getFilterStatus() {
        String sel = (String) filterStatusCombo.getSelectedItem();
        if (sel == null || Messages.get("filter.all").equals(sel)) return null;
        try {
            return TaskStatus.valueOf(sel);
        } catch (Exception e) {
            return null;
        }
    }

    private void aplicarFiltroETabela() {
        tableModel.setRowCount(0);
        TaskPriority p = getFilterPriority();
        TaskStatus s = getFilterStatus();
        List<Task> tasks = (p != null || s != null)
                ? service.listarFiltradas(p, s)
                : service.listarTodas();
        for (Task t : tasks) {
            Object concluidaEm = t.getConcluidaEm() != null ? formatter.format(t.getConcluidaEm()) : "";
            tableModel.addRow(new Object[]{
                    t.getId(),
                    t.getTitulo(),
                    t.getDescricao(),
                    Messages.priority(t.getPrioridade()),
                    Messages.status(t.getStatus()),
                    formatter.format(t.getCriadaEm()),
                    concluidaEm
            });
        }
    }

    private void adicionarTarefa() {
        JTextField tituloField = new JTextField();
        JTextField descricaoField = new JTextField();

        JComboBox<TaskPriority> prioridadeBox = new JComboBox<>(TaskPriority.values());
        prioridadeBox.setSelectedItem(TaskPriority.MEDIA);

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel(Messages.get("label.title") + ":"));
        panel.add(tituloField);
        panel.add(new JLabel(Messages.get("label.description") + ":"));
        panel.add(descricaoField);
        panel.add(new JLabel(Messages.get("label.priority") + ":"));
        panel.add(prioridadeBox);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                Messages.get("dialog.newTask"),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                String titulo = tituloField.getText();
                String descricao = descricaoField.getText();
                TaskPriority prioridade = (TaskPriority) prioridadeBox.getSelectedItem();

                service.criarTarefa(titulo, descricao, prioridade);
                salvarDados();
                aplicarFiltroETabela();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), Messages.get("error.title"), JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editarSelecionada() {
        int linha = table.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, Messages.get("msg.selectTask"), Messages.get("warning.title"), JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = (String) tableModel.getValueAt(linha, 0);
        String tituloAtual = (String) tableModel.getValueAt(linha, 1);
        String descricaoAtual = (String) tableModel.getValueAt(linha, 2);

        JTextField tituloField = new JTextField(tituloAtual);
        JTextField descricaoField = new JTextField(descricaoAtual != null ? descricaoAtual : "");

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel(Messages.get("label.title") + ":"));
        panel.add(tituloField);
        panel.add(new JLabel(Messages.get("label.description") + ":"));
        panel.add(descricaoField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                Messages.get("dialog.editTask"),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                service.atualizarTituloDescricao(id, tituloField.getText(), descricaoField.getText());
                salvarDados();
                aplicarFiltroETabela();
                JOptionPane.showMessageDialog(this, Messages.get("msg.taskUpdated"));
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), Messages.get("error.title"), JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void alterarStatusSelecionada(TaskStatus novoStatus) {
        int linha = table.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, Messages.get("msg.selectTask"), Messages.get("warning.title"), JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = (String) tableModel.getValueAt(linha, 0);
        try {
            service.atualizarStatus(id, novoStatus);
            salvarDados();
            aplicarFiltroETabela();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), Messages.get("error.title"), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removerSelecionada() {
        int linha = table.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, Messages.get("msg.selectTask"), Messages.get("warning.title"), JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = (String) tableModel.getValueAt(linha, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                Messages.get("dialog.confirmRemove"),
                Messages.get("dialog.confirmRemoveTitle"),
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            if (service.remover(id)) {
                salvarDados();
                aplicarFiltroETabela();
            } else {
                JOptionPane.showMessageDialog(this, Messages.get("msg.removeError"), Messages.get("error.title"), JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void salvarDados() {
        storage.salvar(service.listarTodas());
    }
}
