/**
 * Dec 4, 2016 - 5:11:23 PM
 *
 */
package gre.svman4.guns.mellee;

import gre.svman4.enemies.Enemy;
import gre.svman4.guns.GunInformation;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.RobotState;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.HashMap;

/**
 *
 * Υπολογίζει μια γωνία στόχευσης που περιλαμβάνει τους περισσότερους
 * αντιπάλους. Χρησιμοποιείται σε στρατηγική πολλών αντιπάλων(mellee) όπου το
 * πεδίο είναι γεμάτο αντιπάλους. Συνήθως πάνω από 4 αντιπάλους.
 * <h2> Βελτιώσεις</h2>
 * <ol>
 * <li> Υπολογισμός δύναμης σφαίρας <i>getBulletPower()</i>
 * </li>
 * </ol>
 * <br>
 * <ul>
 * <li><b> 15/12/2018</b>
 * <ol>
 *
 * <li>Fix bug <br><b>Μηδενισμός πίνακα <i>segment</i>.</b><br> Δε μηδενίζονταν
 * σε κάθε βολή με αποτέλεσμα μετά απο ορισμένες βολές να υπάρχει λάθος
 * στόχευση</li>
 * <li>
 * <b>Bin smoothing</b> στο πίνακα που χρησιμοποιεί το όπλο για καλύτερη
 * ακρίβεια.<br>
 * </li>
 * </ol>
 * <li>
 * <b>19/12/2016 -&nbsp;Αλλαγή της δομής του όπλου.</b>
 *
 * <ol>
 * <li>
 * <p>
 * Το πεδίο μάχης χωρίζεται σε <i>SEGMENT_SIZE</i> κομμάτια(segment).
 * </p>
 * </li>
 * <li>
 * <p>
 * Κάθε κομμάτι περιλάμβανει μια γωνία του πεδίου, το εύρος του βρίσκεται με το
 * τύπο <b>Math.PI*2/SEGMENT_SIZE</b>.
 * </p>
 * </li>
 * <li>
 * <p>
 * Η βαθμολογία κάθε κομματιού εξαρτάται απο το πόσα αντίπαλα robot υπάρχουν σε
 * αυτό το πεδίο, και απο την ενέργεια τους ως προς το robot. Αμέσως μετά την
 * βαθμολόγηση όλων των κομματιών βρίσκεται το καλύτερο και το όπλο επιστρέφει
 * τη γωνία στόχευσης για αυτό το κομμάτι.
 * </p>
 * </li>
 * </ol>
 * </li>
 *
 * <li>
 * <b>5/12/2016 - Δημιουργία όπλου</b></li>
 * </ul>
 *
 *
 * @author Manos Gerakianakis
 */
public class AreaTargetingGun extends MelleeGun {

    /**
     * Το πλήθος των segment που χωρίζεται ο χώρος.
     */
    private static final int SEGMENT_SIZE = 45;
    /**
     * Η απόσταση απο το robot που έχει το όπλο. Χρησιμοποιείται απο την
     * onPaint(Graphics2D) για να σχεδιάσει τα στατιστικά του όπλου, καθώς και
     * απο την getFiringInfo() για τον υπολογισμό του καλύτερου σημείου.
     */
    
    private static final int DISTANCE_FOR_PAINTING_POINT = 100;
    private double shootingAngle;

    @Override
    public void onPaint(Graphics2D paint) {
        double segment = (2 * Math.PI) / this.segments.length;
        FieldPoint temp;
        double maxCount = 0;
        for (int i = 0; i < segments.length; i++) {
            if (maxCount <= segments[i]) {
                maxCount = segments[i];
            }
        }
        for (int i = 0; i < segments.length; i++) {
            temp = this._mineRobot.project(DISTANCE_FOR_PAINTING_POINT, i * segment);
            paint.setColor(getColor(0, segments[i], maxCount));
            paint.fillOval((int) ((int) temp.x - 2), (int) (temp.y - 2), 4, 4);
        }

        paint.setColor(Color.RED);
        int xTarget = (int) (_mineRobot.x + 50 * Math.sin(shootingAngle));
        int yTarget = (int) (_mineRobot.y + 50 * Math.cos(shootingAngle));
        paint.drawLine((int) _mineRobot.x, (int) _mineRobot.y, xTarget, yTarget);

    } // end of onPaint()

    private final double segments[] = new double[SEGMENT_SIZE];

    public AreaTargetingGun(RobotState me, HashMap<String, Enemy> enemies) {
        super(me, enemies);
    } // end of constructor(RobotState,HashMap<String,enemy>)

    /* (non-Javadoc)
	 * @see gre.svman4.guns.Gun#getFiringInformation() */
    @Override
    public GunInformation getFiringInformation() {

        // Μηδενίζει το πίνακα.
        for (int i = 0; i < SEGMENT_SIZE; i++) {
            segments[i] = 0;
        }

        for (final RobotState enemy : _enemies.values()) {
            if (enemy.alive == false) {
                continue;
            }
            double absBearing = _mineRobot.getAngleTo(enemy);
            int segmentNumber = (int) ((absBearing * SEGMENT_SIZE) / (Math.PI * 2));
            segmentNumber = Math.min(segmentNumber, SEGMENT_SIZE - 1);

            // Χρήση binSmoothing, για καλύτερα αποτελέσματα.
            for (int i = 0; i < SEGMENT_SIZE; i++) {
                segments[i] += enemy.energy * (1 / (1 + Math.pow(segmentNumber - i, 2)));
            }
            //segments[(int) segmentNumber]++;
        }
        // Βρίσκει το καλύτερο segment για στόχευση.
        int betterSegment = 0;
        for (int i = 1; i < SEGMENT_SIZE; i++) {
            if (segments[betterSegment] < (segments[i])) {
                betterSegment = i;
            }
        }
        // Υπολογίζει τη γωνία βολής
        shootingAngle = ((Math.PI * 2 / SEGMENT_SIZE) / 2) + (Math.PI * 2 / SEGMENT_SIZE) * betterSegment;

        GunInformation info = new GunInformation();
        info.shootingAngle = shootingAngle;
        info.bulletPower = getBulletPower();
        return info;
    } // end of getFiringInformation

    /* (non-Javadoc)
	 * @see gre.svman4.guns.Gun#getName() */
    @Override
    public String getName() {
        return "AreaTargetingGun";
    }

    private double getBulletPower() {
        return 3;
    }
} // end of class AreaTargeting
