package gre.svman4.morfeas;

import static gre.svman4.WaveBullet.limit;
import gre.svman4.useful.Buffer;
import gre.svman4.useful.RobotState;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.util.zip.Deflater;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import robocode.AdvancedRobot;
import robocode.RobocodeFileOutputStream;
import robocode.util.Utils;

/**
 * Περιγράφει ένα αντίπαλο στο πεδίο μάχης. Περιέχει στοιχεία σχετικά με τον
 * τρόπο επίθεσης του καθώς και τον τρόπο κίνησης του ανάλογα με τις βολές.
 * <ul>
 * <li><b>26/12/2018</b><br>
 * <ol><li>Προσθήκη κώδικα για αποθήκευση profile στόχευσης κατά του αντιπάλου,
 * και profile αποφυγής των επιθέσεων του. Το αρχείο που δημιουργείται είναι
 * μεγάλο και είναι αδύνατο να δημιουργήσει αρχεία για πολλαπλούς
 * αντιπάλους.</li>
 * <li>Προσθήκη στα στατιστικά που χρησιμοποιούνται για την στόχευση του
 * αντιπάλου του relavitePoint segmentation.
 * </ol>
 * <li><b>24/12/2018</b><br>
 * <ol>
 * <li> Διόρθωση σφαλμάτων<br> Υπήρχε σφάλμα στο velocity segmentation για τη
 * στόχευση.</li>
 * <li> Προσθήκη κώδικα placeOnBattleship segmentation για τη στόχευση.
 * </ol>
 * <li><b>21/12/2018</b><br>
 * <ol>
 * <li>Προσθήκη κώδικα, υπολογισμός χρόνου από την τελευταία στάση του αντιπάλου
 * </li>
 * <li> Προσθήκη στα στατιστικά που χρησιμοποιούνται για στόχευση τον παράγοντα
 * <i>moveTime</i>(Χρόνος απο την τελευταία στάση.</li>
 * </ol>
 * </li>
 * </ul>
 *
 * @date 26 Ιουλ 2014
 * @author Manos Gerakianakis
 */
public class EnemyState extends RobotState implements Serializable {

    /**
     * Η μέγιστη απόσταση που ελέγχεται για να κρατιούνται στατιστικά σχετικά με
     * την επίθεση του αντιπάλου. Πέρα απο αυτήν την απόσταση η καταγραφή
     * γίνεται στο <b><code>WAVE_DISTANCE_INDEXES-1</code><b> τμήμα του πίνακα
     * <b>
     * <code>waveStats</code><b>
     */
    private static final int MAX_DISTANCE_WAVE_SURFING_CHECK = 1200;
    private static final int MAX_DISTANCE_GUN_TARGETING = 900;
    //public static final int GUN_BINS = 43;
    /**
     * Χρησιμοποιείται για το waveStats.
     */
    public static final int GUN_WAVE_BINS = 61;
    public static final int GUN_WAVE_DISTANCE_INDEXES = 10;
    public static final int GUN_WAVE_VELOCITY_INDEXES = 10;
    public static final int GUN_WAVE_MOVE_TIME_INDEXES = 5;
    public static final int GUN_WAVE_PLACE_ON_BATTLEFIELD_INDEXES = 3;
    public static final int GUN_ROLLING_AVERAGE_MAX_READS = 25;
    /**
     * Πίνακας στατιστικών για τις επιθέσεις του robot προς τον αντίπαλο.
     *
     */
    private static float[][][][][] _gunProfile;
    private static final long serialVersionUID = 5185811350477189479L;
    /**
     * Χρησιμοποιείται για το waveStats.
     */
    public static final int MOVE_WAVE_BINS = 61;
    public static final int MOVE_WAVE_DISTANCE_INDEXES = 10;
    public static final int MOVE_WAVE_VELOCITY_INDEXES = 10;
    public static final int MOVE_WAVE_PLACE_ON_INDEXES = 3;
    /**
     * Περιέχει πληροφορίες για το που σημαδεύει ο αντίπαλος.Χρησιμοποιείται
     * κυρίως απο την gre.svman4.moves.LearningMove.waveSurfer για να επιλέξει
     * την κίνηση του robot έτσι ώστε να αποφύγει τις βολές του αντιπάλου.
     */
    private static float[][][][] enemyShootingProfile;

