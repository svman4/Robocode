package gre.svman4.moves.LearningMove.waveSurfer;

import java.awt.Color;
import java.awt.Graphics2D;

import gre.svman4.attack.IEnemyAttack;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.MaxEscapeAngle;
import gre.svman4.useful.MotionState;
import robocode.Rules;
import robocode.util.Utils;

/**
 * Αναπαριστά ένα "κύμα" που πηγάζει από μια εχθρική βολή.
 * Η στρατηγική του Wave Surfing βασίζεται στην παρακολούθηση αυτών των κυμάτων.
 * Κάθε αντικείμενο αυτής της κλάσης περιέχει όλες τις πληροφορίες για μια συγκεκριμένη βολή
 * και "ταξιδεύει" (επεκτείνεται) στο πεδίο της μάχης με την ταχύτητα της σφαίρας.
 */
public class Wave implements IWave {

	/** Ο χρόνος (turn) που έγινε η βολή. */
	private long fireTime;
	/** Η ενέργεια του εχθρού τη στιγμή της βολής. */
	private double enemyEnergy;
	/** Η ταχύτητα του κύματος, που ισούται με την ταχύτητα της σφαίρας. */
	private double waveSpeed;
	/** Το σημείο εκκίνησης του κύματος (η θέση του εχθρού όταν πυροβόλησε). */
	private FieldPoint waveStartPoint;
	/** Η κατάσταση (θέση, κατεύθυνση κλπ.) του δικού μας robot τη στιγμή της βολής. */
	private MotionState mineRobotPointAtShooting;
	/** Η τρέχουσα απόσταση που έχει διανύσει το κύμα από το σημείο εκκίνησής του. */
	private double distanceTravelled;
	/** Το όνομα του εχθρού που πυροβόλησε. */
	private String shooterName;
	/** Η απόλυτη γωνία από τον εχθρό προς το δικό μας robot τη στιγμή της βολής. */
	private double directAngleBetweenShooterAndTarget;
	/** Η κατάσταση του εχθρού (shooter) τη στιγμή της βολής. */
	private MotionState shooter;

	// --- Getters για τις ιδιωτικές μεταβλητές ---
	public long getFireTime() {
		return fireTime;
	}

	public double getEnemyEnergy() {
		return enemyEnergy;
	}

	public double getWaveSpeed() {
		return waveSpeed;
	}

	public FieldPoint getWaveStartPoint() {
		return waveStartPoint;
	}

	public MotionState getMineRobotPointAtShooting() {
		return mineRobotPointAtShooting;
	}

	public double getDistanceTravelled() {
		return distanceTravelled;
	}

	/**
	 * Κατασκευαστής που δημιουργεί ένα νέο κύμα από ένα αντικείμενο επίθεσης.
	 * @param newAttack Το αντικείμενο που περιέχει τις πληροφορίες της εχθρικής βολής.
	 */
	public Wave(IEnemyAttack newAttack) {
		shooterName = newAttack.getEnemyName();
		fireTime = newAttack.getShootingTime();
		waveSpeed = Rules.getBulletSpeed(newAttack.getBulletPower());
		waveStartPoint = newAttack.getEnemyShootPoint();
		distanceTravelled = waveSpeed; // Ξεκινάει έχοντας ήδη διανύσει την απόσταση ενός γύρου
		enemyEnergy = newAttack.getEnemyEnergy();
		mineRobotPointAtShooting = newAttack.getTargetPointAtShootingTime();
		directAngleBetweenShooterAndTarget = waveStartPoint.getAngleTo(mineRobotPointAtShooting);
		shooter = (MotionState) newAttack.getShooter();

	} // end of constructor(IEnemyAttack)

	public String getShooterName() {
		return shooterName;
	}

	/**
	 * Καλείται σε κάθε νέο γύρο (turn) για να ενημερώσει την κατάσταση του κύματος.
	 * Προσομοιώνει την επέκταση του κύματος αυξάνοντας την απόσταση που έχει διανύσει.
	 */
	public void onNewTurn() {
		distanceTravelled += waveSpeed;
	}

	/**
	 * Μέθοδος για την οπτικοποίηση του κύματος (debugging).
	 * Σχεδιάζει μια γραμμή από το σημείο εκκίνησης του κύματος προς την κατεύθυνση της βολής.
	 */
	public void onPaint(Graphics2D paint) {
		paint.setColor(Color.GRAY);
		FieldPoint tempPoint = waveStartPoint.project(distanceTravelled, directAngleBetweenShooterAndTarget);
		paint.drawLine((int) waveStartPoint.x, (int) waveStartPoint.y, (int) tempPoint.x, (int) tempPoint.y);
		return;
	}

	@Override
	public double getDirectAngle() {
		return directAngleBetweenShooterAndTarget;
	}

	@Override
	public MotionState getShooter() {
		return shooter;
	}

	/**
	 * Υπολογίζει τον "Παράγοντα Πρόβλεψης" (Guess Factor) για μια δεδομένη τοποθεσία-στόχο.
	 * Ο παράγοντας αυτός αντιπροσωπεύει πού βρίσκεται η τοποθεσία σε σχέση με την κίνηση του robot
	 * από τέρμα δεξιά (παράγοντας +1) έως τέρμα αριστερά (παράγοντας -1).
	 * @param targetLocation Η τοποθεσία για την οποία θα υπολογιστεί ο παράγοντας (συνήθως η θέση του robot μας).
	 * @return Μια τιμή συνήθως μεταξύ -1 και 1.
	 */
	@Override
	public double getFactor(FieldPoint targetLocation) {
		int lateralDirection = getLateralDirection();
		double offsetAngle = (waveStartPoint.getAngleTo(targetLocation) - getDirectAngle());
		double maxEscapeAngle = MaxEscapeAngle.getMaxEscapeAngle(Rules.MAX_VELOCITY, waveSpeed);
		double factor = Utils.normalRelativeAngle(offsetAngle) / maxEscapeAngle * lateralDirection;
		return factor;

	} // end of getFactor

	/**
	 * @return Την πλευρική κατεύθυνση (1 για δεξιόστροφα, -1 για αριστερόστροφα) του robot μας
	 *         σε σχέση με την κατεύθυνση του όπλου του εχθρού τη στιγμή της βολής.
	 */
	@Override
	public int getLateralDirection() {
		return mineRobotPointAtShooting.getLateralDirection(shooter);
	}

} // end of class
