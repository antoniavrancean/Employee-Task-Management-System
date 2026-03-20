package DataModel;

import java.util.ArrayList;
import java.util.List;

public non-sealed class ComplexTask extends Task{
    private static final long serialVersionUID = 1L;

    private List<Task> subtasks;

    public ComplexTask(int idTask) {
        super(idTask);
        this.subtasks = new ArrayList<>();
    }

    public void addTask(Task task){
        subtasks.add(task);
    }

    public void deleteTask(Task task){
        subtasks.remove(task);
    }

    public List<Task> getSubtasks(){return subtasks;}

    @Override
    public int estimateDuration() {
        int total = 0;
        for(Task t : subtasks){
            total += t.estimateDuration();
        }
        return total;
    }

    @Override
    public String toString() {
        return "ComplexTask #" + getIdTask() +
                "{subtasks=" + subtasks.size() +
                "(duration = " + estimateDuration() + '}';
    }
}
