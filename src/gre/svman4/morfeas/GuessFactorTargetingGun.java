package gre.svman4.morfeas;

import gre.svman4.useful.MotionState;
import java.awt.Color;
import java.awt.Graphics2D;
import robocode.Rules;

/**
 *
 *
 * Χρησιμοποιεί δεδομένα απο προηγούμενες βολές (επιτυχημένες ή όχι) απο το
 * robot προς τον αντίπαλο για να βρει μια γωνία επίθεσης έτσι ώστε να πετύχει
 * τον αντίπαλο.
 * <ol>
 * <li> <b>21/12/2018</b><br>Προσθήκη νέας παραμέτρου moveTime για την
 * στόχευση.Ελέγχεται πόσος χρόνος έχει περάσει από τότε που ο αντίπαλος
 * σταμάτησε για τελευταία φορά και το υπολογίζει στη στόχευση.
 *
 * </li>
 * </ol>
 *
 *
 * @date 3 Οκτ 2014
 * @author Manos Gerakianakis
 */
public class GuessFactorTargetingGun extends Gun {

    @Override
    public Color getColor() {
        return Color.GREEN;
    } // end of getColor()

    public Color getColor(double lower, double val, double higher) {
        double range = higher - lower;
        double value = Math.min(range, Math.max(val - lower, 0));
        double H = (range - value) / (range) * 0.4; // Hue (note 0.4 = Green, see
        // huge
        double S = 0.9; // Saturation
        double B = 0.9; // Brightness
        return Color.getHSBColor((float) H, (float) S, (float) B);
    } // end of getColor(double,double,double)

    @Override
    public double getFiringAngle(MotionState shooter, EnemyState enemy,
       double bulletPower) {
        
        double bulletVelocity = Rules.getBulletSpeed(bulletPower);
        
        float[] gunBuffer = enemy.getGunCurrentStatus(shooter.distance(enemy),
           enemy.velocity, enemy.relativePosition,enemy.moveTime);
        int mostVisited = (gunBuffer.length - 1) / 2;
        for (int i = 0; i < gunBuffer.length; i++) {
            if (gunBuffer[i] > gunBuffer[mostVisited]) {
                mostVisited = i;
            }
        }
        double binWidth = enemy.getMaxEscapeAngle(bulletVelocity) / (double) ((gunBuffer.length - 1) / 2);
        double angle = (enemy.lateralDirection * binWidth)
           * (mostVisited - ((gunBuffer.length - 1) / 2));
        return shooter.getAngleTo(enemy) + angle;
    }// end of getFiringAngle(RobotState,EnemyState,double)

    @Override
    public String getName() {
        return "GuessFactorTargeting";
    } // return getName()

    @Override
    public void onPaint(Graphics2D g) {

    } // end of onPaint(Graphics2D)
} // end of class GuessFactorTargetingGun
