package graphicalUserInterface;
import businessLogic.TaskManagement;
import businessLogic.Utility;

import javax.swing.*;

public class MainFrame extends JFrame {
    private final TaskManagement taskManagement;
    private final Utility utility;

    public MainFrame(TaskManagement taskManagement, Utility utility) {
        this.taskManagement = taskManagement;
        this.utility = utility;
        prepareGui();
    }

    private void prepareGui(){
        this.setSize(1000, 700);
        this.setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        EmployeePanel employeePanel = new EmployeePanel(taskManagement);
        TaskPanel taskPanel = new TaskPanel(taskManagement, employeePanel);
        StatisticsPanel statisticsPanel = new StatisticsPanel(taskManagement, utility);

        tabs.addTab("Employees & Tasks", employeePanel);
        tabs.addTab("Tasks", taskPanel);
        tabs.addTab("Statistics", statisticsPanel);

        this.setContentPane(tabs);
    }

}
