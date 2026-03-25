package graphicalUserInterface;

import businessLogic.TaskManagement;
import businessLogic.Utility;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class StatisticsPanel extends JPanel {
    private final Utility utility;

    private JTextArea filterResultArea;
    private DefaultTableModel statusTableModel;

    public StatisticsPanel(TaskManagement taskManagement, Utility utility) {
        this.utility = utility;
        prepareGui();
    }

    private void prepareGui() {
        this.setLayout(new GridLayout(2, 1, 10, 10));
        this.add(buildFilterPanel());
        this.add(buildStatusPanel());
    }

    private JPanel buildFilterPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder(
                "Utility (a): Angajati cu work duration > 40h, sortati ascendent"));

        filterResultArea = new JTextArea();
        filterResultArea.setEditable(false);
        filterResultArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JButton runBtn = new JButton("Run Filter");
        runBtn.addActionListener(e -> runFilter());

        panel.add(new JScrollPane(filterResultArea), BorderLayout.CENTER);
        panel.add(runBtn, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder(
                "Utility (b): Completed / Uncompleted tasks per angajat"));

        String[] cols = {"Employee Name", "Completed", "Uncompleted"};
        statusTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = new JTable(statusTableModel);

        JButton computeBtn = new JButton("Compute Statistics");
        computeBtn.addActionListener(e -> computeStatistics());

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(computeBtn, BorderLayout.SOUTH);
        return panel;
    }

    private void runFilter() {
        List<String> result = utility.filterEmployeesOver40Hours();
        filterResultArea.setText("");
        if (result.isEmpty()) {
            filterResultArea.setText("Niciun angajat cu mai mult de 40h.");
        } else {
            for (String line : result) {
                filterResultArea.append(line + "\n");
            }
        }
    }

    private void computeStatistics() {
        statusTableModel.setRowCount(0);
        Map<String, Map<String, Integer>> data =
                utility.computeTaskStatusPerEmployee();
        for (String empName : data.keySet()) {
            Map<String, Integer> statusMap = data.get(empName);
            statusTableModel.addRow(new Object[]{
                    empName,
                    statusMap.get("Completed"),
                    statusMap.get("Uncompleted")
            });
        }
    }
}
