package service;

import model.Employee;
import model.Task;
import repository.TaskRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TaskManagement {
    private Map<Employee, List<Task>> map;
    private final TaskRepository repository;


    public TaskManagement() {
        this.repository = new TaskRepository();
        this.map = repository.load();
    }

    public void addEmployee(Employee employee){
        map.put(employee, new ArrayList<>());
        repository.save(map);
    }

    public void assignTaskToEmployee(int idEmployee, Task task){
        for(Employee e : map.keySet()){
            if(e.getIdEmployee() == idEmployee){
                map.get(e).add(task);
                repository.save(map);
                return;
            }
        }
    }

    public int calculateEmployeeWorkDuration(int idEmployee){
        for(Employee e : map.keySet()){
            if(e.getIdEmployee() == idEmployee){
                int total = 0;
                for(Task t : map.get(e)){
                    if(t.getStatusTask().equals("Completed")){
                        total += t.estimateDuration();
                    }
                }
                return total;
            }
        }
        return 0;
    }

    public void modifyTaskStatus(int idEmployee, int idTask){
        for(Employee e : map.keySet()){
            if(e.getIdEmployee() == idEmployee){
                for(Task t : map.get(e)){
                    if(t.getIdTask() == idTask){
                        if(t.getStatusTask().equals("Completed")){
                            t.setStatusTask("Uncompleted");
                        } else {
                            t.setStatusTask("Completed");
                        }
                        repository.save(map);
                        return;
                    }
                }
            }
        }
    }

    public Map<Employee, List<Task>> getMap(){
        return map;
    }
}