    private static final int MOVE_ROLLING_AVERAGE_MAX_READS = 25;

    public static double rollingAvg(double value, double newEntry, double n,
       double weighting) {
        return (value * n + newEntry * weighting) / (n + weighting);
    } // end of rollingAvg

    /**
     * Αποθηκεύει τις φορές που έχει χτυπηθεί ο εχθρός ανάλογα με το όπλο.
     */
    public int[] hits;
    /**
     * Δείχνει αν ο αντίπαλος είναι ζωντανός.
     */
    public boolean isAlive = true;

    /**
     * Η προηγούμενη καταγεγγραμμένη ταχύτητα του αντιπάλου.
     */
    public double lastVelocity;
    public int lateralDirection;
    public Buffer surfAbsBearing = new Buffer(
       2);
    public Buffer surfDirections = new Buffer(
       2);
    /**
     * Δείχνει πόσος χρόνος έχει περάσει από τότε που ο αντίπαλος έχει
     * σταματήσει.
     */
    public int moveTime = 0;
    private int RollingAverageReadsCounter = 0;
    private int RollingAverageGunReadsCounter = 0;

    public EnemyState(String name, int numberOfGuns) {
    	
        this.name = name;
        hits = new int[numberOfGuns];
        _gunProfile = new float[GUN_WAVE_PLACE_ON_BATTLEFIELD_INDEXES][GUN_WAVE_MOVE_TIME_INDEXES][GUN_WAVE_DISTANCE_INDEXES][GUN_WAVE_VELOCITY_INDEXES][GUN_WAVE_BINS];
        enemyShootingProfile = new float[MOVE_WAVE_PLACE_ON_INDEXES][MOVE_WAVE_DISTANCE_INDEXES][MOVE_WAVE_VELOCITY_INDEXES][MOVE_WAVE_BINS];
    } // end of constructor()

    public EnemyState(AdvancedRobot mineRobot, String enemyName) {
        name = enemyName;
        ReadProfilesFromFile(mineRobot);
        //_gunProfile = new float[GUN_WAVE_PLACE_ON_BATTLEFIELD_INDEXES][GUN_WAVE_MOVE_TIME_INDEXES][GUN_WAVE_DISTANCE_INDEXES][GUN_WAVE_VELOCITY_INDEXES][GUN_BINS];
    } // end of constructor(AdvancedRobot,String)

    /**
     * Επιστρέφει το πίνακα με τα στατιστικά με πληροφορίες την ώρα που έγινε η
     * επίθεση. <br>
     * Χρησιμοποιείται απο την WaveSurfer για να βρει ένα ασφαλές μονοπάτι.
     *
     * @param mineVelocity Η ταχύτητα του robot την ώρα της επίθεσης.
     * @param distance Η απόσταση μεταξύ του robot Και του αντιπάλου της
     * επίθεσης.
     * @return Μονοδιάστατο πίνακα double μετα στοιχεία επίθεσης του εχθρού.
     */
    public float[] getEnemyGunCurrentStatus(double mineVelocity,
       double distance, int relativePlace) {
        int indexVelocity = getVelocityIndex(MOVE_WAVE_VELOCITY_INDEXES, mineVelocity);//Math.abs(mineVelocity) / (((double) MOVE_WAVE_VELOCITY_INDEXES - 1) / 8));
        int indexDistance = (int) Math.abs(distance) / (MAX_DISTANCE_WAVE_SURFING_CHECK / GUN_WAVE_DISTANCE_INDEXES);
        int indexRelativePlace = relativePlace;
        return getEnemyGunCurrentStatus(indexRelativePlace, indexVelocity, indexDistance);
    } // end of getEnemyGunCurrentStatus(double,double,double)

    private float[] getEnemyGunCurrentStatus(int indexRelativePlace, int indexVelocity,
       int indexDistance) {
        return enemyShootingProfile[indexRelativePlace][indexDistance][indexVelocity];
    } // end of getEnemyGunCurrentStatus(int,int,int)

