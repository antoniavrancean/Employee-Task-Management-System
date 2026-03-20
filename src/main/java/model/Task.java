package model;

import java.io.Serializable;

public abstract class Task implements Serializable {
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

    public abstract int estimateDuration();

    @Override
    public String toString() {
        return "Task{" +
                "idTask=" + idTask +
                ", statusTask='" + statusTask + '\'' +
                '}';
    }
}
