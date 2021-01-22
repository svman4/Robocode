/**
 * Feb 10, 2016 - 8:01:50 PM
 * 
 */
package gre.svman4.Logs;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Iterator;
import java.util.Vector;
import gre.svman4.Info;
import gre.svman4.attack.Attack;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.MotionState;
import gre.svman4.useful.RobotState;
import robocode.Rules;
import robocode.util.Utils;

/**
 * Κάνει όλες τις απαραίτητες ενέργειες που πρέπει για να βρεθεί ο τρόπος
 * στόχευσης του αντιπάλου.
 * <p>
 * Κράταει τα στατιστικά στοιχεία στόχευσης του αντιπάλου
 * 
 * @author Manos Gerakianakis
 *
 */
public class EnemyShootLog extends EnemyLog {
	protected class EnemyGunGuessAttack extends Attack {
		/**
		 * Η γωνία μεταξύ επιτιθέμενου και αμυνόμενου την στιγμή της επίθεσης.
		 */
		public double		directAngle;
		/**
		 * Η απόσταση που έχει διανύσει η επίθεση.
		 */
		public double			distanceTraveled	= 0;
		/**
		 * Δείχνει το σημείο απ όπου ξεκίνησε η επίθεση.
		 */
		public FieldPoint	fireLocation;
		/**
		 * Η σχετική κατεύθυνση του αντιπάλο ανάλογα με την κατεύθυνση του robot.
		 */
		public int				lateralDirection;
	} // end of class EnemyGunGuessFactor
	public static int			BINS												= Info.ENEMY_SHOOTING_LOG_BINS;
	public static double	_bins[]											= new double[BINS];

	
	public static double rollingAvg(double value, double newEntry, double n,
																	double weighting) {
		return (value * n + newEntry * weighting) / (n + weighting);
	}
	/**
	 * Περιέχει τις ενεργές επιθέσεις του αντιπάλου που έχουν γίνει αντιληπτές απο
	 * το robot μας.
	 */
	private Vector<EnemyGunGuessAttack>	attacks	= new Vector<EnemyGunGuessAttack>();
	private int						RollingAverageReadsCounter	= 0;

	/**
	 * @param me
	 *          Πληροφορίες του δικού μας robot.
	 * @param enemy
	 *          Ο αντίπαλος που θέλουμε να κρατήσουμε στατιστικά.
	 */
	public EnemyShootLog(MotionState me, RobotState enemy ) {
		super(me, enemy);
		return;
	} // end of constructor(RobotState,Enemy)

	private void drawAttack(Graphics2D paint, EnemyGunGuessAttack attack) {
		paint.setColor(Color.BLACK);
		double max = Double.MIN_VALUE;
		double min = Double.MAX_VALUE;
		for (int j = 0; j < BINS; j++) {
			if (_bins[j] < min) {
				min = _bins[j];
			} else if (_bins[j] > max) {
				max = _bins[j];
			}
		}
		FieldPoint temp1 = attack.fireLocation
				.project(attack.distanceTraveled - attack._velocity, getShootingAngle(0,
						attack._velocity, attack.lateralDirection, attack.directAngle));
		FieldPoint temp0 = attack.fireLocation
				.project(attack.distanceTraveled - attack._velocity, attack.directAngle);
		paint.setStroke(new BasicStroke((float) 2));
		for (int j = 1; j < BINS; j++) {
			temp0.setLocation(temp1);
			temp1.setLocation(attack.fireLocation.project(
					attack.distanceTraveled - attack._velocity, getShootingAngle(j,
							attack._velocity, attack.lateralDirection, attack.directAngle)));
			paint.setColor(getColor(min, _bins[j], max));
			paint.drawLine((int) temp0.x, (int) temp0.y, (int) temp1.x,
					(int) temp1.y);
			paint.fillOval((int) temp1.x - 1, (int) temp1.y - 1, 2, 2);
		}
		return;
	}

	public Attack getClosestAttack() {
		double closestDistance = Double.MAX_VALUE; // I just use use some very big
		// number here
		Attack surfWave = null;
		for (Attack attack : attacks) {
			double distance =  _mineRobot.distance(attack._shootingRobot)
					- attack._coverDistance;
			if (distance > attack._velocity && distance < closestDistance) {
				surfWave = attack;
				closestDistance = distance;
			}
		}
		return surfWave;
	} // end of getClosestAttack()

