package gre.svman4.useful;

import java.awt.geom.Point2D;

/**
 * Περιγράφει ένα σημείο στο πεδίο μάχης.
 *
 * @date 26 Ιουλ 2014
 * @author Manos Gerakianakis
 */
public class FieldPoint extends Point2D.Double {

    private static final long serialVersionUID = 6797587839090734395L;

    public static double getAngleFromSides(double x, double y) {
        double angle = Math.atan2(x, y);
        while (angle < 0.0) {
            angle += 2.0 * Math.PI;
        }
        while (angle >= 2.0 * Math.PI) {
            angle -= 2.0 * Math.PI;
        }
        return angle;
    } // end of getAngleFromSideS(double,double)

    public FieldPoint() {
        super();
    } // end of constructor()

    public FieldPoint(double x, double y) {
        super(x, y);
    } // end of constructor()

    public FieldPoint(FieldPoint point) {
        super(point.x, point.y);
    }

    @Override
    public double distance(Point2D point) {
        double answer = super.distance(point);
        if (java.lang.Double.isNaN(answer) == true) {
            return 0;
        }
        return answer;
    }

    /**
     * Επιστρέφει την γωνία μεταξύ αυτού του σημείου και του σημείου FieldPoint.
     *
     * @param point Το σημείο που μας ενδιαφέρει.
     * @return double Με την γωνία σε radians.
     */
    public double getAngleTo(FieldPoint point) {
        return FieldPoint.getAngleFromSides(point.x - x, point.y - y);
    } // end of getAngleTo(FieldPoint)

    public FieldPoint getMeanPoint(FieldPoint point) {
        return new FieldPoint((x + point.x) / 2, (y + point.y) / 2);
    } // end of getMeanPoint(FieldPoint)

    /**
     * Βρίσκει ένα σημείο που βρίσκεται distance pixel μακριά, σε γωνία angle(σε
     * radians).
     *
     * @param distance Η απόσταση του σημείου απο αυτό το fieldPoint
     * @param angle Η γωνία σε radians
     * @return
     */
    public FieldPoint project(double distance, double angle) {
        return new FieldPoint(x + distance * Math.sin(angle),
           y + distance * Math.cos(angle));
    } // end of project
} // end of class FieldPoint
