package gre.svman4.moves.LearningMove.waveSurfer;

import java.util.ArrayList;
import java.util.HashMap;

import gre.svman4.attack.Attack;
import gre.svman4.attack.AttackLog;
import gre.svman4.attack.MultipleAttacks;
import gre.svman4.moves.MovingOrder;
import gre.svman4.moves.WallSmoothing;
import gre.svman4.moves.LearningMove.LearningMove;
import gre.svman4.useful.RobotState;
import robocode.RoundEndedEvent;
import robocode.util.Utils;

public class WaveSurfer extends LearningMove implements MultipleAttacks {

    /**
     * Περιέχονται όλες οι πληροφορίες για τον τρόπο στόχευσης κάθε αντιπάλου.
     * Για να υπάρχουν στοιχεία γι αυτόν τον αντίπαλο θα πρέπει το όπλο να έχει
     * εκπαιδευτεί για τον συγκεκριμμένο αντίπαλο τουλάχιστον μια φορά.
     */
    private static final HashMap<String, EnemyStatisticalInfo> enemies = new HashMap<String, EnemyStatisticalInfo>();
    /**
     * Οι ενεργές επιθέσεις των αντιπάλων, πιθανών προς το robot μας.
     */
    private ArrayList<Attack> attacks;
	private double wallMargin;

    public WaveSurfer(RobotState mineRobot,IWaveSurferInfo props) {
        super(mineRobot);
        wallMargin=props.getWallMargin();
    } // end of constructor(RobotState)

    @Override
    public String getName() {
        return "Wave surfer";
    } // end of getName()

    @Override
    public MovingOrder getMovingInfo() {
        /* Η επίθεση που θα προσπαθήσει να αποφύγει το robot. */
        Attack attack = null;
        {
            /* Βρίσκει την επίθεση που θα χτυπήσει πρώτη. */
            double closestDistance = Double.MAX_VALUE;
            int i = 0;
            double distance;
            while (i < attacks.size()) {
                Attack tempAttack = attacks.get(i);
                distance = _mineRobot.distance(tempAttack.shooterLog.robotPoint)
                        - tempAttack.coverDistance;
                if (distance > tempAttack.velocity && distance < closestDistance) {
                    attack = tempAttack;
                    closestDistance = distance;
                }
                i++;
            }
        }
        MovingOrder order;
        if (attack == null) {
            /* Αν δε βρεθεί επίθεση τότε δεν υπάρχει λόγος κίνησης του robot. */
            order = new MovingOrder(_mineRobot.heading, 0);
            //order.movingAngle = wallSmoothing(_mineRobot, order.movingAngle, 1);
            return order;
        }
        /* Περιέχει τις πληροφορίες για τον τρόπο στόχευσης του αντιπάλου. */
        EnemyStatisticalInfo info = null;
        {
            /* Ανασύρει απο την μνήμη της πληροφορίες στόχευσης για τον συγκέκριμμένος
			 * αντίπαλο. */
            info = enemies.get(attack.shootingRobot.name);
        }
        if (info == null) {
            /* Αν δε βρεθούν στατιστικά στοιχεία για τον αντίπαλο τότε το robot
			 * συνεχίζει την κίνηση ευθεία. */
            order = new MovingOrder(_mineRobot.heading, 8);
            order.movingAngle = WallSmoothing.run(_movingArea,wallMargin, _mineRobot, order.movingAngle, WallSmoothing.ORIENTATION_LEFT);
            return order;
        } else
        {
            // TODO Να βρίσκει τρόπο σύμφωνα με τα στατιστικά του αντιπάλου να την
            // αποφεύγει.
            order = new MovingOrder(_mineRobot.heading, 5);
            order.movingAngle = WallSmoothing.run(_movingArea,wallMargin, _mineRobot, order.movingAngle, WallSmoothing.ORIENTATION_LEFT);
        }
        return order;
    } // end of run()

    /* (non-Javadoc)
	 * @see
	 * gre.svman4.moves.LearningMove.LearningMove#learn(gre.svman4.attack.Attack) */
    @Override
    public void learn(Attack attack, boolean hit) {
        if (hit == false) {
            // TODO Όταν η επίθεση του αντιπάλου δεν είναι επιτυχημένη.
            return;
        }
        AttackLog shooterLog = attack.shooterLog;
        AttackLog targetLog = attack.targetLog;
        AttackLog hitTargetLog = attack.hitTargetLog;
        int factorIndex;
        {
            /* Υπολογίζει το segment απόκλισης απο την ευθεία. */
            final double directAngle = shooterLog.robotPoint
                    .getAngleTo(targetLog.robotPoint);
            final double offsetAngle = shooterLog.robotPoint
                    .getAngleTo(hitTargetLog.robotPoint) - directAngle;
            final double factor = Utils.normalRelativeAngle(offsetAngle)
                    / shooterLog.robotPoint.getMaxEscapeAngle(attack.velocity)
                    * shooterLog.robotPoint.getLateralDirection(targetLog.robotPoint);
            factorIndex = (int) limit(0,
                    factor * ((EnemyStatisticalInfo.BINS - 1) / 2)
                    + ((EnemyStatisticalInfo.BINS - 1) / 2),
                    EnemyStatisticalInfo.BINS - 1);
        }
        EnemyStatisticalInfo info = enemies.get(attack.targetRobot.name);
        if (info == null) {
            info = new EnemyStatisticalInfo();
            enemies.put(attack.targetRobot.name, info);
        }
        {
            for (int offsetCount = 0; offsetCount < EnemyStatisticalInfo.BINS; offsetCount++) {
                double newValue = 1 / ((Math.pow(factorIndex - offsetCount, 2) + 1));
                // Εκτελεί rollingAverage
                info.stats[offsetCount] = rollingAvg(info.stats[offsetCount], newValue,
                        Math.min(info.rollingAverageCounter,
                                EnemyStatisticalInfo.ROLLING_AVERAGE_COUNTER_LIMIT),
                        1);
            }
        }
        info.rollingAverageCounter++;
    } // end
    // of
    // learn(Attack)

    private class EnemyStatisticalInfo {

        public static final long ROLLING_AVERAGE_COUNTER_LIMIT = 200;
        public long rollingAverageCounter = 0;
        public static final int BINS = 45;
        public double stats[] = new double[BINS];
    } // end of class EnemyStatisticalInfo

    /* (non-Javadoc)
	 * @see gre.svman4.attack.MultipleAttacks#setAttacks(java.util.ArrayList) */
    @Override
    public void setAttacks(ArrayList<Attack> attacks) {
        this.attacks = attacks;
    } // end of setAttacks(ArrayList<Attack>)

	@Override
	public void onRoundEnded(RoundEndedEvent event) {
		// TODO Auto-generated method stub
		
	}
} // end of class WaveSurfer
