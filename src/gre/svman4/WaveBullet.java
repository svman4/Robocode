package gre.svman4;

import gre.svman4.morfeas.EnemyState;
import gre.svman4.useful.FieldPoint;
import java.awt.geom.Line2D;
import robocode.util.Utils;

/**
 * @date 04 Οκτ 2014
 * @author Manos Gerakianakis
 */
public class WaveBullet {

    public static double limit(double min, double value, double max) {
        return Math.max(min, Math.min(value, max));
    } // end of limit(double,double,double)

    /**
     * Η ταχύτητα της σφαίρας.
     */
    public double bulletVelocity;
    /**
     * Η γωνία μεταξύ επιτιθέμενου και αμυνόμενου την στιγμή της επίθεσης.
     */
    public double directAngle;
    /**
     * Η απόσταση απο τον αντίπαλο την ώρα της επίθεσης.
     */
    public double distanceToEnemyPosition;
    /**
     * Η απόσταση που έχει διανύσει η επίθεση.
     */
    public double distanceTraveled = 0;
    public EnemyState enemy;
    /**
     * Δείχνει το σημείο απ όπου ξεκίνησε η επίθεση.
     */
    public FieldPoint fireLocation;
    public long fireTime;
    /**
     * Η σχετική κατεύθυνση του αντιπάλο ανάλογα με την κατεύθυνση του robot.
     */
    public int lateralDirection;
    /**
     * Η σχετική θέση στο πεδίο.
     */
    public int relativePosition;
    /**
     * Η ταχύτητα του robot την ώρα της επίθεσης.
     */
    public double mineRobotVelocity;

    /**
     * Υπολογίζει την απόσταση του σημείου point έως την ευθεία απο την αρχή της
     * επίθεσης προς την κατεύθυνση της επίθεσης.
     *
     * @param point Το σημείο μέτρησης.
     * @return double Η απόσταση του σημείου.
     */
    public double distanceFromCenterLine(FieldPoint point) {
        Line2D line = getShootingLine();
        return line.ptLineDist(point);
    } // end of distanceFromCenterLine(FieldPoint)

    public double distanceSqFromCenterLine(FieldPoint point) {
        Line2D line = getShootingLine();
        return line.ptLineDistSq(point);
    } // end of distanceSqFromCenterLine(FieldPoint)

    public int getFactorIndex(FieldPoint targetLocation) {
        double offsetAngle = (fireLocation.getAngleTo(targetLocation)
           - directAngle);
        double factor = Utils.normalRelativeAngle(offsetAngle)
           / enemy.getMaxEscapeAngle(bulletVelocity) * lateralDirection;

        return (int) limit(0, (factor * ((EnemyState.GUN_WAVE_BINS - 1) / 2))
           + ((EnemyState.GUN_WAVE_BINS - 1) / 2), EnemyState.GUN_WAVE_BINS - 1);
    } // end of getFactorIndex(FieldPoint)

    public Line2D getShootingLine() {
        FieldPoint temp = fireLocation.project(distanceTraveled, directAngle);
        Line2D line = new Line2D.Double();
        line.setLine(fireLocation, temp);
        return line;
    } // ed of getShootingLine()

} // end of class WaveBullet
