package dataModel;

public final class SimpleTask extends Task {
    private static final long serialVersionUID = 1L;

    private int startHour;
    private int endHour;

    public SimpleTask(int idTask, int startHour, int endHour) {
        super(idTask);
        //daca orele sunt invalide, eroare imediat
        if (startHour < 0 || startHour > 23 || endHour < 0 || endHour > 23) {
            throw new IllegalArgumentException("Hours must be between 0 and 23!");
        }
        this.startHour = startHour;
        this.endHour = endHour;
    }

    public int getStartHour() {return startHour;}
    public void setStartHour(int startHour) {this.startHour = startHour;}
    public int getEndHour() {return endHour;}
    public void setEndHour(int endHour) {this.endHour = endHour;}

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
