package gre.svman4.morfeas;

import gre.svman4.WaveBullet;
import gre.svman4.useful.FieldPoint;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;
import robocode.util.Utils;

/**
 * Η κλάσση αυτή περιγράφει μια επίθεση απο το robot μας προς τον αντίπαλο.
 *
 * @date 04 Οκτ 2014
 * @author Manos Gerakianakis
 */
public class MineWaveBullet extends WaveBullet {

    /**
     * Η ταχύτητα του αντιπάλου την ώρα της επίθεσης.
     */
    public double enemyVelocity;

    /**
     * Η προηγούμενη καταγεγγραμμένη ταχύτητα του αντιπάλου.
     */
    public double lastEnemyVelocity;
    /**
     * Ο χρόνος που έχει περάσει απο την τελευταία φορά που κινήθηκε ο αντίπαλος
     */
    public int moveTime;
    public boolean paint = false;

    private Color getColor(double lower, double val, double higher) {
        double range = higher - lower;
        double value = Math.min(range, Math.max(val - lower, 0));
        double H = (value) / (range) * 0.4; // Hue (note 0.4 = Green, see
        // huge
        double S = 0.9; // Saturation
        double B = 0.9; // Brightness
        return Color.getHSBColor((float) H, (float) S, (float) B);
    } // end of getColor(double,double,double)

    private float[] getCurrentStatus() {
        return enemy.getGunCurrentStatus(this.distanceToEnemyPosition,
           enemyVelocity, relativePosition, moveTime);
    } // end of getCurrentStatus()

    @Override
    public int getFactorIndex(FieldPoint targetLocation) {
        double offsetAngle = (fireLocation.getAngleTo(targetLocation)
           - directAngle);
        double factor = Utils.normalRelativeAngle(offsetAngle)
           / enemy.getMaxEscapeAngle(bulletVelocity) * lateralDirection;

        return (int) limit(0,
           (factor * ((EnemyState.GUN_WAVE_BINS - 1) / 2)) + ((EnemyState.GUN_WAVE_BINS - 1) / 2),
           EnemyState.GUN_WAVE_BINS - 1);
    } // end of getFactorIndex(FieldPoint)

    double getShootingAngle(int OffsetBin) {
        double factor = (2 * ((double) OffsetBin) - EnemyState.GUN_WAVE_BINS - 1)
           / (EnemyState.GUN_WAVE_BINS - 1);
        double offsetAngle = factor
           * enemy.getMaxEscapeAngle(bulletVelocity * lateralDirection);
        double shootingAngle = offsetAngle + directAngle;
        return shootingAngle;
    } // end of getShootingAngle(int)

    private Stroke getStroke(double min, double d, double max) {
        double range = max - min;
        double val = d - min;
        return new BasicStroke((float) ((val) / range) * 5);
        // return new BasicStroke((float) (range-val))/range);
    } // end of getStroke(double,double,double)

    /**
     * Αποθηκεύει το αποτέλεσμα απο την επίθεση στα στατιστικά στοιχεία του
     * αντιπάλου.
     */
    public void logGunHit() {
        //logGunHit(enemy);
        enemy.logGunHit(this, getOffsetAngle(enemy));
    } // end of logEnemyHit()

    /**
     * Αποθηκεύει τις απαραίτητες πληροφορίες στο profile στόχευσης για τον
     * συγκεκριμμένο αντίπαλο.
     *
     * @param hitPoint Το σημείο όπου βρέθηκε ο αντίπαλος όταν τον έφτασε το
     * κύμα επίθεσης.
     */
    public void logGunHit(FieldPoint hitPoint) {
        enemy.logGunHit(this, getOffsetAngle(hitPoint));
        //enemy.logGunHit(distanceToEnemyPosition, enemyVelocity, getOffsetAngle(hitPoint), relativePosition, bulletVelocity, lateralDirection, this.moveTime);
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
        if (!paint) {
            return;
        }

        float curStats[] = getCurrentStatus();
        double max = curStats[0];
        double min = curStats[0];
        for (int j = 1; j < EnemyState.GUN_WAVE_BINS; j++) {
            if (curStats[j] < min) {
                min = curStats[j];
            } else if (curStats[j] > max) {
                max = curStats[j];
            }
        }
        g.setStroke(new BasicStroke());
        g.setColor(Color.BLACK);

        FieldPoint temp1 = fireLocation.project(distanceTraveled - bulletVelocity,
           getShootingAngle(0));
        FieldPoint temp0 = fireLocation.project(distanceTraveled, directAngle);
        // Σχεδιάζει μια γραμμή από το σημείο έναρξης της επίθεσης, μέχρι το σημείο που έχει φτάσει η επίθεση, στην γωνία επίθεσης.
        g.drawLine((int) fireLocation.x, (int) fireLocation.y, (int) temp0.x, (int) temp0.y);

        for (int j = 1; j < EnemyState.GUN_WAVE_BINS; j++) {
            temp0.setLocation(temp1);
            temp1.setLocation(
               fireLocation.project(distanceTraveled - bulletVelocity, getShootingAngle(j)));
            g.setStroke(getStroke(min, curStats[j], max));
            g.setColor(getColor(min, curStats[j], max));
            g.drawLine((int) temp0.x, (int) temp0.y, (int) temp1.x, (int) temp1.y);
            g.fillOval((int) temp1.x - 1, (int) temp1.y - 1, 2, 2);
        }
    } // end of onPaint()
} // end of class MineWaveBullet
