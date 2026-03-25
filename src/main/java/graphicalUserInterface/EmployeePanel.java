package graphicalUserInterface;

import businessLogic.TaskManagement;
import dataModel.Employee;
import dataModel.Task;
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
                "Task ID", "Task Type", "Status", "Duration (h)"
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
    private JPanel buildActionsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 5, 5));

        // Modify status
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

        // Calculate duration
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

    public void refreshTable() {
        tableModel.setRowCount(0);
        Map<Employee, List<Task>> map = taskManagement.getMap();
        for (Employee e : map.keySet()) {
            List<Task> tasks = map.get(e);
            if (tasks.isEmpty()) {
                tableModel.addRow(new Object[]{
                        e.getIdEmployee(), e.getName(),
                        "-", "-", "-", "-"
                });
            } else {
                for (Task t : tasks) {
                    tableModel.addRow(new Object[]{
                            e.getIdEmployee(), e.getName(),
                            t.getIdTask(),
                            t.getClass().getSimpleName(),
                            t.getStatusTask(),
                            t.estimateDuration()
                    });
                }
            }
        }
    }
}
