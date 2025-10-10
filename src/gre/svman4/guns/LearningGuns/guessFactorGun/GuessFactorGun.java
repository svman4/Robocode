/**
 * Feb 7, 2016 - 11:29:05 PM
 *
 */
package gre.svman4.guns.LearningGuns.guessFactorGun;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.HashMap;

import gre.svman4.guns.GunInformation;
import gre.svman4.guns.ICalculateBulletPower;
import gre.svman4.guns.NewTargetEvent;
import gre.svman4.guns.LearningGuns.IAttack;
import gre.svman4.guns.LearningGuns.LearningGun;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.RobotState;
import robocode.Rules;
import robocode.StatusEvent;
import robocode.util.Utils;

/**
 * <p>
 * Υλοποιεί ένα προηγμένο όπλο που χρησιμοποιεί τη στρατηγική "Guess Factor
 * Targeting". Αυτή η στρατηγική δεν στοχεύει απλώς εκεί που είναι ο εχθρός,
 * αλλά προσπαθεί να προβλέψει πού θα κινηθεί.
 * </p>
 *
 * <p>
 * Η βασική ιδέα είναι η εξής: για κάθε βολή, υπολογίζεται το εύρος των πιθανών
 * κινήσεων του εχθρού (από τέρμα αριστερά έως τέρμα δεξιά). Αυτό το εύρος
 * ονομάζεται "μέγιστη γωνία διαφυγής". Στη συνέχεια, η πραγματική θέση του
 * εχθρού όταν η σφαίρα φτάνει εκεί, αντιστοιχίζεται σε έναν "Παράγοντα
 * Πρόβλεψης" (Guess Factor), που είναι μια τιμή συνήθως από -1 έως 1.
 * </p>
 *
 * <p>
 * Το όπλο συλλέγει στατιστικά για αυτούς τους παράγοντες, κατηγοριοποιώντας
 * τους ανάλογα με διάφορες συνθήκες (π.χ. απόσταση, ταχύτητα εχθρού). Αυτή η
 * διαδικασία ονομάζεται "τμηματοποίηση" (segmentation). Όταν έρχεται η ώρα να
 * πυροβολήσει, το όπλο βρίσκει την τρέχουσα συνθήκη, εξετάζει τα στατιστικά,
 * και στοχεύει στον "Παράγοντα Πρόβλεψης" που έχει εμφανιστεί τις περισσότερες
 * φορές στο παρελθόν για αυτή τη συνθήκη.
 * </p>
 *
 * <p>
 * Το όπλο χρησιμοποιεί τις τεχνικές:
 * </p>
 *
 * <ul>
 * <li>
 * <p>
 * <strong>Bin Smoothing:</strong><br>
 * <a href="http://robowiki.net/wiki/Bin_Smoothing">Δες σχετικές πληροφορίες στο
 * robowiki.net</a><br>
 * Όταν μαθαίνει από μια βολή, δεν ενισχύει μόνο το ακριβές σημείο που βρέθηκε ο
 * εχθρός, αλλά και τα γειτονικά του σημεία (bins), με φθίνουσα ένταση. Αυτό
 * κάνει τη μάθηση πιο ομαλή και ανεκτική σε μικρά σφάλματα.
 * </p>
 * </li>
 * <li><strong>Κυλιόμενοι Μέσοι Όροι (Rolling Averages):</strong><br>
 * <a href="http://robowiki.net/wiki/Rolling_Averages">Δες σχετικές πληροφορίες
 * στο robowiki.net</a><br>
 * Δίνει μεγαλύτερη βαρύτητα στα πιο πρόσφατα δεδομένα, επιτρέποντας στο όπλο να
 * προσαρμόζεται γρήγορα αν ο αντίπαλος αλλάξει τακτική.</li>
 * </ul>
 *
 * @author svman4
 */
public class GuessFactorGun extends LearningGun {

