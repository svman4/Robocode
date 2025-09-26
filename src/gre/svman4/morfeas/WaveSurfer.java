package gre.svman4.morfeas;

import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.RobotState;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import robocode.AdvancedRobot;
import robocode.util.Utils;

/** <h2> Βελτιώσεις</h2>
 * <ol>
 * <li> Να προσπαθεί να κρατήσει το robot μακριά από τον αντίπαλο. </li>
 * <li> Βελτίωση segmentation για καλύτερη αντιμετώπιση των επιθέσεων </li>
 * </ol>
 * <h2> Ιστορικό </h2>
 * <ul>
 *<li><b> Διόρθωση bug</b> </li>
 * <li> <b> 27/08/2018</b> Βασική λειτουργία Wave surfer.</li>
 * </ul>
 *
 * @date 27 Αυγ 2014
 * @author svman4
 */
public class WaveSurfer extends OneVsOneMovementStrategy {

    /**
     * Τα κύματα επιθέσεων.<br> Αυτά τα κύματα μπορεί να είναι από πολλούς
     * αντίπαλους.
     */
    private ArrayList<EnemyWaveBullet> _waves;

    public WaveSurfer(RobotState me, Rectangle2D movingArea, EnemyState target,
       ArrayList<EnemyWaveBullet> waves) {
        super(me, movingArea, target);
        _waves = waves;
    } // end of constructor(RobotState, Rectangle2D, EnemyState, double[],
    // ArrayList<EnemyWave>)

    private float checkDanger(EnemyWaveBullet surfWave, int direction) {
        int indexAngle = surfWave
           .getFactorIndex(predictPosition(surfWave, direction));
        return surfWave.getEnemyCurrentStatus()[indexAngle];
    } // end of checkDanger(EnemyWave, int)

    private EnemyWaveBullet getClosestSurfableWave() {
        double closestDistance = Double.MAX_VALUE; // I just use use some very big
        // number here
        EnemyWaveBullet surfWave = null;
        for (EnemyWaveBullet ew : _waves) {
            double distance = _mineRobot.distance(ew.fireLocation)
               - ew.distanceTraveled;
            if (distance > ew.bulletVelocity && distance < closestDistance) {
                surfWave = ew;
                closestDistance = distance;
            }
        }
        return surfWave;
    } // end of getClosestSurfableWave()

    @Override
    public Color getColor() {
        return Color.yellow;
    } // end of getColor()

    @Override
    public String getName() {
        return "Wave surfer";
    } // end of getName()

    @Override
    public void onPaint(Graphics2D g) {
        super.onPaint(g);

        // drawDistanceLineFromTarget(g);
// Σχεδιάζει όλα τα κύματα επιθέσεων από τον αντίπαλο
        for (int i = 0; i < _waves.size(); i++) {
            EnemyWaveBullet wave = _waves.get(i);
            wave.onPaint(g);
        }
    } // end of onPaint(Graphics2D)

