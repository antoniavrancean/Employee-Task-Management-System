package BusinessLogic;

import DataModel.Employee;
import DataModel.Task;
import DataAccess.TaskRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TaskManagement {
    private Map<Employee, List<Task>> map;
    private final Map<Integer, Task> taskPool;
    private final TaskRepository repository;


    public TaskManagement() {
        this.repository = new TaskRepository();
        this.map = repository.load();
        this.taskPool = new HashMap<>();
        rebuildTaskPool();
    }

    private void rebuildTaskPool(){
        for (List<Task> tasks : map.values()) {
            for (Task t : tasks) {
                taskPool.put(t.getIdTask(), t);
            }
        }
    }

    public void addEmployee(Employee employee){
        map.put(employee, new ArrayList<>());
        repository.save(map);
    }

    public void registerTask(Task task) {
        taskPool.put(task.getIdTask(), task);
    }

    public Task findTaskById(int idTask) {
        return taskPool.get(idTask);
    }

    public void assignTaskToEmployee(int idEmployee, Task task) {
        for (Employee e : map.keySet()) {
            if (e.getIdEmployee() == idEmployee) {
                map.get(e).add(task);
                taskPool.put(task.getIdTask(), task);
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
    public Map<Integer, Task> getTaskPool() { return taskPool; }
}
