/**
 * Feb 10, 2016 - 8:01:50 PM
 * 
 */
package gre.svman4.Logs;

import java.awt.Color;
import java.awt.Graphics2D;
import gre.svman4.attack.Attack;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.MotionState;
import gre.svman4.useful.RobotState;

/**
 * Kρατάει στατιστικά στοιχεία του αντιπάλου.
 * <p>
 * 
 * @author Manos Gerakianakis
 * @date 14/01/2016
 */
@Deprecated
public abstract class EnemyLog {
	/**
	 * Tο robot μας.
	 */
	protected MotionState	_mineRobot;
	/**
	 * Ο αντίπαλος που θέλουμε να κρατήσουμε τα στατιστικά.
	 */
	protected RobotState				_enemy;

	public EnemyLog(MotionState me, RobotState enemy ) {
		_mineRobot = me;
		_enemy = enemy;
		return;
	} // end of constructor(RobotState,Enemy)

	/**
	 * Καλείται όταν το robot μας χτυπηθεί απο σφαίρα του αντιπάλου, για να
	 * καταγραφούν οι πληροφορίες για την στόχευση του.
	 * 
	 * @param event
	 */
	public abstract void onFindTargetingPoint(FieldPoint hitPoint);

	/**
	 * Αποθηκεύει τις πληροφορίες που βρέθηκαν αναλύωντας την εικονική επίθεση που
	 * δίνεται.
	 */
	public abstract void onEnemyAttackHit(Attack attack, FieldPoint hitPoint);

	public static double rollingAvg(double value, double newEntry, double n,
																	double weighting) {
		return (value * n + newEntry * weighting) / (n + weighting);
	}

	/**
	 * Όταν βρεθεί νέα επίθεση του αντιπάλου.
	 * 
	 * @param BulletPower
	 *          Η δύναμη της σφαίρας.
	 * 
	 */
	public abstract void onNewAttack(double BulletPower);

	/**
	 * Εκτελείται στο τέλος κάθε turn.
	 */
	public abstract void onStatus();

	/**
	 * Εκτελείται για να σχεδιάσει πληροφορίες.
	 */
	public abstract void onPaint(Graphics2D paint);

	protected Color getColor(double lower, double val, double higher) {
		double range = higher - lower;
		double value = Math.min(range, Math.max(val - lower, 0));
		double H = (value) / (range) * 0.4; // Hue (note 0.4 = Green, see
		// huge
		double S = 0.9; // Saturation
		double B = 0.9; // Brightness
		return Color.getHSBColor((float) H, (float) S, (float) B);
	} // end of getColor(double,double,double)

	/**
	 * Όταν Εκτελείται στο τέλος κάθε γύρου.
	 */
	public abstract void onRoundEnd();


} // end of class EnemyLog