    /**
     * Προσομοιώνει τη μελλοντική θέση του robot ενώ προσπαθεί να κινηθεί κάθετα
     * προς ένα επερχόμενο κύμα (Wave Surfing).
     *
     * @param surfWave Το κύμα σφαίρας (bullet wave) που προσπαθούμε να αποφύγουμε.
     * @param direction Η επιθυμητή κατεύθυνση πλάγιας κίνησης: -1 (αριστερά) ή 1 (δεξιά).
     * @return Το σημείο (FieldPoint) όπου το robot προβλέπεται ότι θα αναχαιτιστεί από το κύμα.
     */
    private FieldPoint predictPosition(EnemyWaveBullet surfWave, int direction) {
        // --- 1. Αρχικοποίηση Κατάστασης Προσομοίωσης (Simulation State Initialization) ---
        // Κλωνοποιούμε την τρέχουσα θέση του robot για να ξεκινήσει η προσομοίωση από εκεί.
        FieldPoint predictedPosition = (FieldPoint) _mineRobot.clone();
        // Αρχική ταχύτητα για την προσομοίωση.
        double predictedVelocity = _mineRobot.velocity;
        // Αρχική κατεύθυνση (heading) για την προσομοίωση.
        double predictedHeading = _mineRobot.heading;
        
        double maxTurning, moveAngle, moveDir;
        int counter = 0; // Ο μετρητής ticks (χρόνος) στην προσομοίωση.
        boolean intercepted = false; // Σημαία που δείχνει αν το κύμα έχει φτάσει το robot.

        // --- 2. Ο Βρόχος Προσομοίωσης (Simulation Loop) ---
        do {
            // --- 2.1. Υπολογισμός Επιθυμητής Στροφής και Wall Smoothing ---
            
            // Υπολογίζει τη γωνία που οδηγεί σε κίνηση κάθετη (±90°) στη γραμμή robot-πυροβολισμός.
            moveAngle = wallSmoothing(
                predictedPosition,
                surfWave.fireLocation.getAngleTo(predictedPosition) + (direction * (Math.PI / 2)),
                direction // Χρησιμοποιεί την κατεύθυνση για την ομαλοποίηση σε τοίχους.
            ) - predictedHeading; // Μετατροπή της γωνίας σε σχετική προς το τρέχον heading.
            
            moveDir = 1; // Προεπιλογή κίνησης: Εμπρός.

            // Εάν η απαιτούμενη στροφή είναι πάνω από 90°, είναι πιο αποδοτικό να κινηθεί προς τα πίσω.
            if (Math.cos(moveAngle) < 0) {
                moveAngle += Math.PI; // Αλλάζει την επιθυμητή γωνία κατά 180°.
                moveDir = -1; // Ορίζει την κίνηση ως Πίσω.
            }
            
            // Κανονικοποίηση της σχετικής γωνίας ώστε να είναι στο εύρος (-PI, PI].
            moveAngle = Utils.normalRelativeAngle(moveAngle); 
            
            // --- 2.2. Περιορισμός και Εφαρμογή Στροφής (Turning Limitation and Application) ---
            
            // Υπολογίζει τη μέγιστη δυνατή στροφή σε αυτό το tick.
            // Στο Robocode: max turn = 10 deg - 0.75 deg * abs(velocity).
            maxTurning = Math.PI / 720d * (40d - 3d * Math.abs(predictedVelocity));
            
            // Εφαρμόζει τη στροφή, περιορίζοντάς τη στο maxTurning.
            predictedHeading = Utils.normalRelativeAngle(predictedHeading
                + EnemyWaveBullet.limit(-maxTurning, moveAngle, maxTurning));
            
            // --- 2.3. Προσαρμογή Ταχύτητας (Velocity Adjustment) ---
            
            // Εφαρμόζει επιτάχυνση/επιβράδυνση.
            // Εάν αλλάζει κατεύθυνση (π.χ. από 8 σε -8), επιταχύνει/επιβραδύνει με 2 μονάδες.
            // Αλλιώς (π.χ. από 5 σε 6), επιταχύνει με 1 μονάδα.
            predictedVelocity += (predictedVelocity * moveDir < 0 ? 2 * moveDir
                : moveDir);
            
            // Περιορίζει την ταχύτητα στα όρια του Robocode (-8 έως 8).
            predictedVelocity = EnemyWaveBullet.limit(-8, predictedVelocity, 8);
            
            // --- 2.4. Υπολογισμός Νέας Θέσης (New Position Calculation) ---
            
            // Ενημερώνει τη θέση του robot για το τρέχον tick.
            predictedPosition = predictedPosition.project(predictedVelocity,
                predictedHeading);
            
            counter++; // Αυξάνει τον μετρητή χρόνου (tick).
            
            // --- 2.5. Έλεγχος Αναχαίτισης (Interception Check) ---
            
            // Ελέγχει αν η απόσταση του robot από το σημείο βολής είναι μικρότερη
            // από την απόσταση που έχει διανύσει το κύμα (Wave Distance).
            if (predictedPosition
                .distance(surfWave.fireLocation) < surfWave.distanceTraveled
                + (counter * surfWave.bulletVelocity) + surfWave.bulletVelocity) {
                
                intercepted = true; // Το κύμα έφτασε στην προβλεπόμενη θέση.
            }
            
        } while (!intercepted && counter < 500); // Συνεχίζει μέχρι την αναχαίτιση ή το όριο ticks.
        
        return predictedPosition; // Επιστρέφει το σημείο αναχαίτισης.
    } // end of predictedPosition(EnemyWave,int)

    /**
     * Υπολογίζει την τροχία του robot και τις κατάλληλες εντολές για την κίνηση
     * του.
     *
     * @param robot
     */
    @Override
    public void run(AdvancedRobot robot) {
        EnemyWaveBullet surfWave = getClosestSurfableWave();
        if (surfWave == null) {
            // Δεν υπάρχει επίθεση από τον αντίπαλο.
            _movingAngle=_target.getAngleTo(_mineRobot);
            _movingAngle=wallSmoothing(_mineRobot, _movingAngle, -1);
            goTo(_movingAngle, 50, robot);
            return;
        }
        double dangerLeft = checkDanger(surfWave, -1);
        double dangerRight = checkDanger(surfWave, 1);
        _movingAngle=surfWave.fireLocation.getAngleTo(_mineRobot);

        if (dangerLeft < dangerRight) {
            _movingAngle -= Math.PI / 2;
            _movingAngle = wallSmoothing(_mineRobot, _movingAngle, -1);
        } else {
            _movingAngle += Math.PI / 2;
            _movingAngle = wallSmoothing(_mineRobot, _movingAngle, 1);
        }

        goTo(_movingAngle, 50, robot);
    } // end of run(AdvancedRobot)

    public void setWaves(ArrayList<EnemyWaveBullet> wave) {
        this._waves = wave;
    } // end of setWaves(ArrayList<EnemyWave>)

    /**
     * Εμφανίζει στην οθόνη μια γραμμή που ενώνει το robot μας με τον αντίπαλο.
     * Στο μέσο αυτής της γραμμής εμφανίζεται και η απόσταση μεταξύ των δύο
     * robot σε pixel
     *
     */
    @SuppressWarnings("unused")
		private void drawDistanceLineFromTarget(Graphics2D g) {
        g.setColor(Color.GREEN);
        FieldPoint tempPoint = new FieldPoint();
        double temp;
        temp = _mineRobot.distance(_target);
        g.setColor(getColor(-100, -temp + 100, 100));
        g.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) _target.x,
           (int) _target.y);
        tempPoint.setLocation(_mineRobot.getMeanPoint(_target));
        g.drawString(String.format("%.0fpx", temp), (int) tempPoint.x,
           (int) tempPoint.y);
    } // end of drawDistanceLineFromTarget(Graphics2d)
} // end of class WaveSurfer