    /**
     * Επιστρέφει το πίνακα με τα σταστιστικά στοιχεία με πληροφορίες για την
     * επίθεση προς τον αντίπαλο.<br>
     * Χρησιμοποιείται κυρίως απο την GuessFactorTargetingGun για την στόχευση
     * του αντιπάλου.
     *
     * @param distance Η απόσταση του robot απο την αντίπαλο.
     * @param velocity Η ταχύτητα του αντιπάλου.
     * @param placeOnBattleField Η σχετική θέση του αντιπάλου στο πεδίο
     * (<i>ON_CENTER</i>,<i>NEAR_WALL</i>,<i>NEAR_CORNER</i>)
     * @param moveTimeOnAttackTime
     * @return Πίνακα ακεραίων με τα στατιστικα για την συγκεκριμμένη περίπτωση.
     */
    public float[] getGunCurrentStatus(double distance, double velocity,
       int placeOnBattleField, int moveTimeOnAttackTime) {

        int distanceIndex = (int) (distance
           / (MAX_DISTANCE_GUN_TARGETING / GUN_WAVE_DISTANCE_INDEXES));
        /* Αν η απόσταση είναι μεγαλύτερη απο MAX_DISTANCE_GUN_TARGETING pixel
	τότε η αποθηκεύεται στο τελευταίο πεδίο του DISTANCE */
        distanceIndex = Math.min(distanceIndex, GUN_WAVE_DISTANCE_INDEXES - 1);
        int velocityIndex = getVelocityIndex(GUN_WAVE_VELOCITY_INDEXES, velocity);// (int) ((((double) GUN_WAVE_VELOCITY_INDEXES - 1) / 8) * Math.abs(velocity));
        int placeIndex = Math.min(placeOnBattleField, GUN_WAVE_PLACE_ON_BATTLEFIELD_INDEXES - 1);
        int moveTimeIndex = Math.min(moveTimeOnAttackTime / 5, GUN_WAVE_MOVE_TIME_INDEXES - 1);
        float answer[] = _gunProfile[placeIndex][moveTimeIndex][distanceIndex][velocityIndex];

        return answer;
    } // end of setSegmentations(double,double,double)

    public void logGunHit(MineWaveBullet wave, double offsetAngle) {
        logGunHit(wave.distanceToEnemyPosition,
           wave.enemyVelocity,
           offsetAngle,
           wave.relativePosition,
           wave.bulletVelocity,
           wave.lateralDirection,
           wave.moveTime);
    } //end of logGunHit(MineWaveBullet)

    public void logGunHit(double distance, double velocity,
       double offsetAngle, int placeOnBattle, double attackVelocity,
       int enemyLateralDirectionOnAttackTime, int moveTimeOnAttack) {
        int distanceIndex = (int) (distance
           / (MAX_DISTANCE_GUN_TARGETING / GUN_WAVE_DISTANCE_INDEXES));
        if (distanceIndex >= GUN_WAVE_DISTANCE_INDEXES) {
            /* Αν η απόσταση είναι μεγαλύτερη απο MAX_DISTANCE_GUN_TARGETING pixel
			 * τότε η αποθηκεύεται στο τελευταίο πεδίο του DISTANCE */
            distanceIndex = GUN_WAVE_DISTANCE_INDEXES - 1;
        }
        int indexAngle = getFactorIndex(offsetAngle, attackVelocity, enemyLateralDirectionOnAttackTime);
        int placeOnBattleIndex = Math.min(placeOnBattle, GUN_WAVE_PLACE_ON_BATTLEFIELD_INDEXES - 1);
        int velocityIndex = getVelocityIndex(GUN_WAVE_VELOCITY_INDEXES, velocity);
        int moveTimeIndex = Math.min(moveTimeOnAttack / 10, GUN_WAVE_MOVE_TIME_INDEXES - 1);

        int rollingAverageCounterValue = Math.min(RollingAverageGunReadsCounter++, GUN_ROLLING_AVERAGE_MAX_READS);

        double moveTimeValue;
        double placeValue;
        double distanceValue;
        double velocityValue;
        double sum;
        float newValue;
        for (int placeLoop = 0; placeLoop < GUN_WAVE_PLACE_ON_BATTLEFIELD_INDEXES; placeLoop++) {
            placeValue = Math.pow(placeOnBattleIndex - placeLoop, 2);
            for (int moveTimeLoop = 0; moveTimeLoop < GUN_WAVE_MOVE_TIME_INDEXES; moveTimeLoop++) {
                moveTimeValue = Math.pow(moveTimeIndex - moveTimeLoop, 2);
                for (int distanceLoop = 0; distanceLoop < GUN_WAVE_DISTANCE_INDEXES; distanceLoop++) {
                    distanceValue = Math.pow(distanceIndex - distanceLoop, 2);
                    for (int velocityLoop = 0; velocityLoop < GUN_WAVE_VELOCITY_INDEXES; velocityLoop++) {
                        velocityValue = Math.pow(velocityIndex - velocityLoop, 2);
                        for (int binsLoop = 0; binsLoop < GUN_WAVE_BINS; binsLoop++) {
                            sum = distanceValue;
                            sum += velocityValue;
                            sum += placeValue;
                            sum += moveTimeValue;
                            sum += Math.pow(indexAngle - binsLoop, 2);
                            newValue = (float) rollingAvg(_gunProfile[placeLoop][moveTimeLoop][distanceLoop][velocityLoop][binsLoop], 1 / (sum + 1), rollingAverageCounterValue, 1);

                            _gunProfile[placeLoop][moveTimeLoop][distanceLoop][velocityLoop][binsLoop] = newValue;
                        }
                    }
                }
            }
        }
    } // end of logGunHit(double,double,double,int)

