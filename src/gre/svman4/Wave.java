package gre.svman4;

import gre.svman4.morfeas.EnemyState;
import gre.svman4.useful.FieldPoint;
import java.awt.Color;
import java.awt.Graphics2D;
import robocode.Rules;
import robocode.util.Utils;

/**
 * @date 8 Οκτ 2014
 * @author Manos Gerakianakis
 */
@Deprecated
public class Wave {

    private static final double MAX_ESCAPE_ANGLE = 0.9;
    private static final double BIN_WIDTH = MAX_ESCAPE_ANGLE
       / ((double) ((EnemyState.GUN_WAVE_BINS - 1) / 2));

    static int minMax(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
    /**
     * Η γωνία μεταξύ του robot Και του αντιπάλου.
     */
    public double bearing;
    double[] buffer;

    /**
     * Η ισχύς της σφαίρας.
     */
    public double bulletPower;
    /**
     * Η απόσταση που έχει καλύψει το κύμα επίθεσης.
     */
    public double distanceTraveled;
    /**
     * Η σχετική κατεύθυνση του αντιπάλο ανάλογα με την κατεύθυνση του robot.
     */
    public int lateralDirection;

    /**
     * Δείχνει το σημείο απ όπου ξεκίνησε η επίθεση.
     */
    public FieldPoint shootingLocation;

    /**
     * O αντίπαλος- στόχος της επίθεσης.
     */
    public EnemyState targetLocation;

    public Wave() {
    } // end of constructor(AdvancedRobot)

    public int currentBin() {
        
        double bin_Width = targetLocation
           .getMaxEscapeAngle(Rules.getBulletSpeed(bulletPower))
           / ((double) ((EnemyState.GUN_WAVE_BINS - 1) / 2));
        
        int bin = (int) Math.round(((Utils.normalRelativeAngle(
           shootingLocation.getAngleTo(targetLocation) - bearing))
           / (lateralDirection * bin_Width)) + (EnemyState.GUN_WAVE_BINS - 1) / 2);
        return Wave.minMax(bin, 0, EnemyState.GUN_WAVE_BINS - 1);

    }

    public double mostVisitedBearingOffset() {
        return (lateralDirection * BIN_WIDTH)
           * (mostVisitedBin() - ((EnemyState.GUN_WAVE_BINS - 1) / 2));
    } // end of mostVisitedBearingOffset()

    private int mostVisitedBin() {
        int mostVisited = (EnemyState.GUN_WAVE_BINS - 1) / 2;
        for (int i = 0; i < EnemyState.GUN_WAVE_BINS; i++) {
            if (buffer[i] > buffer[mostVisited]) {
                mostVisited = i;
            }
        }
        return mostVisited;
    } // end of mostVisitedBin()

    /**
     * @param g
     */
    public void onPaint(Graphics2D g) {
        FieldPoint temp ;
        g.setColor(Color.BLACK);
        temp = shootingLocation.project(distanceTraveled, bearing);
        g.drawLine((int) shootingLocation.x, (int) shootingLocation.y, (int) temp.x,
           (int) temp.y);
        g.setColor(Color.YELLOW);
        g.drawLine((int) shootingLocation.x, (int) shootingLocation.y,
           (int) targetLocation.x, (int) targetLocation.y);
    } // end of onPaint(Graphics2D)

} // end of class Wave