	/**
	 * Ένας HashMap που αποθηκεύει τα στατιστικά δεδομένα για κάθε εχθρό ξεχωριστά.
	 * Το κλειδί είναι το όνομα του εχθρού (String) και η τιμή είναι ένα αντικείμενο
	 * EnemyInfo που περιέχει τον πίνακα με τα στατιστικά (factors).
	 */
	private static final HashMap<String, EnemyInfo> enemies = new HashMap<String, EnemyInfo>();

	/**
	 * Αντικείμενο που υλοποιεί τη λογική για τον υπολογισμό της δύναμης της
	 * σφαίρας.
	 */
	private ICalculateBulletPower bulletPowerCalculator;
	/**
	 * Αντικείμενο που παρέχει τις παραμέτρους διαμόρφωσης για το GuessFactorGun
	 * (π.χ. αριθμός bins).
	 */
	private IGuessFactorGunInfo guessFactorInfo;

	private double paintConfidenceValue = 0;

	private double paintShootingAngle = 0;

	private double paintBulletPower = 1;

	/**
	 * Κατασκευαστής του όπλου.
	 * 
	 * @param info                 Παράμετροι διαμόρφωσης για το όπλο.
	 * @param mineRobot            Η κατάσταση του δικού μας robot.
	 * @param calculateBulletPower Λογική υπολογισμού της δύναμης της σφαίρας.
	 */
	public GuessFactorGun(IGuessFactorGunInfo info, RobotState mineRobot, ICalculateBulletPower calculateBulletPower) {
		super(mineRobot);
		guessFactorInfo = info;
		_mineRobot = mineRobot;
		this.bulletPowerCalculator = calculateBulletPower;
	} // end of constructor(Robotstate,CalculateBulletPower)

	/**
	 * Εφαρμόζει την "τμηματοποίηση" (segmentation). Δηλαδή, επιλέγει και επιστρέφει
	 * τον κατάλληλο μονοδιάστατο πίνακα στατιστικών (bins) από τον πολυδιάστατο
	 * πίνακα, με βάση την τρέχουσα κατάσταση.
	 * 
	 * @param _target Ο τρέχων στόχος.
	 * @param info    Τα αποθηκευμένα στατιστικά για αυτόν τον στόχο.
	 * @return Ένας μονοδιάστατος πίνακας double που περιέχει τις βαθμολογίες για
	 *         κάθε Guess Factor bin.
	 */
	private double[] getFactors(RobotState _target, double bulletPower, EnemyInfo info) {

		final int bulletVelocity = getIndex(Rules.getBulletSpeed(bulletPower),
				Rules.getBulletSpeed(Rules.MIN_BULLET_POWER), Rules.getBulletSpeed(Rules.MAX_BULLET_POWER),
				guessFactorInfo.getGuessFactorAttackSpeedBins());
		// Υπολογισμός των δεικτών για κάθε "διάσταση" της τμηματοποίησης.
		
		final int turningIndex = getIndex(_target.deltaHeading, Rules.MAX_TURN_RATE_RADIANS,
				-Rules.MAX_TURN_RATE_RADIANS, guessFactorInfo.getGuessFactorTurningRatioBins());

		final int distanceIndex = getIndex(_mineRobot.distance(_target), guessFactorInfo.getGuessFactorMaxDistance(),
				guessFactorInfo.getGuessFactorDistanceBins());

		final int velocityIndex = getVelocityIndex(_target.velocity, guessFactorInfo.getGuessFactorVelocityBins());
		
		final int movingTimeIndex = getIndex(_target.movingTime, guessFactorInfo.getGuessFactorMaxMovingTime(),
				guessFactorInfo.getGuessFactorMovingTimeBins());
		
		assert info.factors != null;
		// Επιστροφή του σωστού "slice" του πίνακα στατιστικών.
		return info.factors[movingTimeIndex][bulletVelocity][velocityIndex][turningIndex][distanceIndex];
	} // end of getFactors(Robotstate,EnemyInfo