    public int getFactorIndex(double offsetAngle, double bulletVelocity, double lateralDirection) {
        double factor = Utils.normalRelativeAngle(offsetAngle)
           / getMaxEscapeAngle(bulletVelocity) * lateralDirection;

        return (int) limit(0, (factor * ((EnemyState.GUN_WAVE_BINS - 1) / 2))
           + ((EnemyState.GUN_WAVE_BINS - 1) / 2), EnemyState.GUN_WAVE_BINS - 1);
    } // end of getFactorIndex(FieldPoint)

    /**
     * Αποθηκεύει τα στατιστικά στοιχεία για το τρόπο στόχευσης του αντιπάλου
     * προς το robot μας.
     *
     * @param mineRobotVelocity Η ταχύτητα του robot μας,που είδε ο αντίπαλος
     * όταν στόχευσε.
     * @param distanceToEnemyPosition Η απόσταση του αντιπάλου όταν πυροβόλησε ο
     * αντίπαλος
     * @param offsetAngle Η απόκλιση με την οποία στόχευσε ο αντίπαλος.
     * @param bulletVelocity Η ταχύτητα της επίθεσης που εξαπέλησε ο αντίπαλος
     * @param lateralDirectionOnAttackTime
     */
    public void logEnemyHit(double mineRobotVelocity, double distanceToEnemyPosition,
       double offsetAngle, int relativePlaceOnAttackTime, double bulletVelocity, double lateralDirectionOnAttackTime) {
        int indexVelocity = getVelocityIndex(MOVE_WAVE_VELOCITY_INDEXES, mineRobotVelocity);

        int indexDistance = (int) Math.abs(distanceToEnemyPosition)
           / (MAX_DISTANCE_WAVE_SURFING_CHECK / EnemyState.MOVE_WAVE_DISTANCE_INDEXES);
        int indexPlace = Math.min(relativePlaceOnAttackTime / 10, MOVE_WAVE_PLACE_ON_INDEXES - 1);
        int indexAngle = getFactorIndex(offsetAngle, bulletVelocity, lateralDirectionOnAttackTime);
        int rollingAverageCounterValue = Math.min(RollingAverageReadsCounter++, MOVE_ROLLING_AVERAGE_MAX_READS);

        double placeValue;
        double distanceValue;
        double velocityValue;
        double sum;
        double newValue;
        for (int placeLoop = 0; placeLoop < MOVE_WAVE_PLACE_ON_INDEXES; placeLoop++) {
            placeValue = Math.pow(indexPlace - placeLoop, 2);
            for (int distanceLoop = 0; distanceLoop < EnemyState.MOVE_WAVE_DISTANCE_INDEXES; distanceLoop++) {
                distanceValue = Math.pow(indexDistance - distanceLoop, 2);
                for (int velocityLoop = 0; velocityLoop < EnemyState.MOVE_WAVE_VELOCITY_INDEXES; velocityLoop++) {
                    velocityValue = Math.pow(indexVelocity - velocityLoop, 2);
                    for (int binsLoop = 0; binsLoop < EnemyState.MOVE_WAVE_BINS; binsLoop++) {
                        // Για κάθε διαφορά γωνίας.
                        sum = Math.pow(indexAngle - binsLoop, 2);
                        sum += velocityValue;
                        sum += distanceValue;
                        sum += placeValue;
                        newValue = 1 / (sum + 1);

                        enemyShootingProfile[placeLoop][distanceLoop][velocityLoop][binsLoop] = (float) rollingAvg(enemyShootingProfile[placeLoop][distanceLoop][velocityLoop][binsLoop], newValue,
                           rollingAverageCounterValue, 1);
                    }
                }
            }
        }
    } // end of logEnemyHit

