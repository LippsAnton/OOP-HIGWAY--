package model;

import java.util.Random;

public class Taxi extends Passenger {
    private Random r = new Random();

    public Taxi(double l, double s, boolean o) {
        super(l, s, o);
    }

    public void checkStop() {
        if (!isStop() && r.nextInt(1000) < 3) {
            stopFor(3 + r.nextInt(5));
        }
    }
}