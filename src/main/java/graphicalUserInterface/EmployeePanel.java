package graphicalUserInterface;

import businessLogic.TaskManagement;
import dataModel.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import java.util.Map;

public class EmployeePanel extends JPanel {
    private final TaskManagement taskManagement;

    private JTextField idField;
    private JTextField nameField;
    private JTextField empIdStatusField;
    private JTextField taskIdStatusField;
    private JTextField empIdDurationField;
    private JLabel durationResultLabel;
    private DefaultTableModel tableModel;
    private JTextField complexTaskIdDeleteField;
    private JTextField subtaskIdDeleteField;

    public EmployeePanel(TaskManagement taskManagement) {
        this.taskManagement = taskManagement;
        prepareGui();
    }

    private void prepareGui(){
        this.setLayout(new BorderLayout(10, 10));
        this.add(buildAddEmployeePanel(), BorderLayout.NORTH);
        this.add(buildTablePanel(), BorderLayout.CENTER);
        this.add(buildActionsPanel(), BorderLayout.SOUTH);
        refreshTable();
    }

    private JPanel buildAddEmployeePanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Add Employee"));

        panel.add(new JLabel("ID:"));
        idField = new JTextField(5);
        panel.add(idField);

        panel.add(new JLabel("Name:"));
        nameField = new JTextField(15);
        panel.add(nameField);

        JButton addBtn = new JButton("Add Employee");
        addBtn.addActionListener(e -> addEmployee());
        panel.add(addBtn);

        return panel;
    }
    private JScrollPane buildTablePanel() {
        String[] columns = {
                "Employee ID", "Employee Name",
                "Task ID", "Task Type", "Status", "Duration (h)", "Subtasks"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(22);
        return new JScrollPane(table);
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        Map<Employee, List<Task>> map = taskManagement.getMap();

        for (Employee e : map.keySet()) {
            List<Task> tasks = map.get(e);
            if (tasks.isEmpty()) {
                tableModel.addRow(new Object[]{
                        e.getIdEmployee(), e.getName(),
                        "-", "-", "-", "-", "-"
                });
            } else {
                for (Task t : tasks) {
                    tableModel.addRow(new Object[]{
                            e.getIdEmployee(), e.getName(),
                            t.getIdTask(),
                            t.getClass().getSimpleName(),
                            t.getStatusTask(),
                            t.estimateDuration(),
                            buildSubtasksText(t) // coloana noua
                    });
                }
            }
        }
    }

    private String buildSubtasksText(Task task) {
        if (task instanceof SimpleTask) {
            return "-"; // SimpleTask nu are subtaskuri
        }

        if (task instanceof ComplexTask ct) {
            if (ct.getSubtasks().isEmpty()) {
                return "no subtasks";
            }
            StringBuilder sb = new StringBuilder();
            buildSubtasksTextRecursive(ct, sb, 0);
            return sb.toString();
        }

        return "-";
    }

    private void buildSubtasksTextRecursive(ComplexTask ct, StringBuilder sb, int level) {
        for (Task subtask : ct.getSubtasks()) {
            // indentare pentru nivel de adancime
            for (int i = 0; i < level; i++) {
                sb.append("  ");
            }
            sb.append(subtask.getClass().getSimpleName())
                    .append("#").append(subtask.getIdTask())
                    .append(" [").append(subtask.getStatusTask()).append("]")
                    .append(" ").append(subtask.estimateDuration()).append("h");

            // daca subtaskul e si el ComplexTask, mergem recursiv
            if (subtask instanceof ComplexTask subCt) {
                sb.append("\n");
                buildSubtasksTextRecursive(subCt, sb, level + 1);
            } else {
                sb.append("\n");
            }
        }
    }

    private JPanel buildActionsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 5, 5));

        //modificam statusul
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.setBorder(BorderFactory.createTitledBorder(
                "Modify Task Status (toggle Completed / Uncompleted)"));
        statusPanel.add(new JLabel("Employee ID:"));
        empIdStatusField = new JTextField(5);
        statusPanel.add(empIdStatusField);
        statusPanel.add(new JLabel("Task ID:"));
        taskIdStatusField = new JTextField(5);
        statusPanel.add(taskIdStatusField);
        JButton modifyBtn = new JButton("Toggle Status");
        modifyBtn.addActionListener(e -> modifyStatus());
        statusPanel.add(modifyBtn);
        panel.add(statusPanel);

        //calc durata
        JPanel durationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        durationPanel.setBorder(BorderFactory.createTitledBorder(
                "Calculate Work Duration (only Completed tasks)"));
        durationPanel.add(new JLabel("Employee ID:"));
        empIdDurationField = new JTextField(5);
        durationPanel.add(empIdDurationField);
        JButton calcBtn = new JButton("Calculate");
        calcBtn.addActionListener(e -> calculateDuration());
        durationPanel.add(calcBtn);
        durationPanel.add(new JLabel("Result:"));
        durationResultLabel = new JLabel("---");
        durationPanel.add(durationResultLabel);
        panel.add(durationPanel);

        //stergem un task
        JPanel deletePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        deletePanel.setBorder(BorderFactory.createTitledBorder(
                "Delete Task from ComplexTask"));
        deletePanel.add(new JLabel("Complex Task ID:"));
        complexTaskIdDeleteField = new JTextField(5);
        deletePanel.add(complexTaskIdDeleteField);
        deletePanel.add(new JLabel("Subtask ID to delete:"));
        subtaskIdDeleteField = new JTextField(5);
        deletePanel.add(subtaskIdDeleteField);
        JButton deleteBtn = new JButton("Delete Subtask");
        deleteBtn.addActionListener(e -> deleteSubtask());
        deletePanel.add(deleteBtn);
        panel.add(deletePanel);
        return panel;
    }

    private void addEmployee() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name cannot be empty!");
                return;
            }
            taskManagement.addEmployee(new Employee(id, name));
            idField.setText("");
            nameField.setText("");
            refreshTable();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid ID!");
        }
    }

    private void deleteSubtask() {
        try {
            int complexTaskId = Integer.parseInt(complexTaskIdDeleteField.getText().trim());
            int subtaskId = Integer.parseInt(subtaskIdDeleteField.getText().trim());

            taskManagement.deleteTaskFromComplexTask(complexTaskId, subtaskId);

            complexTaskIdDeleteField.setText("");
            subtaskIdDeleteField.setText("");
            refreshTable();
            JOptionPane.showMessageDialog(this,
                    "Subtask#" + subtaskId + " sters din ComplexTask#" + complexTaskId + "!");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Valori invalide!");
        }
    }

    private void modifyStatus() {
        try {
            int empId = Integer.parseInt(empIdStatusField.getText().trim());
            int taskId = Integer.parseInt(taskIdStatusField.getText().trim());
            taskManagement.modifyTaskStatus(empId, taskId);
            refreshTable();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid ID!");
        }
    }

    private void calculateDuration() {
        try {
            int empId = Integer.parseInt(empIdDurationField.getText().trim());
            int duration = taskManagement.calculateEmployeeWorkDuration(empId);
            durationResultLabel.setText(duration + " h");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid ID!");
        }
    }

}