    public void onPaint(Graphics2D g) {
        if (!isAlive) {
            return;
        }
        g.draw(new Rectangle2D.Double(x - 18, y - 18, 36, 36));
        // g.drawString("Relative place is "+relativePosition, (int)this.x+20, (int)this.y);
    } // end of onPaint(Graphics2D)

    private int getVelocityIndex(int INDEXES, double velocity) {
        double temp = ((double) INDEXES - 1) / (8) * Math.abs(velocity);
        return ((int) temp);
    } // end of getVelocityIndex(int,double)

    /**
     * Διαβάζει από το αρχείο τα profile του αντιπάλου. Για τη στόχευση και για
     * την κίνηση του.
     */
    private void ReadProfilesFromFile(AdvancedRobot mineRobot) {
        FileInputStream fileIn;
        ObjectInputStream objectIn;
        GZIPInputStream input;
        boolean itsAllOk = true;
        try {
            // Άνοιγμα αρχείου
            fileIn = new FileInputStream(mineRobot.getDataFile(name + ".data"));

            input = new GZIPInputStream(fileIn);
            objectIn = new ObjectInputStream(input);
            //_gunProfile = (float[][][][][]) objectIn.readObject();
            //enemyShootingProfile = (float[][][][]) objectIn.readObject();
            objectIn.close();
            input.close();
            fileIn.close();
        } catch (FileNotFoundException ex) {
            itsAllOk = false;
        } catch (IOException exp) {
            itsAllOk = false;
        }
        if (!itsAllOk) {
            //_gunProfile = new float[GUN_WAVE_PLACE_ON_BATTLEFIELD_INDEXES][GUN_WAVE_MOVE_TIME_INDEXES][GUN_WAVE_DISTANCE_INDEXES][GUN_WAVE_VELOCITY_INDEXES][GUN_WAVE_BINS];
            //enemyShootingProfile = new float[MOVE_WAVE_PLACE_ON_INDEXES][MOVE_WAVE_DISTANCE_INDEXES][MOVE_WAVE_VELOCITY_INDEXES][MOVE_WAVE_BINS];
        }
    } // end of ReadProfilesFromFile(AdvancedRobot)

    /**
     * Αποθηκεύει τα στοιχεία στόχευσης και αποφυγής επίθεσης σε αρχείο.<br>
     * <b>Υπάρχει σφάλμα, είναι μεγάλο το αρχείο που δημιουργεί και δεν
     * επιτρέπεται δεύτερο αρχείο για άλλο αντίπαλο.</b>
     *
     * @param robot
     */
    public void saveProfilesToFile(AdvancedRobot robot) {
        try {
            OutputStream fileOut = new RobocodeFileOutputStream(robot.getDataFile(name + ".data"));
            GZIPOutputStream zipOut = new GZIPOutputStream(fileOut) {
                {
                    this.def.setLevel(Deflater.BEST_COMPRESSION);
                }
            };
            ObjectOutputStream objectOutput = new ObjectOutputStream(zipOut);
            objectOutput.writeObject(_gunProfile);
            objectOutput.writeObject(enemyShootingProfile);
            objectOutput.flush();
            zipOut.flush();
            fileOut.flush();
            objectOutput.close();
            zipOut.close();
            fileOut.close();

        } catch (FileNotFoundException ex) {
            // Ignore this exception
        } catch (IOException ex) {
            // Ignore this exception
        }
    } // end of saveProfilesToFile(AdvancedRobot)

    void logEnemyHit(EnemyWaveBullet enemyWave, double offsetAngle) {
        logEnemyHit(
           Math.abs(enemyWave.mineRobotVelocity),
           enemyWave.distanceToEnemyPosition,
           offsetAngle,
           enemyWave.relativePosition,
           enemyWave.bulletVelocity,
           enemyWave.lateralDirection);
    } // end of logEnemyHit(EnemyWaveBullet,double)

} // end of class EnemyState
