package BusinessLogic;

import DataModel.Employee;
import DataModel.Task;

import java.util.*;

public class Utility {
    private final TaskManagement taskManagement;

    public Utility(TaskManagement taskManagement) {
        this.taskManagement = taskManagement;
    }

    public List<String> filterEmployeesOver40Hours(){
        Map<Employee, List<Task>> map = taskManagement.getMap();
        List<Employee> filtered = new ArrayList<>();

        for(Employee e : map.keySet()){
            int duration = taskManagement.calculateEmployeeWorkDuration(e.getIdEmployee());
            if(duration > 40){
                filtered.add(e);
            }
        }

        filtered.sort(Comparator.comparingInt(e -> taskManagement.calculateEmployeeWorkDuration(e.getIdEmployee())));

        List<String> result = new ArrayList<>();
        for(Employee e : filtered){
            int duration = taskManagement.calculateEmployeeWorkDuration(e.getIdEmployee());
            result.add(e.getName() + " - " + duration + "h");
        }
        return result;
    }

    public Map<String, Map<String, Integer>> computeTaskStatusPerEmployee() {
        Map<Employee, List<Task>> map = taskManagement.getMap();
        Map<String, Map<String, Integer>> result = new LinkedHashMap<>();

        for (Employee e : map.keySet()) {
            int completed = 0;
            int uncompleted = 0;

            for (Task t : map.get(e)) {
                if (t.getStatusTask().equals("Completed")) {
                    completed++;
                } else {
                    uncompleted++;
                }
            }

            Map<String, Integer> statusMap = new LinkedHashMap<>();
            statusMap.put("Completed", completed);
            statusMap.put("Uncompleted", uncompleted);
            result.put(e.getName(), statusMap);
        }
        return result;
    }
}