	/**
	 * Η κύρια μέθοδος του όπλου. Υπολογίζει και επιστρέφει την καλύτερη γωνία και
	 * δύναμη βολής για τον τρέχοντα στόχο.
	 * 
	 * @return Ένα αντικείμενο GunInformation με τις πληροφορίες βολής, ή null αν
	 *         δεν πρέπει να πυροβολήσει.
	 */
	@Override
	public GunInformation getFiringInformation() {
		if (this.target == null || target.alive == false) {
			// Αν δεν υπάρχει στόχος ή είναι νεκρός, δεν κάνουμε τίποτα.
			return null;
		}
		// Ανακτά τα στατιστικά για τον τρέχοντα στόχο.
		EnemyInfo info = enemies.get(target.name);

		if (info == null) {
			// Αν δεν υπάρχουν στατιστικά (πρώτη φορά που βλέπουμε τον εχθρό),
			// δημιουργεί μια νέα εγγραφή.
			insertEnemy(target);
			info = enemies.get(target.name);

		}
		GunInformation shootingInfo = new GunInformation();
		// Υπολογίζει τη δύναμη της σφαίρας μέσω του παρεχόμενου αντικειμένου.
		shootingInfo.bulletPower = bulletPowerCalculator.calculate(_mineRobot, target);

		// Με βάση την τρέχουσα κατάσταση (απόσταση, ταχύτητα κλπ.),
		// ανακτά τον μονοδιάστατο πίνακα με τα "bins" που αντιστοιχεί σε αυτή τη
		// συνθήκη.
		double[] factors = getFactors(target, shootingInfo.bulletPower, info);

		// Βρίσκει το "bin" (δηλαδή τον παράγοντα πρόβλεψης) με την υψηλότερη
		// βαθμολογία.
		// Αυτό είναι το σημείο όπου, στατιστικά, είναι πιο πιθανό να πάει ο εχθρός.
		int mostVisitedBin = ((guessFactorInfo.getGuessFactorBins() - 1) / 2); // Αρχικοποίηση στο κεντρικό bin

		double sumFactorsValue = 0;
		for (int i = 0; i < guessFactorInfo.getGuessFactorBins(); i++) {

			if (factors[i] > factors[mostVisitedBin]) {
				mostVisitedBin = i;
			}
			sumFactorsValue += factors[i];
		}
		if (sumFactorsValue == 0) {
			sumFactorsValue = 1; // Αποφυγή διαίρεσης με το μηδέν
		}
		// Υπολογισμός της "βεβαιότητας" της βολής για σκοπούς οπτικοποίησης.
		paintConfidenceValue = factors[mostVisitedBin] / sumFactorsValue;
		paintBulletPower = (shootingInfo.bulletPower);
		// Μετατρέπει το "bin" που βρέθηκε σε πραγματική γωνία στόχευσης.
		shootingInfo.shootingAngle = getShootingAngle(mostVisitedBin, shootingInfo.bulletPower);

		paintShootingAngle = shootingInfo.shootingAngle; // Αποθήκευση για την onPaint
		return shootingInfo;
	} // end of getFiringInformation

	/**
	 * Μετατρέπει μια συνεχόμενη τιμή (π.χ. ταχύτητα) σε έναν ακέραιο δείκτη πίνακα
	 * (index).
	 * 
	 * @param value    Η τιμή προς μετατροπή.
	 * @param maxValue Η μέγιστη δυνατή τιμή που μπορεί να πάρει το 'value'.
	 * @param bins     Ο συνολικός αριθμός των "bins" (τμημάτων) για αυτή τη
	 *                 διάσταση.
	 * @return Ο υπολογισμένος δείκτης (από 0 έως bins-1).
	 */
	private int getIndex(double value, double maxValue, int bins) {
		double index = value * bins / maxValue;

		return (int) Math.max(0, Math.min(index, bins - 1));
	}

