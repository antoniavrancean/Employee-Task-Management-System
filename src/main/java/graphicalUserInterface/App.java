package graphicalUserInterface;

import businessLogic.TaskManagement;
import businessLogic.Utility;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TaskManagement taskManagement = new TaskManagement();
            Utility utility = new Utility(taskManagement);
            MainFrame frame = new MainFrame(taskManagement, utility);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
        });
    }
}
