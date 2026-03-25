package graphicalUserInterface;

import businessLogic.*;
import dataModel.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.Map;
import java.awt.*;

public class TaskPanel extends JPanel {
    private final TaskManagement taskManagement;
    private final EmployeePanel employeePanel;

    private JTextField simpleIdField;
    private JTextField startHourField;
    private JTextField endHourField;
    private JTextField complexIdField;
    private JTextField subtaskIdsField;
    private JTextField assignTaskIdField;
    private JTextField assignEmpIdField;
    private DefaultTableModel poolTableModel;

    public TaskPanel(TaskManagement taskManagement, EmployeePanel employeePanel) {
        this.taskManagement = taskManagement;
        this.employeePanel = employeePanel;
        prepareGui();
    }

    private void prepareGui() {
        this.setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        topPanel.add(buildSimpleTaskPanel());
        topPanel.add(buildComplexTaskPanel());
        topPanel.add(buildAssignPanel());

        this.add(topPanel, BorderLayout.NORTH);
        this.add(buildPoolPanel(), BorderLayout.CENTER);
    }

    private JPanel buildSimpleTaskPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Create SimpleTask"));

        panel.add(new JLabel("Task ID:"));
        simpleIdField = new JTextField();
        panel.add(simpleIdField);

        panel.add(new JLabel("Start Hour (0-23):"));
        startHourField = new JTextField();
        panel.add(startHourField);

        panel.add(new JLabel("End Hour (0-23):"));
        endHourField = new JTextField();
        panel.add(endHourField);

        panel.add(new JLabel(""));
        JButton btn = new JButton("Create");
        btn.addActionListener(e -> createSimpleTask());
        panel.add(btn);

        return panel;
    }

    private JPanel buildComplexTaskPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Create ComplexTask"));

        panel.add(new JLabel("Task ID:"));
        complexIdField = new JTextField();
        panel.add(complexIdField);

        panel.add(new JLabel("Subtask IDs (ex: 1,2,3):"));
        subtaskIdsField = new JTextField();
        panel.add(subtaskIdsField);

        panel.add(new JLabel(""));
        JButton btn = new JButton("Create");
        btn.addActionListener(e -> createComplexTask());
        panel.add(btn);

        return panel;
    }

    private JPanel buildAssignPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Assign Task to Employee"));

        panel.add(new JLabel("Task ID (from pool):"));
        assignTaskIdField = new JTextField();
        panel.add(assignTaskIdField);

        panel.add(new JLabel("Employee ID:"));
        assignEmpIdField = new JTextField();
        panel.add(assignEmpIdField);

        panel.add(new JLabel(""));
        JButton btn = new JButton("Assign");
        btn.addActionListener(e -> assignTask());
        panel.add(btn);

        return panel;
    }

    private JPanel buildPoolPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                "Task Pool - toate taskurile create"));

        String[] cols = {"Task ID", "Type", "Details", "Duration (h)"};
        poolTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = new JTable(poolTableModel);
        table.setRowHeight(22);

        JButton refreshBtn = new JButton("Refresh Pool");
        refreshBtn.addActionListener(e -> refreshPool());

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(refreshBtn, BorderLayout.SOUTH);
        refreshPool();
        return panel;
    }

    private void createSimpleTask() {
        try {
            int id = Integer.parseInt(simpleIdField.getText().trim());
            int start = Integer.parseInt(startHourField.getText().trim());
            int end = Integer.parseInt(endHourField.getText().trim());

            if (taskManagement.findTaskById(id) != null) {
                JOptionPane.showMessageDialog(this,
                        "Task cu ID " + id + " exista deja!");
                return;
            }

            SimpleTask task = new SimpleTask(id, start, end);
            taskManagement.registerTask(task);
            simpleIdField.setText("");
            startHourField.setText("");
            endHourField.setText("");
            refreshPool();
            JOptionPane.showMessageDialog(this,
                    "SimpleTask#" + id + " creat! Duration=" + task.estimateDuration() + "h");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Valori invalide!");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void createComplexTask() {
        try {
            int id = Integer.parseInt(complexIdField.getText().trim());

            if (taskManagement.findTaskById(id) != null) {
                JOptionPane.showMessageDialog(this,
                        "Task cu ID " + id + " exista deja!");
                return;
            }

            ComplexTask ct = new ComplexTask(id);
            String subtaskIdsText = subtaskIdsField.getText().trim();

            if (!subtaskIdsText.isEmpty()) {
                for (String idStr : subtaskIdsText.split(",")) {
                    int subId = Integer.parseInt(idStr.trim());
                    Task found = taskManagement.findTaskById(subId);
                    if (found == null) {
                        JOptionPane.showMessageDialog(this,
                                "Subtask cu ID " + subId + " nu exista in pool!");
                        return;
                    }
                    ct.addTask(found);
                }
            }

            taskManagement.registerTask(ct);
            complexIdField.setText("");
            subtaskIdsField.setText("");
            refreshPool();
            JOptionPane.showMessageDialog(this,
                    "ComplexTask#" + id + " creat! Duration=" + ct.estimateDuration() + "h");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Valori invalide!");
        }
    }

    private void assignTask() {
        try {
            int taskId = Integer.parseInt(assignTaskIdField.getText().trim());
            int empId = Integer.parseInt(assignEmpIdField.getText().trim());

            Task task = taskManagement.findTaskById(taskId);
            if (task == null) {
                JOptionPane.showMessageDialog(this,
                        "Task cu ID " + taskId + " nu exista in pool!");
                return;
            }

            taskManagement.assignTaskToEmployee(empId, task);
            assignTaskIdField.setText("");
            assignEmpIdField.setText("");
            refreshPool();
            employeePanel.refreshTable();
            JOptionPane.showMessageDialog(this,
                    "Task#" + taskId + " asignat angajatului cu ID " + empId + "!");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Valori invalide!");
        }
    }

    public void refreshPool() {
        poolTableModel.setRowCount(0);
        Map<Integer, Task> pool = taskManagement.getTaskPool();
        for (Task t : pool.values()) {
            poolTableModel.addRow(new Object[]{
                    t.getIdTask(),
                    t.getClass().getSimpleName(),
                    t.toString(),
                    t.estimateDuration()
            });
        }
    }
}