	private int getIndex(double value, double maxValue, double minValue, int bins) {
		double index = bins * (value - minValue) / (maxValue - minValue);

		return (int) Math.max(0, Math.min(index, bins - 1));
	}

	@Override
	public String getName() {
		return "GuessFactorGun";
	} // end of getName()

	/**
	 * Μετατρέπει έναν δείκτη "bin" σε απόλυτη γωνία στόχευσης (σε rad).
	 * 
	 * @param mostVisitedBin Ο δείκτης του "bin" με την υψηλότερη βαθμολογία.
	 * @param bulletPower    Η δύναμη της σφαίρας (χρησιμοποιείται για τον
	 *                       υπολογισμό της μέγιστης γωνίας διαφυγής).
	 * @return Η τελική γωνία στόχευσης σε ακτίνια (radians).
	 */
	private double getShootingAngle(int mostVisitedBin, double bulletPower) {
		// Η γωνία απευθείας προς τον στόχο, χωρίς καμία πρόβλεψη.
		double directAngle = _mineRobot.getAngleTo(target);

		// Το γωνιακό "πλάτος" κάθε bin. Υπολογίζεται από τη μέγιστη γωνία διαφυγής του
		// εχθρού.
		double binWidth = target.getMaxEscapeAngle(Rules.getBulletSpeed(bulletPower))
				/ (double) ((guessFactorInfo.getGuessFactorBins() - 1) / 2);
		int targetLateralDirection = _mineRobot.getLateralDirection(target);
		// Υπολογίζει την απόκλιση (offset) από την απευθείας γωνία.
		double angle = binWidth * (mostVisitedBin - ((guessFactorInfo.getGuessFactorBins() - 1) / 2));
		angle *= targetLateralDirection;
		// Προσθέτει την απόκλιση στην απευθείας γωνία για να πάρει την τελική γωνία
		// στόχευσης.
		double shootingAngle = directAngle + angle;
		return shootingAngle;
	} // end of getShootingAngle

	private int getVelocityIndex(double velocity, int bins) {
		if (velocity == 0.0) {
			// Αν ο αντίπαλος είναι ακίνητος.
			return 0;
		}
		return 1 + getIndex(velocity, Rules.MAX_VELOCITY, -Rules.MAX_VELOCITY, bins - 1);
	}

	/**
	 * Εισάγει έναν νέο εχθρό στον HashMap 'enemies'.
	 * 
	 * @param enemy Η κατάσταση του εχθρού προς εισαγωγή.
	 */
	private void insertEnemy(RobotState enemy) {
		EnemyInfo info = new EnemyInfo(guessFactorInfo);
		enemies.put(enemy.name, info);
	} // end of insertEnemy(AdvancedRobot,RobotState)

