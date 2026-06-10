import simulation.Highway;
import model.*;
import java.util.Random;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Highway h = new Highway();
        Random r = new Random();
        Scanner s = new Scanner(System.in);

        // Создание 30 случайных машин
        for (int i = 0; i < 30; i++) {
            int type = r.nextInt(4);
            boolean off = r.nextDouble() < 0.2;
            Car c;

            if (type == 0) {
                c = new Passenger(3.5 + r.nextDouble() * 1.5, 90 + r.nextDouble() * 30, off);
            } else if (type == 1) {
                c = new Taxi(3.5 + r.nextDouble() * 1.5, 90 + r.nextDouble() * 30, off);
            } else if (type == 2) {
                c = new Truck(6 + r.nextDouble() * 6, 60 + r.nextDouble() * 20, off);
            } else {
                c = new Bus(8 + r.nextDouble() * 4, 60 + r.nextDouble() * 20, off);
            }
            h.add(c);
        }

        for (int time = 0; time < 500; time++) {
            h.update();

            if (time % 100 == 0 && time > 0) {
                System.out.println("\n--- время " + time + " ---");
                h.stats();
                System.out.println("\n1-список 2-скорость 3-дистанция 4-тип 0-дальше");
                int cmd = s.nextInt();
                if (cmd == 1) h.list();
                if (cmd == 2) h.sortSpeed();
                if (cmd == 3) h.sortDist();
                if (cmd == 4) h.sortByType();
            }
        }

        System.out.println("\n--- ИТОГ ---");
        h.stats();
        s.close();
    }
}