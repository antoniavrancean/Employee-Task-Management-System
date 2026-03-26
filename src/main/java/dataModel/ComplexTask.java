package dataModel;

import java.util.ArrayList;
import java.util.List;

public final class ComplexTask extends Task{
    private static final long serialVersionUID = 1L;

    private List<Task> subtasks;

    public ComplexTask(int idTask) {
        super(idTask);
        this.subtasks = new ArrayList<>();//lista goala de subtask-uri
    }

    public void addTask(Task task){
        subtasks.add(task);
    }

    public void deleteTask(Task task){
        subtasks.remove(task);
    }

    public List<Task> getSubtasks(){return subtasks;}

    //apelam recursiv estimateDuration pt fiecare subtask, indiferent daca e simple sau complex
    @Override
    public int estimateDuration() {
        int total = 0;
        for(Task t : subtasks){
            total += t.estimateDuration();
        }
        return total;
    }

    public void updateStatus(){
        if(subtasks.isEmpty()){
            return; //daca nu are subtask-uri, nu facem nimic
        }

        for(Task t: subtasks){
            //daca e cel putin un task necompletat, ne oprim
            if(!t.getStatusTask().equals("Completed")){
                setStatusTask("Uncompleted");
                return;
            }
        }
        setStatusTask("Completed");
    }

    @Override
    public String toString() {
        return "ComplexTask #" + getIdTask() +
                "{subtasks=" + subtasks.size() +
                "(duration = " + estimateDuration() + '}';
    }
}