	/**
	 * Η μέθοδος εκμάθησης. Καλείται όταν μια βολή (πραγματική ή εικονική) έχει
	 * ολοκληρωθεί, και ενημερώνει τα στατιστικά ανάλογα με το αποτέλεσμα.
	 * 
	 * @param attack Το αντικείμενο Attack που περιέχει όλες τις πληροφορίες για τη
	 *               βολή.
	 */
	@Override
	public void onNewLearningAttackFound(IAttack mainAttack) {
		if (!(mainAttack instanceof IGuessFactorAttack))
			return;
		IGuessFactorAttack attack = (IGuessFactorAttack) mainAttack;

		// Υπολογίζει τον πραγματικό "Παράγοντα Πρόβλεψης" (Guess Factor) για αυτή τη
		// βολή.
		final double offsetAngle = attack.getAttackingDiffAngle();

		final double maxEscapeAngle = attack.getTargetMaxEscapeAngleWhenShooting();

		double factor = Utils.normalRelativeAngle(offsetAngle) / maxEscapeAngle;

		factor *= attack.getTargetLateralDirectionWhenShooting();

		// Μετατρέπει τον παράγοντα (τιμή από -1 έως 1) σε δείκτη πίνακα (bin index).
		int factorIndex = (int) limit(0, factor * ((guessFactorInfo.getGuessFactorBins() - 1) / 2)
				+ ((guessFactorInfo.getGuessFactorBins() - 1) / 2), guessFactorInfo.getGuessFactorBins() - 1);

		// Υπολογίζει τους δείκτες τμηματοποίησης (segmentation) που αντιστοιχούν στη
		// στιγμή της βολής.
		double distanceOnHit = attack.getDistanceWhenShooting();

		double targetVelocityOnShoot = attack.getTargetVelocityWhenShooting();
		double attackSpeed = attack.getAttackVelocity();
		long movingTimeAfterStop = attack.getTargetMovingTimeWhenShooting();

		String enemyName = attack.getTargetName();
		int distanceIndex = getIndex(distanceOnHit,

				guessFactorInfo.getGuessFactorMaxDistance(), guessFactorInfo.getGuessFactorDistanceBins());
		int attackSpeedIndex = getIndex(attackSpeed, Rules.getBulletSpeed(Rules.MIN_BULLET_POWER),
				Rules.getBulletSpeed(Rules.MAX_BULLET_POWER), guessFactorInfo.getGuessFactorAttackSpeedBins());

		int turningIndex = getIndex(attack.getTargetTurningRatioWhenShooting() + Rules.MAX_TURN_RATE_RADIANS,
				Rules.MAX_TURN_RATE_RADIANS + Rules.MAX_TURN_RATE_RADIANS,
				guessFactorInfo.getGuessFactorTurningRatioBins());
		int velocityIndex = getVelocityIndex(targetVelocityOnShoot, guessFactorInfo.getGuessFactorVelocityBins());

		int movingTimeIndex = getIndex(movingTimeAfterStop, guessFactorInfo.getGuessFactorMaxMovingTime(),
				guessFactorInfo.getGuessFactorMovingTimeBins());

		// Ανακτά τις πληροφορίες του αντιπάλου.
		EnemyInfo info = enemies.get(enemyName);
		if (info == null) {
			info = new EnemyInfo(this.guessFactorInfo);
			enemies.put(enemyName, info);
		}

		// Υπολογίζει το "βάρος" της εκμάθησης. Οι πραγματικές βολές έχουν συνήθως
		// μεγαλύτερο βάρος.
		double attackLearningWeight;
		long rollingAverageCounter = info.rollingAverageCounter;
		if (attack.isReal()) {
			attackLearningWeight = guessFactorInfo.getGuessFactorRealAttackWeight();
		} else {
			attackLearningWeight = guessFactorInfo.getGuessFactorVirtualAttackWeight();
		}

		// Ενημερώνει τα στατιστικά. Αυτές οι ένθετες επαναλήψεις υλοποιούν το "bin
		// smoothing".
		// Αντί να ενημερωθεί μόνο το ένα κελί του πίνακα, ενημερώνονται όλα, αλλά με
		// μια τιμή
		// που εξαρτάται από την "απόστασή" τους από το πραγματικό συμβάν.
		for (int movingTimeCount = 0; movingTimeCount < guessFactorInfo
				.getGuessFactorMovingTimeBins(); movingTimeCount++) {
			
			double movingTimeDiff=movingTimeIndex-movingTimeCount;
			double movingTimeField=movingTimeDiff*movingTimeDiff;
			for (int bulletSpeedCount = 0; bulletSpeedCount < guessFactorInfo
					.getGuessFactorAttackSpeedBins(); bulletSpeedCount++) {
				double bulletFieldDiff = attackSpeedIndex - bulletSpeedCount;

				double BulletField = bulletFieldDiff * bulletFieldDiff;
				for (int velocityCount = 0; velocityCount < guessFactorInfo
						.getGuessFactorVelocityBins(); velocityCount++) {
					double velocityFieldDiff = velocityIndex - velocityCount;

					double velocityField = velocityFieldDiff * velocityFieldDiff;
					for (int turningCount = 0; turningCount < guessFactorInfo
							.getGuessFactorTurningRatioBins(); turningCount++) {
						double turningFieldDiff = turningIndex - turningCount;

						double turnRateField = turningFieldDiff * turningFieldDiff;
						for (int distanceCount = 0; distanceCount < guessFactorInfo
								.getGuessFactorDistanceBins(); distanceCount++) {
							double distanceFieldDiff = distanceIndex - distanceCount;

							double distanceField = distanceFieldDiff * distanceFieldDiff;

							for (int offsetCount = 0; offsetCount < guessFactorInfo
									.getGuessFactorBins(); offsetCount++) {
								double offsetField = (Math.pow(factorIndex - offsetCount, 2));
								double valueNow = info.factors[movingTimeCount][bulletSpeedCount][velocityCount][turningCount][distanceCount][offsetCount];

								// Η νέα τιμή βασίζεται στο πόσο "κοντά" είναι αυτό το κελί στο πραγματικό
								// συμβάν.
								double newValue = 1 / (movingTimeField+BulletField + distanceField + velocityField + turnRateField
										+ offsetField + 1);
								// Εφαρμόζει τον κυλιόμενο μέσο όρο για να συνδυάσει την παλιά τιμή με τη νέα.
								double value = rollingAvg(valueNow, newValue, rollingAverageCounter,
										attackLearningWeight);
								info.factors[movingTimeCount][bulletSpeedCount][velocityCount][turningCount][distanceCount][offsetCount] = value;
							}
						}
					}
				}
			}
		}
		if (info.rollingAverageCounter < guessFactorInfo.getGuessFactorRollingAverageCounterLimit()) {
			// Αυξάνει τον μετρητή που χρησιμοποιείται στον κυλιόμενο μέσο όρο.
			info.rollingAverageCounter++;
		}
	} // end of onNewLearningAttackFound(Attack)

