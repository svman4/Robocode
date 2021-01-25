package gre.svman4.attack;

import gre.svman4.useful.RobotState;
import java.awt.Color;
import java.awt.Graphics2D;
import robocode.StatusEvent;

/**
 * <center>
 * <h1>Κρατάει πληροφορίες για την επίθεση</h1></center> Μπορεί να
 * χρησιμοποιηθεί και για την δημιουργία εικονικών επιθέσεων ώστε να
 * δημιουργήθουν εικονικά στατιστικά για τους αντιπάλους αλλά ακόμα και για την
 * καταγραφή των επιθέσεων των αντιπάλων για να δημιουργηθούν στατιστικά
 * στόχευσης του. <br>
 * <h2>(07/12/2016) - Επεξεργασία κώδικα</h2> Πλέον δε χρειάζεται να καταγράφει
 * μόνο τις επιθέσεις του δικού μας robot.
 *
 * @date 30 Μαϊ 2015
 * @author Manos Gerakianakis
 *
 */
public class Attack {

    public boolean _isPainted = false;
    /**
     * Η απόσταση που καλήφθηκε από την επίθεση. *
     */
    public long _coverDistance;
    /**
     * Αποθηκεύει στοιχεία του στόχου, όταν τον χτύπησε η επίθεση
     */
    public AttackLog _hitTargetLog;
    /**
     * Αποθηκεύει στοιχεία του στόχου όταν άρχισε η επίθεση.
     */
    public AttackLog _targetLog;
    /**
     * Το robot στόχος
     *
     */
    public RobotState _targetRobot;
    /**
     * Αποθηκεύει στοιχεία του επιτιθέμενου όταν εξάπελυσε την επίθεση.
     */

    public AttackLog _shooterLog;

    /**
     * Το robot που εξαπέλησε την επίθεση
     */
    public RobotState _shootingRobot;

    /**
     * Ο χρόνος που ξεκίνησε η επίθεση.
     */
    public long _startTime;

    /**
     * Η ταχύτητα της σφαίρας.
     */
    public double _velocity;
    /**
     * O χρόνος που χτύπησε η επίθεση.
     *
     */
    public long _hitTime;

    public Attack() {

    } // end of constructor()

    public Attack(long time, RobotState me, RobotState target) {
        this();
        _startTime = time;
        _shootingRobot = me;
        // Αποθηκεύει τις πληροφορίες που χρειάζεται απο το shootingRobot.
        _shooterLog = new AttackLog(me);
        _targetRobot = target;
        // Αποθηκεύει τις πληροφορίες που χρειάζεται απο το targetRobot.
        _targetLog = new AttackLog(target);
        _shooterLog.advancingVelocity=me.getAdvancingVelocity(target);
        _shooterLog.literalVelocity=me.getLateralVelocity(target);
        _targetLog.advancingVelocity=target.getAdvancingVelocity(me);
        _targetLog.literalVelocity=target.getLateralVelocity(me);
    } // end of constructor (long,Enemy)

    /**
     * Ελέγχει αν η επίθεση έφτασε το στόχο.
     *
     * @return true - Αν έφτασε στο στόχο(χωρίς να ελέχθει αν πέτυχε η
     * επίθεση).<br>
     * false - Αν δεν έφτασε.
     */
    public boolean goesToTarget() {
        final double distanceToEnemy = _shooterLog.robotPoint.distance(_targetRobot);
        return distanceToEnemy < (_coverDistance - ERROR_DISTANCE_FOR_COVERDISTANCE);
    } // end of hitOnTarget(RobotState,long)
    private static final int ERROR_DISTANCE_FOR_COVERDISTANCE = 18;

    public void saveTargetInfo(long time) {
        _hitTargetLog = new AttackLog(_targetRobot);
        _hitTime = time;
    } // end of saveTargetInfo

    public void onPaint(Graphics2D paint) {
        if (!_isPainted) {
            return;
        }

        paint.setColor(Color.gray);
        /* Σχεδιάζει το κύμα επίθεσης. */
        paint.drawOval((int) (_shooterLog.robotPoint.x - _coverDistance),
           (int) (_shooterLog.robotPoint.y - _coverDistance),
           (int) (2 * _coverDistance), (int) (2 * _coverDistance));

        /* Σχεδιάζει το σημείο απ όπου ξεκίνησε η επίθεση. */
        paint.fillOval((int) (_shooterLog.robotPoint.x - 2),
           (int) (_shooterLog.robotPoint.y - 2), 4, 4);
        // Σχεδιάζει το στόχο που έχει αυτή η επίθεση.
        paint.fillOval((int) (_targetRobot.x - 2), (int) (_targetRobot.y - 2), 4, 4);
        
    } // end of onPaint(Graphics2D)

    /**
     * Εκτελείται στο τέλος κάθε γύρου.
     *
     * @param event
     */
    public void onStatus(StatusEvent event) {
        _coverDistance = (long) ((event.getTime() - _startTime) * _velocity);
    } // end of onStatus(StatusEvent)

//    public void timeNowIs(long timeNow) {
//        _coverDistance = (long) ((timeNow - _startTime) * _velocity);
//    } // end of timeNowIs(long)
    @Override
    public String toString() {
        StringBuilder text=new StringBuilder(100);
        text.append(_startTime).append(",");
        text.append(_hitTime).append(",");
        text.append(_shootingRobot.name).append(",");
        text.append(_shooterLog.toString()).append(",");
        text.append(_targetRobot.name).append(",");
        text.append(_targetLog.toString()).append(",");
        text.append(_hitTargetLog.toString()).append(",");
        text.append("\n");
        return text.toString();
    }
} // end of private class VirtualAttack
