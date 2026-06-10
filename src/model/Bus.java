package model;

public class Bus extends Truck {
    private double lastStop = 0;

    public Bus(double l, double s, boolean o) {
        super(l, s, o);
    }

    public void checkStop() {
        if (!isStop() && getDist() - lastStop >= 1000) {
            stopFor(5);
            lastStop = getDist();
        }
    }
}