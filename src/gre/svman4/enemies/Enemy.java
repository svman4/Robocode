package gre.svman4.enemies;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import gre.svman4.useful.MotionState;
import gre.svman4.useful.RobotState;
import robocode.BulletHitBulletEvent;
import robocode.BulletHitEvent;
import robocode.HitByBulletEvent;
import robocode.RoundEndedEvent;
import robocode.ScannedRobotEvent;

/**
 * Περιγράφει τον αντίπαλο του robot μας. Περιέχει πληροφορίες σχετικές με τον
 * αντίπαλο (θέση,ταχύτητα...).
 * <p>
 * <h1>Όπλο</h1> Κάθε αντίπαλος έχει ένα όπλο
 * (<code>gre.svman4.guns.OneVsOneGun</code>) που χρησιμοποιείται όταν θέλουμε
 * να στοχεύσουμε αυτό τον αντίπαλο. Το όπλο μπορεί να επιλέγει με την μέθοδο
 * <code>setGun(OneVsOneGun)</code>, αν η μέθοδος δεν κληθεί τότε
 * χρησιμοποιείται ένα
 * <code>LinearTargetingGun(gre.svman4.guns.LinearTargetingGun)</code>.
 * <p>
 * Καλό θα ήταν το όπλο να επιλέγεται κατά την δημιουργία του αντίπαλου ώστε το
 * όπλο να μπορεί να συλλέγει στατιστικά στοιχεία στόχευσης που τυχόν
 * χρησιμοποιεί.
 *
 * @date 25 Απρ 2015
 * @author Manos Gerakianakis
 */
public class Enemy extends RobotState  {

	/**
	 *
	 */
	public static final int		NO_NEW_ATTACK_FIND	= -1;
	private static final long	serialVersionUID		= 1L;
	/**
	 * Ο χρόνος (ticks που ανιχνεύθηκε νέα επίθεση από τον αντίπαλο. Αν δεν έχει
	 * βρεθεί τότε είναι -1.
	 */
	private long							newAttackTime;
	public double							deltaEnergy;

	public Enemy(ScannedRobotEvent event, MotionState myRobot ) {
		this(event.getName(), myRobot);
		// Υπολογίζει το σημείο που βρίσκεται ο εχθρός.
	} // end of constructor(ScannedRobotEvnt)

	public Enemy(String name, MotionState me ) {
		super((int)me.x,(int)me.y);
		this.name = name;
		this.alive = true;
		for (int i = 0; i < LATERAL_DIRECTION_BUFFER_SIZE; i++) {
			this.lateralDirectionArray.insertValue(1);
		}
	} // end of constructor(String)

	/**
	 * Εκτελείται όταν το robot μας χτυπηθεί απο σφαίρα αυτού του αντιπάλου.
	 *
	 * @param event
	 *          Πληροφορίες απο το συμβάν.
	 * @param mineRobot
	 *          Πληροφορίες για το robot μας.
	 */
	public void onHitByBullet(HitByBulletEvent event, MotionState mineRobot) {
	} // end of onHitByBullet(HitByBulletEvent,RobotState)

	public void onPaint(Graphics2D paint) {
		if (alive == false) {
			return;
		}
		paint.setColor(Color.RED);
		paint.draw(new Rectangle2D.Double(x - 18, y - 18, 36, 36));
	} // end of onPaint(Graphics2D))

	public void onRoundEnd(RoundEndedEvent event) {
	} // end of onRoundEnd(RoundEndedEvent)

	public void onScannedRobot(ScannedRobotEvent event, MotionState mineRobot) {
		double lastEnergy = energy; // Αποθηκεύει την ενέργεια του αντιπάλου για
		// μετέπειτα χρήση της.
		double lastVelocity = velocity; // Αποθηκεύει την ταχύτητα του αντιπάλου για
		// μετέπειτα χρήση της.
		// ----Αποθηκεύει την θέση του αντιπάλου.
		setLocation(mineRobot.project(event.getDistance(),
				mineRobot.heading + event.getBearingRadians()));
		deltaEnergy = energy - event.getEnergy();
		energy = (event.getEnergy());
		// Η στροφή που παίρνει το αντίπαλο robot.
		deltaHeading = heading - event.getHeadingRadians();
		heading = event.getHeadingRadians();
		deltaVelocity = velocity - event.getVelocity();
		velocity = event.getVelocity();
		// Υπολογισμός απολύτης σχετικής κατεύθυνσης-------------
		if (velocity != 0) {
			double enemyAbsoluteBearing = event.getBearingRadians()
					+ mineRobot.heading;
			double enemyLateralVelocity = event.getVelocity()
					* Math.sin(event.getHeadingRadians() - enemyAbsoluteBearing);
			if (enemyLateralVelocity >= 0) {
				lateralDirectionArray.insertValue(1);
			} else {
				lateralDirectionArray.insertValue(-1);
			}
		} 
		// ------------------------------------------------------
		if (velocity==0 ) {
			// Ο αντίπαλος είναι ακίνητος.
			movingTime=0;
		} else { 
			movingTime++;
		}
		
		double energyDiff = lastEnergy - energy;
		if (energyDiff < 3.01 && energyDiff > 0
				&& energyDiff != Math.abs(lastVelocity - velocity) * 0.5 - 1) {
			newAttackTime = event.getTime();
		}
		// Υπολογισμός σχετικής θέσης του αντιπάλου στο πεδίο μάχης
		relativePosition = getRelativePosition();
	} // end of onScannedRobot



	/**
	 * Όταν μια σφαίρα χτυπήσει τον αντίπαλο.
	 *
	 * @param event
	 */
	public void onBulletHit(BulletHitEvent event) {
		energy = event.getEnergy();
	} // end of onBulletHit(BulletHitEvent)

	/**
	 * Όταν μια σφαίρα του δικού μας robot χτυπήσει μια σφαίρα του αντιπάλου.
	 * Συλλέγει πληροφορίες στόχευσης του αντιπάλου.
	 *
	 * @param event
	 */
	public void onBulletHitBullet(BulletHitBulletEvent event) {
	} // end of onBulletHitBullet(BulletHitBulletEvent)

	/**
	 * @return
	 */
	public long findNewAttack() {
		long answer = newAttackTime;
		newAttackTime = NO_NEW_ATTACK_FIND;
		return answer;
	} // end of fineNewAttack

	private int getRelativePosition() {
		return FindRelativePosition.run(this);
	} // end of getRelativePosition()

} // end of class Enemy
