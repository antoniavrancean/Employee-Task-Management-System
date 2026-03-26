package businessLogic;

import dataModel.Employee;
import dataModel.Task;

import java.util.*;

public class Utility {
    private final TaskManagement taskManagement;

    public Utility(TaskManagement taskManagement) {
        this.taskManagement = taskManagement;
    }

    public List<String> filterEmployeesOver40Hours(){
        Map<Employee, List<Task>> map = taskManagement.getMap();
        List<Employee> filtered = new ArrayList<>();

        //construim lista cu angajatii care muncesc mai mult de 40 de ore
        for(Employee e : map.keySet()){
            int duration = taskManagement.calculateEmployeeWorkDuration(e.getIdEmployee());
            if(duration > 40){
                filtered.add(e);
            }
        }

        //sortam lista
        filtered.sort(Comparator.comparingInt(e -> taskManagement.calculateEmployeeWorkDuration(e.getIdEmployee())));

        //construim lista rezultat, sortata
        List<String> result = new ArrayList<>();
        for(Employee e : filtered){
            int duration = taskManagement.calculateEmployeeWorkDuration(e.getIdEmployee());
            result.add(e.getName() + " - " + duration + "h");
        }
        return result;
    }

    //cate task uir sunt completed si cate uncompleted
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
