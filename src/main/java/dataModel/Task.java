package dataModel;

import java.io.Serializable;

public abstract sealed class Task implements Serializable permits ComplexTask, SimpleTask {
    private static final long serialVersionUID = 1L;

    private int idTask;
    private String statusTask;

    public Task(int idTask) {
        this.idTask = idTask;
        this.statusTask = "Uncompleted";
    }

    public int getIdTask() {return idTask;}
    public void setIdTask(int idTask) {this.idTask = idTask;}
    public String getStatusTask() {return statusTask;}
    public void setStatusTask(String statusTask) {this.statusTask = statusTask;}

    //metoda abstracta, implementata de clasele derivate (Simple si Complex Task)
    public abstract int estimateDuration();

    @Override
    public String toString() {
        return "Task{" +
                "idTask=" + idTask +
                ", statusTask='" + statusTask + '\'' +
                '}';
    }
}
