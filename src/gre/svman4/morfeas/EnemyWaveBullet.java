package gre.svman4.morfeas;

import gre.svman4.useful.FieldPoint;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;
import robocode.util.Utils;

/**
 * Ένα κύμα επίθεσης του αντιπάλου προς το robot.
 *
 * @date 28 Αυγ 2014
 * @author Manos Gerakianakis
 */
public class EnemyWaveBullet extends gre.svman4.WaveBullet {

    // public double[] curStats;

    public EnemyWaveBullet() {
    } // end of constructor()

    private Color getColor(double lower, double val, double higher) {
        double range = higher - lower;
        double value = Math.min(range, Math.max(val - lower, 0));
        double H = (range - value) / (range) * 0.4; // Hue (note 0.4 = Green, see
        // huge
        double S = 0.9; // Saturation
        double B = 0.9; // Brightness
        return Color.getHSBColor((float) H, (float) S, (float) B);
    } // end of getColor(double,double,double)

    public float[] getEnemyCurrentStatus() {
        return enemy.getEnemyGunCurrentStatus(Math.abs(mineRobotVelocity), distanceToEnemyPosition,relativePosition);
    } // end of getCurrentStatus()

    double getshootingAngle(int OffsetBin) {
        double factor = (2 * ((double) OffsetBin) - EnemyState.GUN_WAVE_BINS - 1)
           / (EnemyState.GUN_WAVE_BINS - 1);
        double offsetAngle = factor
           * enemy.getMaxEscapeAngle(bulletVelocity * lateralDirection);
        double shootingAngle = offsetAngle + directAngle;
        return shootingAngle;
    } // end of getShootingAngle(int)

    @SuppressWarnings("unused")
		private Stroke getStroke(double min, double d, double max) {
        double range = max - min;
        double val = d - min;
        return new BasicStroke((float) ((val) / range) * 8);
        // return new BasicStroke((float) (range-val))/range);
    } // end of getStroke(double,double,double)

    /**
     * Αποθηκεύει στο σύστημα τα στατιστικά στοιχεία που μπορεί να ανασύρει από
     * την συγκεκριμμένη επίθεση.
     *
     * @param hitPoint
     */
    public void logEnemyHit(FieldPoint hitPoint) {
        enemy.logEnemyHit(this,getOffsetAngle(hitPoint));
//        enemy.logEnemyHit(Math.abs(mineRobotVelocity), distanceToEnemyPosition,
//           getOffsetAngle(hitPoint),relativePosition, bulletVelocity, lateralDirection);
    } // end of logEnemyHit

    /**
     * Επιστρέφει την γωνία απόκλισης
     *
     * @param targetLocation Το σημείο που στόχευσε ο αντίπαλος.
     * @return
     */
    public double getOffsetAngle(FieldPoint targetLocation) {
        double offsetAngle = (fireLocation.getAngleTo(targetLocation)
           - directAngle);
        return Utils.normalRelativeAngle(offsetAngle);
    } // end of getOffsetAngle(FieldPoint)

    public void onPaint(Graphics2D g) {
        float[] curStats = getEnemyCurrentStatus();
        // g.setStroke(new BasicStroke());
        g.setColor(Color.DARK_GRAY);
        // Βρίσκει την μικρότερη και μεγαλύτερη αξία.
        double max = Double.MIN_VALUE;
        double min = Double.MAX_VALUE;
        for (int j = 0; j < EnemyState.GUN_WAVE_BINS; j++) {
            if (curStats[j] < min) {
                min = curStats[j];
            } else if (curStats[j] > max) {
                max = curStats[j];
            }
        }
        double range = max - min;
        float val;// = d - min;
        FieldPoint temp1 = new FieldPoint();
        temp1.setLocation(fireLocation
           .project(distanceTraveled - 2 * bulletVelocity, getshootingAngle(0)));
        FieldPoint temp0 = fireLocation.project(distanceTraveled, directAngle);
        g.drawLine((int) fireLocation.x, (int) fireLocation.y, (int) temp0.x,
           (int) temp0.y);
        float radius;
        for (int j = 1; j < EnemyState.GUN_WAVE_BINS; j++) {
            temp0.setLocation(temp1);
            temp1.setLocation(fireLocation
               .project(distanceTraveled - 2 * bulletVelocity, getshootingAngle(j)));

            //g.setStroke(getStroke(min, curStats[j], max));
            g.setColor(getColor(min, curStats[j], max));
            val = (float) (curStats[j] - min);
            radius = (float) ((val / range) * 3 + 0.5);
            //g.drawLine((int) temp0.x, (int) temp0.y, (int) temp1.x, (int) temp1.y);
            g.fillOval((int) (temp1.x - radius), (int) (temp1.y - radius), (int) radius * 2, (int) radius * 2);
        }
    } // end of onPaint(Graphics2D)
} // end of class EnemyWave
