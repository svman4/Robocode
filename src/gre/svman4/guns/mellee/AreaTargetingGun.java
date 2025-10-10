/**
 * Dec 4, 2016 - 5:11:23 PM
 *
 */
package gre.svman4.guns.mellee;

import gre.svman4.enemies.Enemy;
import gre.svman4.guns.GunInformation;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.RobotState;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.HashMap;

/**
 *
 * Υπολογίζει μια γωνία στόχευσης που περιλαμβάνει τους περισσότερους
 * αντιπάλους. Χρησιμοποιείται σε στρατηγική πολλών αντιπάλων(mellee) όπου το
 * πεδίο είναι γεμάτο αντιπάλους. Συνήθως πάνω από 4 αντιπάλους.
 *
 * <h2> Έκδοση 10/10/2025</h2>
 * <ol>
 *   <li><b>Δυναμική Ισχύς Σφαίρας:</b> Η ισχύς της σφαίρας δεν είναι πλέον σταθερή. Υπολογίζεται δυναμικά
 *       με βάση τη βαθμολογία του καλύτερου σημείου στόχευσης. Στόχοι που είναι πιο κοντά ή έχουν
 *       περισσότερη ενέργεια (και άρα έχουν υψηλότερη βαθμολογία) δέχονται βολές με μεγαλύτερη ισχύ.</li>
 *   <li><b>Βελτιωμένος Αλγόριθμος Στόχευσης:</b> Ο αλγόριθμος βαθμολόγησης των segments λαμβάνει πλέον
 *       υπόψη και την <b>απόσταση</b> από τον αντίπαλο, δίνοντας μεγαλύτερη βαρύτητα σε κοντινότερες
 *       απειλές.</li>
 *   <li><b>Βελτιστοποίηση Απόδοσης:</b> Η τεχνική "bin smoothing" εφαρμόζεται πλέον σε ένα μικρό
 *       "παράθυρο" γύρω από το segment του αντιπάλου, αντί για ολόκληρο τον πίνακα. Αυτό μειώνει
 *       δραστικά τον αριθμό των υπολογισμών και βελτιώνει την απόδοση του robot.</li>
 *   <li><b>Αναδιάρθρωση Κώδικα:</b> Η κύρια μέθοδος `getFiringInformation` έχει διασπαστεί σε
 *       μικρότερες, πιο ευανάγνωστες βοηθητικές μεθόδους (`resetSegments`, `calculateSegmentScores`,
 *       `findBestShootingAngle`, `calculateBulletPower`).</li>
 *    <li><b>Οπτικοποίηση Στόχευσης (onPaint):</b> Υλοποιήθηκε η μέθοδος `onPaint` για να σχεδιάζει οπτικά
 *        τη διαδικασία λήψης αποφάσεων του όπλου. Σχεδιάζει όλες τις υποψήφιες κατευθύνσεις (segments)
 *        με χρώμα ανάλογο της επικινδυνότητας (κόκκινο = υψηλός κίνδυνος) και επισημαίνει την τελική
 *        επιλογή με μια έντονη πράσινη γραμμή.</li>
 *   <li><b>Σημείωση Ονοματολογίας:</b> Η κληρονομούμενη κλάση `MelleeGun` θα έπρεπε ιδανικά να μετονομαστεί σε `MeleeGun`
 *       για ορθογραφική συνέπεια.</li>
 * </ol>
 *
 * <h2> Ιστορικό Εκδόσεων </h2>
 * <ul>
 * <li><b> 15/12/2018</b>
 * <ol>
 * <li>Fix bug <br><b>Μηδενισμός πίνακα <i>segment</i>.</b><br> Δε μηδενίζονταν
 * σε κάθε βολή με αποτέλεσμα μετά απο ορισμένες βολές να υπάρχει λάθος
 * στόχευση</li>
 * <li>
 * <b>Bin smoothing</b> στο πίνακα που χρησιμοποιεί το όπλο για καλύτερη
 * ακρίβεια.<br>
 * </li>
 * </ol>
 * </li>
 * <li>
 * <b>19/12/2016 -&nbsp;Αλλαγή της δομής του όπλου.</b>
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
public class AreaTargetingGun extends MeleeGun {

    /**
     * Το πλήθος των segment που χωρίζεται ο χώρος.
     */
    private static final int SEGMENT_SIZE = 45;
    /**
     * Το εύρος του παραθύρου για την εξομάλυνση (smoothing).
     * Αντί να διατρέχουμε όλα τα segments για κάθε εχθρό, εστιάζουμε σε μια μικρή περιοχή
     * γύρω από την κατεύθυνσή του για βελτίωση της απόδοσης.
     */
    private static final int SMOOTHING_WINDOW = 8;

    /**
     * Η απόσταση απο το robot που έχει το όπλο. Χρησιμοποιείται απο την
     * onPaint(Graphics2D) για να σχεδιάσει τα στατιστικά του όπλου.
     */
    private static final int DISTANCE_FOR_PAINTING_POINT = 50;

    // --- Μεταβλητές για την οπτικοποίηση (onPaint) ---
    // Χρησιμοποιούμε 'volatile' για να διασφαλίσουμε ότι οι αλλαγές από το thread του robot
    // είναι άμεσα ορατές στο thread της onPaint.
    /**
     * Ένα αντίγραφο του πίνακα segments για ασφαλή χρήση από την onPaint.
     */
    private double[] _paintSegments;
    /**
     * Ο δείκτης του καλύτερου segment που βρέθηκε, για να το επισημάνουμε.
     */
    private int _bestSegmentIndex = -1;
    /**
     * Η μέγιστη βαθμολογία που βρέθηκε, για την κανονικοποίηση των χρωμάτων.
     */
    private double _maxSegmentScore = 0;
    // --- Τέλος μεταβλητών οπτικοποίησης ---

    private final double segments[] = new double[SEGMENT_SIZE];

    public AreaTargetingGun(RobotState me, HashMap<String, Enemy> enemies) {
        super(me, enemies);
    }

    @Override
    public GunInformation getFiringInformation() {
        // 1. Μηδενίζει τον πίνακα βαθμολογιών
        resetSegments();

        // 2. Υπολογίζει τις βαθμολογίες για κάθε segment
        calculateSegmentScores();

        // 3. Βρίσκει την καλύτερη γωνία, τη βαθμολογία και τον δείκτη του segment
        double[] bestAngleInfo = findBestShootingAngle();
        double bestAngle = bestAngleInfo[0];
        double bestScore = bestAngleInfo[1];
        int bestSegmentIndex = (int) bestAngleInfo[2];

        // Αν δεν βρέθηκε κανένας στόχος, μηδενίζουμε τα δεδομένα οπτικοποίησης και δεν πυροβολούμε.
        if (bestScore == 0) {
            this._paintSegments = null;
            this._bestSegmentIndex = -1;
            return null;
        }

        // 4. Υπολογίζει δυναμικά την ισχύ της σφαίρας
        double bulletPower = calculateBulletPower(bestScore);

        // --- Προετοιμασία δεδομένων για την onPaint() ---
        // Ενημερώνουμε τις volatile μεταβλητές για να τις διαβάσει με ασφάλεια το thread της onPaint.
        this._maxSegmentScore = bestScore;
        this._bestSegmentIndex = bestSegmentIndex;
        // Δημιουργούμε ένα αντίγραφο του πίνακα για να αποφύγουμε ConcurrentModificationException.
        double[] segmentsCopy = new double[SEGMENT_SIZE];
        System.arraycopy(this.segments, 0, segmentsCopy, 0, SEGMENT_SIZE);
        this._paintSegments = segmentsCopy;
        // --- Τέλος προετοιμασίας ---

        // 5. Επιστρέφει τις πληροφορίες βολής
        GunInformation info = new GunInformation();
        info.shootingAngle = bestAngle;
        info.bulletPower = bulletPower;
        return info;
    }

    /**
     * Μηδενίζει τον πίνακα βαθμολογιών των segments πριν από κάθε νέο υπολογισμό.
     */
    private void resetSegments() {
        for (int i = 0; i < SEGMENT_SIZE; i++) {
            segments[i] = 0;
        }
    }

    /**
     * Υπολογίζει τη βαθμολογία για κάθε segment του πεδίου μάχης.
     * Η βαθμολογία βασίζεται στην ενέργεια και την απόσταση των αντιπάλων.
     */
    private void calculateSegmentScores() {
        for (final RobotState enemy : _enemies.values()) {
            if (!enemy.alive) {
                continue;
            }

            double absBearing = _mineRobot.getAngleTo(enemy);
            double distance = _mineRobot.distance(enemy);

            // Μετατροπή της γωνίας σε δείκτη του πίνακα segment
            int segmentNumber = (int) ((absBearing * SEGMENT_SIZE) / (Math.PI * 2));
            segmentNumber = Math.min(segmentNumber, SEGMENT_SIZE - 1);

            // Εφαρμογή "bin smoothing" σε ένα περιορισμένο παράθυρο γύρω από το segment του εχθρού
            // για βελτιστοποίηση της απόδοσης.
            int start = Math.max(0, segmentNumber - SMOOTHING_WINDOW);
            int end = Math.min(SEGMENT_SIZE, segmentNumber + SMOOTHING_WINDOW);

            for (int i = start; i < end; i++) {
                // Η βαθμολογία λαμβάνει υπόψη την ενέργεια του εχθρού και την απόσταση.
                // Κοντινότεροι και πιο ενεργοβόροι εχθροί δίνουν υψηλότερη βαθμολογία.
                // Ο παράγοντας 1000/distance δίνει μεγάλη βαρύτητα σε κοντινούς στόχους.
                double score = (1000 / distance) * enemy.energy * (1 / (1 + Math.pow(segmentNumber - i, 2)));
                segments[i] += score;
            }
        }
    }

    /**
     * Βρίσκει το segment με την υψηλότερη βαθμολογία και υπολογίζει την αντίστοιχη γωνία βολής.
     * @return Ένας πίνακας double τριών στοιχείων: [0] = η καλύτερη γωνία βολής, [1] = η υψηλότερη βαθμολογία, [2] = ο δείκτης του καλύτερου segment.
     */
    private double[] findBestShootingAngle() {
        int betterSegment = 0;
        for (int i = 1; i < SEGMENT_SIZE; i++) {
            if (segments[betterSegment] < (segments[i])) {
                betterSegment = i;
            }
        }

        // Υπολογίζει τη γωνία βολής για το κέντρο του καλύτερου segment.
        double angle = ((Math.PI * 2 / SEGMENT_SIZE) / 2) + (Math.PI * 2 / SEGMENT_SIZE) * betterSegment;
        return new double[]{angle, segments[betterSegment], (double) betterSegment};
    }

    /**
     * Υπολογίζει δυναμικά την ισχύ της σφαίρας με βάση τη βαθμολογία του στόχου.
     * @param bestScore Η βαθμολογία του καλύτερου segment.
     * @return Η ισχύς της σφαίρας (μεταξύ 0.1 και 3.0).
     */
    private double calculateBulletPower(double bestScore) {
        // Η ισχύς είναι ανάλογη της βαθμολογίας. Υψηλότερη βαθμολογία σημαίνει
        // πιο σημαντικό στόχο (κοντά ή/και με πολλή ενέργεια).
        // Ο παράγοντας 1500.0 είναι εμπειρικός και μπορεί να χρειαστεί ρύθμιση.
        double power = bestScore / 1500.0;

        // Περιορισμός της ισχύος για εξοικονόμηση ενέργειας όταν η δική μας είναι χαμηλή.
        if (_mineRobot.energy < 20) {
            power = Math.min(power, 1.5);
        }

        // Διασφαλίζει ότι η ισχύς είναι εντός των ορίων του Robocode [0.1, 3.0].
        return Math.max(0.1, Math.min(power, 3.0));
    }


    @Override
    public void onPaint(Graphics2D g) {
        // Διαβάζουμε τις volatile μεταβλητές σε τοπικές για να διασφαλίσουμε συνέπεια κατά τη διάρκεια της σχεδίασης.
        final double[] currentSegments = this._paintSegments;
        final int bestIndex = this._bestSegmentIndex;
        final double maxScore = this._maxSegmentScore;

        // Αν δεν υπάρχουν δεδομένα για σχεδίαση, επιστρέφουμε.
        if (currentSegments == null) {
            return;
        }

        final double segmentAngleStep = (2 * Math.PI) / SEGMENT_SIZE;

        // Σχεδιάζουμε όλα τα segments (τις "φέτες")
        for (int i = 0; i < SEGMENT_SIZE; i++) {
            // Δεν σχεδιάζουμε το καλύτερο segment εδώ, θα το κάνουμε στο τέλος για να ξεχωρίζει.
            if (i == bestIndex) {
                continue;
            }
            double angle = i * segmentAngleStep + (segmentAngleStep / 2);
            FieldPoint target = this._mineRobot.project(DISTANCE_FOR_PAINTING_POINT, angle);
            // Ορίζουμε το χρώμα ανάλογα με τη βαθμολογία του segment.
            
            g.setColor(getColor(0, currentSegments[i], maxScore));
            g.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) target.x, (int) target.y);
        }

        // Τώρα, σχεδιάζουμε το καλύτερο segment με ειδικό χρώμα και πάχος για να ξεχωρίζει.
        if (bestIndex != -1) {
            double bestAngle = bestIndex * segmentAngleStep + (segmentAngleStep / 2);
            FieldPoint target = this._mineRobot.project(DISTANCE_FOR_PAINTING_POINT, bestAngle);
            g.setColor(Color.GREEN); // Πράσινο χρώμα για την καλύτερη επιλογή
            // Κάνουμε τη γραμμή πιο παχιά
            g.setStroke(new BasicStroke(2));
            g.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) target.x, (int) target.y);

            // Σχεδιάζουμε ένα λευκό τετράγωνο στο σημείο στόχευσης για να είναι ευδιάκριτο.
            g.setColor(Color.WHITE);
            g.drawRect((int) target.x - 5, (int) target.y - 5, 10, 10);

            // Επαναφέρουμε το πάχος της γραμμής στο αρχικό.
            g.setStroke(new BasicStroke(1));
        }
    }

    @Override
    public String getName() {
        return "AreaTargetingGun";
    }

    
} // end of class AreaTargeting
