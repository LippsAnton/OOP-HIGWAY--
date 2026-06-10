package model;

import java.util.UUID;

public class Car {
    private String id;
    private double length;
    private double speed;
    private double maxSpeed;
    private double dist;
    private boolean offroad;
    private boolean stop;
    private int timer;

    public Car(double length, double maxSpeed, boolean offroad) {
        this.id = UUID.randomUUID().toString().substring(0, 5);
        this.length = length;
        this.speed = maxSpeed;
        this.maxSpeed = maxSpeed;
        this.dist = 0;
        this.offroad = offroad;
        this.stop = false;
        this.timer = 0;
    }

    public void move() {
        if (!stop) {
            dist = dist + (speed / 3.6);
        }
        if (timer > 0) {
            timer--;
            if (timer == 0) {
                stop = false;
                speed = maxSpeed;
            }
        }
    }

    public void brake() {
        if (!stop && speed > 0) {
            speed--;
            if (speed < 0) speed = 0;
        }
    }

    public void hardBrake() {
        if (!stop) {
            speed = speed - 15;
            if (speed < 0) speed = 0;
        }
    }

    public void gas() {
        if (!stop && speed < maxSpeed) {
            speed = speed + 5;
            if (speed > maxSpeed) speed = maxSpeed;
        }
    }

    public void stopFor(int sec) {
        stop = true;
        speed = 0;
        timer = sec * 10;
    }

    public String getId() { return id; }
    public double getLength() { return length; }
    public double getSpeed() { return speed; }
    public double getMaxSpeed() { return maxSpeed; }
    public double getDist() { return dist; }
    public boolean isOffroad() { return offroad; }
    public boolean isStop() { return stop; }
    public int getTimer() { return timer; }

    public void setSpeed(double speed) { this.speed = speed; }
    public void setDist(double dist) { this.dist = dist; }
    public void setStop(boolean stop) { this.stop = stop; }
    public void setTimer(int timer) { this.timer = timer; }
}