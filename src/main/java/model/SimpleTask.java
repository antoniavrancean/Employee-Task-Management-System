package model;

public class SimpleTask extends Task {
    private int startHour;
    private int endHour;

    public SimpleTask(int idTask, int startHour, int endHour) {
        super(idTask);
        this.startHour = startHour;
        this.endHour = endHour;
    }

    @Override
    public int estimateDuration() {
        if(endHour >= startHour)    return endHour - startHour;
        else return 24 - startHour + endHour ;
    }

    @Override
    public String toString() {
        return "SimpleTask #" + + getIdTask() +
                "{status: " + getStatusTask() +
                ", duration = " + estimateDuration() +
                "}";
    }
}