	/**
	 * Καλείται όταν αλλάζει ο στόχος.
	 */
	@Override
	public void onNewTargetEvent(NewTargetEvent newTargetEvent) {
		target = newTargetEvent.getTarget();
		if (target == null) {
			return;
		}
		// Εξασφαλίζει ότι υπάρχει εγγραφή στατιστικών για τον νέο στόχο.
		EnemyInfo test = enemies.get(target.name);
		if (test == null) {
			insertEnemy(target);
		}
	} // end of onNewTargetEvent(NewTargetEvent)

	@Override
	public void onNewTurnEvent(StatusEvent event) {
		return;
	} // end of onNewTurnEvent

	/**
	 * Μέθοδος για την οπτικοποίηση των δεδομένων του όπλου στην οθόνη (debugging).
	 */
	@Override
	public void onPaint(Graphics2D paint) {
		if (target == null || !target.alive) {
			return;
		}

		java.awt.Stroke originalStroke = paint.getStroke();

		// 1. Ορίζουμε το εύρος ακτίνας για την οπτικοποίηση των bins
		final double visualizationDistanceEnd = _mineRobot.distance(target) - 20; // Εξωτερικό άκρο
		final double visualizationDistanceStart = visualizationDistanceEnd - 15; // Εσωτερικό άκρο (μήκος γραμμής 15)

		EnemyInfo info = enemies.get(target.name);
		double[] bins = getFactors(target, paintBulletPower, info);
		assert bins != null && bins.length > 0;

		// 2. Βρίσκει την ελάχιστη και μέγιστη τιμή στα bins για να κανονικοποιήσει τα
		// χρώματα.
		double maxValueBins = bins[0];
		double minValueBins = bins[0];
		for (int j = 1; j < bins.length; j++) {
			if (bins[j] < minValueBins) {
				minValueBins = bins[j];
			} else if (bins[j] > maxValueBins) {
				maxValueBins = bins[j];
			}
		}

		FieldPoint startPoint = new FieldPoint();
		FieldPoint endPoint = new FieldPoint();

		// 3. Σχεδιάζει όλα τα bins ως χρωματιστές ακτινικές γραμμές
		paint.setStroke(new java.awt.BasicStroke(1.5f)); // Ελαφρώς πιο παχύ stroke για τις γραμμές των bins

		for (int j = 0; j < bins.length; j++) {
			double angle = getShootingAngle(j, 3); // Υπολογίζει τη γωνία για αυτό το bin (με bullet power 3 για
													// οπτικοποίηση)

			// Υπολογισμός σημείων αρχής και τέλους
			startPoint.setLocation(_mineRobot.project(visualizationDistanceStart, angle));
			endPoint.setLocation(_mineRobot.project(visualizationDistanceEnd, angle));

			// Υπολογισμός χρώματος (Πράσινο/Χαμηλή βαθμολογία -> Κόκκινο/Υψηλή βαθμολογία)
			double normalizedDanger = (maxValueBins > 0) ? bins[j] / maxValueBins : 0;
			int red = (int) (normalizedDanger * 255);
			int green = (int) ((1 - normalizedDanger) * 255);
			int alphaChannel = (int) (100 + normalizedDanger * (255 - 100)); // Υψηλότερη βαθμολογία = πιο αδιαφανές

			paint.setColor(new java.awt.Color(red, green, 0, alphaChannel));

			// Σχεδιάζει το τμήμα γραμμής για το bin
			paint.drawLine((int) startPoint.x, (int) startPoint.y, (int) endPoint.x, (int) endPoint.y);
		}

		// 4. Σχεδιάζει την τελική επιλεγμένη γωνία στόχευσης (Κόκκινη γραμμή)
		paintShootingAngle(paint, visualizationDistanceStart, visualizationDistanceEnd);

		// 5. Επαναφέρει το αρχικό stroke
		paint.setStroke(originalStroke);

		// 6. Εμφανίζει τη "βεβαιότητα" της βολής ως ποσοστό.
		paint.setColor(Color.white);
		String confidenceText = String.format("Confidence : %.2f%%", paintConfidenceValue * 100);
		paint.drawString(confidenceText, 30, 30);
	} // end of onPaint(Graphics2D)

