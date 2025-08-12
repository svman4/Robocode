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
 * <h2>(08/02/2021) - Εισαγωγή νέου κώδικα</h2> Εισαγωγή μεταβλητής isReal για
 * να ξέρουμε αν αυτή η επίθεση ήταν εικονική ή αν πραγματικά εξαπολύθηκε
 * επίθεση προς τον αντίπαλο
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
	public long coverDistance;
	/**
	 * Αποθηκεύει στοιχεία του στόχου, όταν τον χτύπησε η επίθεση
	 */
	public AttackLog hitTargetLog;
	/**
	 * Αποθηκεύει στοιχεία του στόχου όταν άρχισε η επίθεση.
	 */
	public AttackLog targetLog;
	/**
	 * Το robot στόχος
	 *
	 */
	public RobotState targetRobot;
	/**
	 * Αποθηκεύει στοιχεία του επιτιθέμενου όταν εξάπελυσε την επίθεση.
	 */

	public AttackLog shooterLog;

	/**
	 * Το robot που εξαπέλησε την επίθεση
	 */
	public RobotState shootingRobot;

	/**
	 * Ο χρόνος που ξεκίνησε η επίθεση.
	 */
	public long startTime;

	/**
	 * Η ταχύτητα της σφαίρας.
	 */
	public double velocity;
	/**
	 * O χρόνος που χτύπησε η επίθεση.
	 *
	 */
	public long _hitTime;
	/**
	 * True αν αυτή η επίθεση είναι αληθινή.
	 */
	private boolean isReal;

	public Attack() {

	} // end of constructor()

	public Attack(long time, RobotState me, RobotState target) {
		this();
		startTime = time;
		shootingRobot = me;
		// Αποθηκεύει τις πληροφορίες που χρειάζεται απο το shootingRobot.
		shooterLog = new AttackLog(me);
		targetRobot = target;
		// Αποθηκεύει τις πληροφορίες που χρειάζεται απο το targetRobot.
		targetLog = new AttackLog(target);
		shooterLog.advancingVelocity = me.getAdvancingVelocity(target);
		shooterLog.literalVelocity = me.getLateralVelocity(target);
		targetLog.advancingVelocity = target.getAdvancingVelocity(me);
		targetLog.literalVelocity = target.getLateralVelocity(me);
	} // end of constructor (long,Enemy)

	/**
	 * Ελέγχει αν η επίθεση έφτασε το στόχο.
	 *
	 * @return true - Αν έφτασε στο στόχο(χωρίς να ελέχθει αν πέτυχε η επίθεση).<br>
	 *         false - Αν δεν έφτασε.
	 */
	public boolean goesToTarget() {
		final double distanceToEnemy = shooterLog.robotPoint.distance(targetRobot);
		return distanceToEnemy < (coverDistance - ERROR_DISTANCE_FOR_COVERDISTANCE);
	} // end of hitOnTarget(RobotState,long)

	private static final int ERROR_DISTANCE_FOR_COVERDISTANCE = 18;

	public void saveTargetInfo(long time) {
		hitTargetLog = new AttackLog(targetRobot);
		_hitTime = time;
	} // end of saveTargetInfo

	public void onPaint(Graphics2D paint) {
		if (!_isPainted) {
			return;
		}

		paint.setColor(Color.gray);
		/* Σχεδιάζει το κύμα επίθεσης. */
		paint.drawOval((int) (shooterLog.robotPoint.x - coverDistance), (int) (shooterLog.robotPoint.y - coverDistance),
				(int) (2 * coverDistance), (int) (2 * coverDistance));

		/* Σχεδιάζει το σημείο απ όπου ξεκίνησε η επίθεση. */
		paint.fillOval((int) (shooterLog.robotPoint.x - 2), (int) (shooterLog.robotPoint.y - 2), 4, 4);
		// Σχεδιάζει το στόχο που έχει αυτή η επίθεση.
		paint.fillOval((int) (targetRobot.x - 2), (int) (targetRobot.y - 2), 4, 4);

	} // end of onPaint(Graphics2D)

	/**
	 * Εκτελείται στο τέλος κάθε γύρου.
	 *
	 * @param event
	 */
	public void onStatus(StatusEvent event) {
		coverDistance = (long) ((event.getTime() - startTime) * velocity);
	} // end of onStatus(StatusEvent)

//    public void timeNowIs(long timeNow) {
//        coverDistance = (long) ((timeNow - startTime) * velocity);
//    } // end of timeNowIs(long)
	@Override
	public String toString() {
		StringBuilder text = new StringBuilder(100);
		text.append(startTime).append(",");
		text.append(_hitTime).append(",");
		text.append(shootingRobot.name).append(",");
		text.append(shooterLog.toString()).append(",");
		text.append(targetRobot.name).append(",");
		text.append(targetLog.toString()).append(",");
		text.append(hitTargetLog.toString()).append(",");
		text.append("\n");
		return text.toString();
	}

	/**
	 * Επιστρέφει true αν η επίθεση ειναι αληθινή, περιγράφει δηλαδή αν αυτή η
	 * επίθεση δημιουργήθηκε όταν έφυγε και σφαίρα προς τον αντίπαλο.
	 * 
	 * @return true - Αν η επίθεση είναι αληθινή<br>
	 *         false - Αν δεν είναι.
	 */
	public boolean isReal() {
		return isReal;
	} // end of isReal()

	public void isReal(boolean real) {
		this.isReal = real;
	} // end of isReal(boolean)

	public long getStartTime() {
		return startTime;
	}
	public boolean hasHit() {
		if(this.hitTargetLog != null) {
			return true;
		}
		return false;
	}
} // end of private class VirtualAttack