	double getShootingAngle(int OffsetBin, double velocity, int lateralDirection,
													double directAngle) {
		double factor = (2 * ((double) OffsetBin) - BINS - 1) / (BINS - 1);
		double offsetAngle = factor
				* _enemy.getMaxEscapeAngle(velocity * lateralDirection);
		double shootingAngle = offsetAngle + directAngle;
		return shootingAngle;
	} // end of getShootingAngle(int)

	@Override
	public void onEnemyAttackHit(Attack attack, FieldPoint hitPoint) {
		double desiredDirection = Math.atan2(hitPoint.x - attack._shootingRobot.x,
				hitPoint.y - attack._shootingRobot.y);
		double angleOffset = Utils
				.normalRelativeAngle(desiredDirection - (attack._shootingRobot.getAngleTo(attack._targetRobot)));
		double maxEscapeAngle = _enemy.getMaxEscapeAngle(attack._velocity);
		double guessFactor = Math.max(-1, Math.min(1, angleOffset / maxEscapeAngle))
				* 1;//attack.lateralDirection;
		int index = (int) Math.round((BINS - 1) / 2 * (guessFactor + 1));
		/* Αποθήκευση αποτελεσμάτων χωρίς κυλιόμενους μέσους-------------------- */
		/* for (int i = 0; i < BINS; i++) { // _bins[i]+=Math.pow(0.5,
		 * Math.abs(index - i)); _bins[i] += 1 / (Math.pow(index - i, 2) + 1); } */
		/* Αποθήκευση αποτελεσμάτων με κυλιόμενους μέσους-------------------- */
		for (int i = 0; i < BINS; i++) {
			_bins[i] = rollingAvg(_bins[i], 1 / (Math.pow(index - i, 2) + 1),
					Math.min(RollingAverageReadsCounter++, Info.ROLLINGAVERAGE_LIMIT), 1);
		}
		// ----------------------------------------------------------------------
		return;
	} // end of onEnemyAttackHit(Attack,FieldPoint)

	/**
	 * Καλείται όταν το robot μας χτυπηθεί απο σφαίρα του αντιπάλου, για να
	 * καταγραφούν οι πληροφορίες για την στόχευση του.
	 * 
	 * @param event
	 */
	public void onFindTargetingPoint(FieldPoint hitPoint) {
		Iterator<EnemyGunGuessAttack> attacksIterator = this.attacks.iterator();
		while (attacksIterator.hasNext()) {
			EnemyGunGuessAttack attack = attacksIterator.next();
			if ((attack.distanceTraveled
					- _mineRobot.distance(attack.fireLocation)) <= 3) {
				attacksIterator.remove();
				// Η επίθεση που μας χτύπησε βρέθηκε και απομένει μόνο η συλλογή των
				// στοιχείων.
				onEnemyAttackHit(attack, hitPoint);
				break;
			}
		}
		return;
	} // end of onHitByBullet(HitByBulletEvent)

	/**
	 * Όταν βρεθεί νέα επίθεση του αντιπάλου.
	 * 
	 * @param BulletPower
	 *          Η δύναμη της σφαίρας.
	 * 
	 */
	public void onNewAttack(double BulletPower) {
		EnemyGunGuessAttack attack = new EnemyGunGuessAttack();
		attack.directAngle = _enemy.getAngleTo(_mineRobot);
		attack.fireLocation = new FieldPoint(_enemy);
		attack.lateralDirection = (int) _enemy.lateralDirectionArray
				.getBeforeLastValue();
		attack._velocity = Rules.getBulletSpeed(BulletPower);
		attack.distanceTraveled = attack._velocity;
		attacks.add(attack);
		return;
	} // end of onNewAttack(double,double)

	/**
	 * 
	 */
	public void onPaint(Graphics2D paint) {
		try {
			Iterator<EnemyGunGuessAttack> it = attacks.iterator();
			while (it.hasNext()) {
				EnemyGunGuessAttack attack = it.next();
				drawAttack(paint, attack);

			}
		} catch (NullPointerException exp) {
			exp.printStackTrace();
		}
		return;
	} // end of onPaint(Graphics2D)

	/**
	 * @param event
	 */
	public void onRoundEnd() {
		attacks.clear();
		return;
	} // end of onRoundEnd(roundEndedEvent)

	public void onStatus() {
		Iterator<EnemyGunGuessAttack> it = this.attacks.iterator();
		while (it.hasNext()) {
			EnemyGunGuessAttack attack = it.next();
			attack.distanceTraveled += attack._velocity;
			if (attack.distanceTraveled >= (attack.fireLocation.distance(_mineRobot)
					+ 50)) {
				it.remove();
			}
		}
	} // end of onStatus(StatusEvent)

} // end of class EnemyShootingLog