	/**
	 * Σχεδιάζει την τελική επιλεγμένη γωνία στόχευσης. * @param paint Ο χώρος
	 * σχεδίασης.
	 * 
	 * @param startDistance Η απόσταση από το ρομπότ όπου ξεκινά η γραμμή.
	 * @param endDistance   Η απόσταση από το ρομπότ όπου τελειώνει η γραμμή.
	 */
	private void paintShootingAngle(Graphics2D paint, double startDistance, double endDistance) {
		// Η γραμμή της τελικής βολής ξεκινά από το εσωτερικό άκρο των bins και είναι
		// λίγο μεγαλύτερη
		FieldPoint startPoint = _mineRobot.project(startDistance, paintShootingAngle);
		FieldPoint endPoint = _mineRobot.project(endDistance + 5, paintShootingAngle); // +5 για μεγαλύτερη έμφαση

		paint.setColor(Color.RED);
		paint.setStroke(new java.awt.BasicStroke(3f)); // Πιο παχύ stroke για την τελική βολή
		paint.drawLine((int) startPoint.x, (int) startPoint.y, (int) endPoint.x, (int) endPoint.y);
	}

	// Σημείωση: Οι βοηθητικές μέθοδοι limit() και rollingAvg() που καλούνται στον
	// παραπάνω κώδικα
	// δεν ορίζονται μέσα σε αυτή την κλάση. Υποτίθεται ότι είναι διαθέσιμες από
	// κάποια άλλη
	// κλάση ή βιβλιοθήκη στο περιβάλλον του project.

} // end of class (GuessFactorGun
