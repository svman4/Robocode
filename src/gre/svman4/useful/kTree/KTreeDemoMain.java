package gre.svman4.useful.kTree;

import java.util.ArrayList;
import java.util.Random;

public class KTreeDemoMain {

    public static void main(String argp[]) {
        System.out.println("Start----------------");
        double limit[][] = { { 0, 300 }, { -300, 300 }, { -500, -200 } };
        int sizePerNode = 5;
        Random random = new Random();
        KTree tree = new KTree(limit, sizePerNode);
        // Δημιουργία randomPointNumber τυχαίων σημείων //
        int randomPointNumber = 100000;
        for (int i = 0; i < randomPointNumber; i++) {
            Point point = new Point();
            point.place = new double[3];
            point.info = null;
            point.place[0] = random.nextDouble() * (limit[0][1] - limit[0][0]) + limit[0][0];
            point.place[1] = random.nextDouble() * (limit[1][1] - limit[1][0]) + limit[1][0];
            point.place[2] = random.nextDouble() * (limit[2][1] - limit[2][0]) + limit[2][0];
            // System.out.println((i + 1) + ", " + point);
            tree.insert(point);
        }

        System.out.println("insert complete ----------------");

        // Αναζήτηση γειτονικών σημείων που βρίσκονται δίπλα από το σημείο point.
        double border = 10;
        int minPointWanted = 15; // Ο αριθμός των σημείων που κατ' ελάχιστο πρέπει να μας επιστρέψει η αναζήτηση.
        Point point = new Point();
        point.place = new double[3];
        point.info = null;
        point.place[0] = random.nextDouble() * ((limit[0][1] - border) - (limit[0][0] + border))
                + (limit[0][0] + border);
        point.place[1] = random.nextDouble() * ((limit[1][1] - border) - (limit[1][0] + border))
                + (limit[1][0] + border);
        point.place[2] = random.nextDouble() * ((limit[2][1] - border) - (limit[2][0] + border))
                + (limit[2][0] + border);
        System.out.println("Search for " + point);

        ArrayList<Point> answer = new ArrayList<Point>();

        int trying = 0;
        do {
            trying++;
            double[][] place = new double[3][2];
            place[0][0] = point.place[0] - border * trying;
            place[0][1] = point.place[0] + border * trying;
            place[1][0] = point.place[1] - border * trying;
            place[1][1] = point.place[1] + border * trying;
            place[2][0] = point.place[2] - border * trying;
            place[2][1] = point.place[2] + border * trying;

            answer.clear();
            tree.query(place, answer);
        } while (tree.getSize() > 15 && answer.size() < minPointWanted);
        System.out.println("Need " + minPointWanted + " point, get " + answer.size() + ".");
        // System.out.println(answer);

    } // end of main
} // end of class