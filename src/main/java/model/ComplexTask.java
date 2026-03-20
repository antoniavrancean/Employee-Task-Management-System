package model;

import java.util.List;

public class ComplexTask extends Task{
    private List<Task> subtasks;

    public ComplexTask(int idTask, List<Task> subtasks) {
        super(idTask);
        this.subtasks = subtasks;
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
