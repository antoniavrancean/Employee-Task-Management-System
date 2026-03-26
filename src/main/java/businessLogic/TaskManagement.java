package businessLogic;

import dataModel.ComplexTask;
import dataModel.Employee;
import dataModel.Task;
import dataAccess.TaskRepository;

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

    //readaugam task urile noi in pool
    private void rebuildTaskPool(){
        for (List<Task> tasks : map.values()) {
            for (Task t : tasks) {
                taskPool.put(t.getIdTask(), t); //un int si un task (map)
            }
        }
    }

    public void addEmployee(Employee employee){
        map.put(employee, new ArrayList<>());
        repository.save(map);
    }


    public void assignTaskToEmployee(int idEmployee, Task task) {
        //parcurgem toti angajatii din map dupa cheie, verificam daca angakatul curent e cel cautat (dupa id)
        for (Employee e : map.keySet()) {
            if (e.getIdEmployee() == idEmployee) {
                //luam lista de task-uri a angajatului si adaugam task-ul nou
                map.get(e).add(task);
                taskPool.put(task.getIdTask(), task);//adaugam task ul in pool, ca sa il putem gasi mai tarziu
                repository.save(map);
                return;
            }
        }
    }

    //calculam durata doar a task-urilor "Completed"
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
        return 0;//daca angajatul nu a fost gasit
    }

    public void modifyTaskStatus(int idEmployee, int idTask){
        for(Employee e : map.keySet()){
            //cautam dupa id employee
            if(e.getIdEmployee() == idEmployee){
                for(Task t : map.get(e)){
                    //cautam task-ul anume
                    if(t.getIdTask() == idTask){
                        //schimbam
                        if(t.getStatusTask().equals("Completed")){
                            t.setStatusTask("Uncompleted");
                        } else {
                            t.setStatusTask("Completed");
                        }
                        updateComplexTaskStatuses(map.get(e));
                        repository.save(map);
                        return;
                    }
                }
            }
        }
    }

    //daca toate subtask-urile sunt completed, si task ul complex e completed
    private void updateComplexTaskStatuses(List<Task> tasks){
        for(Task t : tasks){
            if(t instanceof ComplexTask complexTask){
                complexTask.updateStatus();
            }
        }
    }

    public Map<Employee, List<Task>> getMap(){
        return map;
    }
    public Map<Integer, Task> getTaskPool() { return taskPool; }
}
