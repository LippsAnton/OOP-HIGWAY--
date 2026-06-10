package simulation;

import model.*;
import java.util.ArrayList;

public class Highway {
    private ArrayList<Car> cars = new ArrayList<>();
    private int accidents = 0;
    private int jams = 0;

    public void add(Car c) {
        cars.add(c);
    }

    private void sortByDistance() {
        for (int i = 0; i < cars.size() - 1; i++) {
            for (int j = i + 1; j < cars.size(); j++) {
                if (cars.get(i).getDist() < cars.get(j).getDist()) {
                    Car t = cars.get(i);
                    cars.set(i, cars.get(j));
                    cars.set(j, t);
                }
            }
        }
    }

    public void update() {
        sortByDistance();

        for (Car c : cars) {
            if (c instanceof Taxi) ((Taxi) c).checkStop();
            if (c instanceof Bus) ((Bus) c).checkStop();
        }

        for (int i = 0; i < cars.size() - 1; i++) {
            Car front = cars.get(i);
            Car rear = cars.get(i + 1);

            double d = front.getDist() - rear.getDist() - rear.getLength();

            if (d <= 0.5) {
                accidents++;
                continue;
            }

            double need = 3 * rear.getLength() * (rear.getSpeed() / 15.0);

            if (d < need && rear.isOffroad() && rear.getSpeed() < 10) {
                rear.setSpeed(5);
                continue;
            }

            if (d < need) {
                if (front.getSpeed() < rear.getSpeed()) {
                    rear.hardBrake();
                } else {
                    rear.brake();
                }
            } else if (d > 10 * rear.getLength()) {
                rear.gas();
            }
        }

        for (Car c : cars) c.move();

        for (int i = cars.size() - 1; i >= 0; i--) {
            if (cars.get(i).getDist() >= 10000) {
                cars.remove(i);
            }
        }

        int slow = 0;
        for (Car c : cars) {
            if (c.getSpeed() < 10 && !c.isStop()) {
                slow++;
                if (slow >= 3) {
                    jams++;
                    break;
                }
            } else {
                slow = 0;
            }
        }
    }

    public void stats() {
        System.out.println(getStatsText());
    }

    public String getStatsText() {
        double avg = 0;
        int pc = 0, tx = 0, tr = 0, bs = 0, off = 0;
        for (Car c : cars) {
            avg += c.getSpeed();
            if (c instanceof Passenger && !(c instanceof Taxi)) pc++;
            if (c instanceof Taxi) tx++;
            if (c instanceof Truck && !(c instanceof Bus)) tr++;

            if (c instanceof Bus) bs++;
            if (c.isOffroad()) off++;
        }
        if (cars.size() > 0) avg = avg / cars.size();
        return String.format(
                "Скорость: %.0f км/ч\nМашин: %d (Л:%d Т:%d Г:%d А:%d)\nВнедорожников: %d\nАварий: %d\nПробок: %d",
                avg, cars.size(), pc, tx, tr, bs, off, accidents, jams
        );
    }

    public void list() {
        for (Car c : cars) {
            String t = "";
            if (c instanceof Taxi) t = "Такси";
            else if (c instanceof Bus) t = "Автобус";
            else if (c instanceof Truck) t = "Груз";
            else if (c instanceof Passenger) t = "Легк";
            System.out.println(c.getId() + " " + t + " " + Math.round(c.getSpeed()) + " " + Math.round(c.getDist()));
        }
    }

    public void sortSpeed() {
        for (int i = 0; i < cars.size() - 1; i++) {
            for (int j = i + 1; j < cars.size(); j++) {
                if (cars.get(i).getSpeed() < cars.get(j).getSpeed()) {
                    Car t = cars.get(i);
                    cars.set(i, cars.get(j));
                    cars.set(j, t);
                }
            }
        }
        list();
    }

    public void sortDist() {
        for (int i = 0; i < cars.size() - 1; i++) {
            for (int j = i + 1; j < cars.size(); j++) {
                if (cars.get(i).getDist() < cars.get(j).getDist()) {
                    Car t = cars.get(i);
                    cars.set(i, cars.get(j));
                    cars.set(j, t);
                }
            }
        }
        list();
    }

    public void sortByType() {
        for (int i = 0; i < cars.size() - 1; i++) {
            for (int j = i + 1; j < cars.size(); j++) {
                int ti = getTypeIndex(cars.get(i));
                int tj = getTypeIndex(cars.get(j));
                if (ti > tj) {
                    Car t = cars.get(i);
                    cars.set(i, cars.get(j));
                    cars.set(j, t);
                }
            }
        }
        list();
    }

    public void sortBySpeed() {
        sortSpeed();
    }

    public void sortByDist() {
        sortDist();
    }

    public ArrayList<Car> getCars() {
        return cars;
    }

    private int getTypeIndex(Car c) {
        if (c instanceof Bus) return 3;
        if (c instanceof Truck) return 2;
        if (c instanceof Taxi) return 1;
        return 0;
    }
}