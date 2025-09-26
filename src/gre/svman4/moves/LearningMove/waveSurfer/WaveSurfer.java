package gre.svman4.moves.LearningMove.waveSurfer;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.HashMap;

import gre.svman4.OnHitByBulletListener;
import gre.svman4.attack.IEnemyAttack;
import gre.svman4.attack.IEnemyAttackListener;

import gre.svman4.moves.Move;
import gre.svman4.moves.MovingOrder;
import gre.svman4.moves.WallSmoothing;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.MaxEscapeAngle;
import gre.svman4.useful.RobotState;
import robocode.RoundEndedEvent;
import robocode.Rules;
import robocode.StatusEvent;
import robocode.util.Utils;

public class WaveSurfer extends Move implements IEnemyAttackListener, OnHitByBulletListener {

	/**
	 * Περιέχονται όλες οι πληροφορίες για τον τρόπο στόχευσης κάθε αντιπάλου. Για
	 * να υπάρχουν στοιχεία γι αυτόν τον αντίπαλο θα πρέπει το όπλο να έχει
	 * εκπαιδευτεί για τον συγκεκριμμένο αντίπαλο τουλάχιστον μια φορά.
	 */
	private static final HashMap<String, WaveSurferEnemyInfo> enemies = new HashMap<String, WaveSurferEnemyInfo>();

	private double wallMargin;
	/**
	 * Οι ενεργές επιθέσεις των αντιπάλων, πιθανών προς το robot μας.
	 */

	private ArrayList<IWave> waveList = new ArrayList<IWave>();

	private IWaveSurferInfo waveSurferProps;

	private double paintAngle;

	private FieldPoint paintPredictPoint;

	public WaveSurfer(RobotState mineRobot, IWaveSurferInfo props) {
		super(mineRobot);
		wallMargin = props.getWallMargin();
		waveSurferProps = props;
		paintPredictPoint = (FieldPoint) mineRobot.clone();
	} // end of constructor(RobotState)

	@Override
	public String getName() {
		return "Wave surfer";
	} // end of getName()

	@Override
	public MovingOrder getMovingInfo() {
		/* Η επίθεση που θα προσπαθήσει να αποφύγει το robot. */
		IWave wave = findClosestWave();
		MovingOrder order = new MovingOrder();
		if (wave == null) {
			/* Αν δε βρεθεί επίθεση τότε δεν υπάρχει λόγος κίνησης του robot. */
			order.movingAngle = _mineRobot.heading;
//			 order.movingAngle = WallSmoothing.run(_movingArea, wallMargin, _mineRobot,
//			 _mineRobot.heading,WallSmoothing.ORIENTATION_LEFT);
			order.speed = 0;
			order.distance = 0;
			return order;
		}

		/* Περιέχει τις πληροφορίες για τον τρόπο στόχευσης του αντιπάλου. */
		WaveSurferEnemyInfo info = null;

		/*
		 * Ανασύρει απο την μνήμη της πληροφορίες στόχευσης για τον συγκέκριμμένο
		 * αντίπαλο.
		 */
		info = enemies.get(wave.getShooterName());

		if (info == null) {
			/*
			 * Αν δε βρεθούν στατιστικά στοιχεία για τον αντίπαλο τότε το robot συνεχίζει
			 * την κίνηση ευθεία.
			 */
			order.speed = 0;
			order.movingAngle = WallSmoothing.run(_movingArea, wallMargin, _mineRobot, order.movingAngle,
					WallSmoothing.ORIENTATION_LEFT);
			return order;
		}

		double dinstanceShooterToTarget = wave.getShooter().distance(wave.getMineRobotPointAtShooting());

		double targetVelocity = wave.getMineRobotPointAtShooting().velocity;
		double[] factors = getFactors(info, dinstanceShooterToTarget, targetVelocity);

		double minDanger = Double.MAX_VALUE;
		FieldPoint targetPos = null;

		// Επαναληπτική διαδικασία σε όλα τα bins/guessFactors
		// Υποθέτοντας ότι τα bins είναι 41 (GFIndex 0 έως 40)
		for (int gfIndex = 0; gfIndex < factors.length; gfIndex++) {

			// 1. Υπολογισμός του κινδύνου για το τρέχον bin
			double currentDanger = factors[gfIndex];

			// 2. Εάν ο κίνδυνος είναι μικρότερος από τον ελάχιστο μέχρι στιγμής...
			if (currentDanger < minDanger) {
				// Υπολογισμός του κέντρου των bins. Χρησιμοποιούμε 2.0 για να εξασφαλίσουμε
				// διαίρεση κινητής υποδιαστολής.
				double halfBins = (factors.length - 1) / 2.0;
				double guessFactor = (gfIndex - halfBins) / halfBins;

				// 3. Προσομοίωση της θέσης για αυτό το GuessFactor
				// Αυτή η νέα μέθοδος αντικαθιστά την παλιά predictPosition
				targetPos = predictPositionForBin(wave, guessFactor);

				// 4. Υπολογισμός της γωνίας κίνησης προς αυτή τη θέση
				// Στόχος: η γωνία που οδηγεί το robot να επιτύχει τη θέση predictedPos
				// 4. **ΣΩΣΤΗ ΛΟΓΙΚΗ:** Υπολογίστε την πραγματική γωνία στόχου για το τρέχον GF

				// 5. Ενημέρωση του καλύτερου αποτελέσματος
				minDanger = currentDanger;

			}
		}
		double speed = Rules.MAX_VELOCITY;
		if (targetPos == null) {
			order = new MovingOrder(_mineRobot.heading, 0);
			return order;
		}

		order.movingAngle = _mineRobot.getAngleTo(targetPos);
		order.distance = _mineRobot.distance(targetPos);
		order.speed = speed;
		paintPredictPoint = targetPos;
		paintAngle = order.movingAngle;
		return order;
	} // end of run()

	/**
	 * Προσομοιώνει τη μελλοντική θέση του robot ενώ προσπαθεί να κινηθεί στην
	 * πορεία που αντιστοιχεί σε ένα συγκεκριμένο GuessFactor. * @param surfWave Το
	 * κύμα σφαίρας (bullet wave) που αποφεύγεται.
	 * 
	 * @param guessFactor Η τιμή GuessFactor (-1.0 έως 1.0) του bin προς εξέταση.
	 * @param direction   Η επιθυμητή κατεύθυνση κίνησης (-1 ή 1) για το wall
	 *                    smoothing.
	 * @return Το σημείο (FieldPoint) όπου το robot προβλέπεται ότι θα αναχαιτιστεί.
	 */
	private FieldPoint predictPositionForBin(IWave surfWave, double guessFactor) {

		// 1. Αρχικοποίηση Κατάστασης
		FieldPoint predictedPosition = (FieldPoint) _mineRobot.clone();
		double predictedVelocity = _mineRobot.velocity;
		double predictedHeading = _mineRobot.heading;

		// Η κατεύθυνση για το WallSmoothing πρέπει να βασίζεται στην πλάγια κίνηση
		// που αντιστοιχεί στο GF. Αν GF < 0 (αριστερή πλευρά), η κίνηση είναι προς τα
		// δεξιά.
		// Αν GF >= 0 (δεξιά πλευρά), η κίνηση είναι προς τα αριστερά.
		// Υποθέτουμε ότι το WallSmoothing.ORIENTATION_LEFT/RIGHT αντιστοιχεί σε 1/-1.
		// Εάν το WallSmoothing.ORIENTATION_LEFT είναι 1, τότε:
		int direction = (guessFactor >= 0) ? WallSmoothing.ORIENTATION_RIGHT : WallSmoothing.ORIENTATION_LEFT;

		double maxTurning, moveAngle, moveDir;
		int counter = 0;
		boolean intercepted = false;

		// Υπολογισμός της Μέγιστης Γωνίας Διαφυγής (Maximum Escape Angle)
		double maxEscapeAngle = MaxEscapeAngle.getMaxEscapeAngle(Rules.MAX_VELOCITY, surfWave.getWaveSpeed());

		// 2. Υπολογισμός της Αρχικής Επιθυμητής Γωνίας (Target Angle)
		// Αυτή είναι η απόλυτη γωνία που αντιστοιχεί στο GuessFactor.
		double targetAngle = surfWave.getWaveStartPoint().getAngleTo(predictedPosition)
				+ (guessFactor * maxEscapeAngle);

		// --- 3. Ο Βρόχος Προσομοίωσης (Simulation Loop) ---
		do {
			// Η επιθυμητή γωνία κίνησης τώρα είναι η TargetAngle,
			// προσαρμοσμένη για wall smoothing.
			moveAngle = WallSmoothing.run(_movingArea, waveSurferProps.getWallMargin(), _mineRobot, targetAngle,
					direction) - predictedHeading;

			// --- Λογική Στροφής και Ταχύτητας (Ίδια με την αρχική predictPosition) ---

			moveDir = 1;

			if (Math.cos(moveAngle) < 0) {
				moveAngle += Math.PI;
				moveDir = -1;
			}
			moveAngle = Utils.normalRelativeAngle(moveAngle);

			// Περιορισμός στροφής
			maxTurning = Math.PI / 720d * (40d - 3d * Math.abs(predictedVelocity));
			predictedHeading = Utils.normalRelativeAngle(predictedHeading + limit(-maxTurning, moveAngle, maxTurning));

			// Προσαρμογή ταχύτητας
			predictedVelocity += (predictedVelocity * moveDir < 0 ? 2 * moveDir : moveDir);
			predictedVelocity = limit(-8, predictedVelocity, 8);

			// Υπολογισμός Νέας Θέσης
			predictedPosition = predictedPosition.project(predictedVelocity, predictedHeading);

			counter++;

			// --- 4. Επανα-υπολογισμός Target Angle (Προαιρετικό αλλά Συνιστώμενο) ---
			// Κάθε φορά που το ρομπότ κινείται, αλλάζει η γωνία του προς την πηγή βολής,
			// οπότε η Target Angle πρέπει να ενημερωθεί για να προσπαθεί το ρομπότ να
			// φτάσει το GF.
			targetAngle = surfWave.getWaveStartPoint().getAngleTo(predictedPosition) + (guessFactor * maxEscapeAngle);

			// Έλεγχος Αναχαίτισης (Ίδιος με την αρχική μέθοδο)
			if (predictedPosition.distance(surfWave.getWaveStartPoint()) < surfWave.getDistanceTravelled()
					+ (counter * surfWave.getWaveSpeed()) + surfWave.getWaveSpeed()) {

				intercepted = true;
			}

		} while (!intercepted && counter < 500);

		return predictedPosition;
	}

	private double[] getFactors(WaveSurferEnemyInfo info, double distance, double targetVelocity) {
		int distanceIndex = getIndex(distance, waveSurferProps.getWaveSurferMaxDistance(),
				waveSurferProps.getWaveSurferDistanceBins());
		int velocityIndex = getIndex(targetVelocity, Rules.MAX_VELOCITY, waveSurferProps.getWaveSurferVeloctyBins());

		return info.getFactor(distanceIndex, velocityIndex);
	}

	/**
	 * Επιστρέφει το δείκτη που ανήκει ο αριθμός.
	 * 
	 * @param value    Ο αριθμός που μας νοιάζει.
	 * @param maxValue Ο μέγιστος αριθμός που μπορεί να πάρει.
	 * @param bins     Σε πόσα διαφορετικά εύρη τιμών μπορεί να χωριστεί.
	 * @return
	 */
	private int getIndex(double value, double maxValue, int bins) {
		double index = value * bins / maxValue;
		return (int) Math.floor(limit(1, index, bins) - 1);
	}

	private IWave findClosestWave() {
		return findWave(_mineRobot);

	} // end of findClosestWave

	private IWave findWave(FieldPoint hitBulletLocation) {
		/* Βρίσκει την επίθεση που θα χτυπήσει πρώτη. */

		final double[] minDistance = { Double.MAX_VALUE };
		final IWave[] closestWave = { null };
		waveList.forEach(tempWave -> {
			double distance = tempWave.getWaveStartPoint().distance(hitBulletLocation)
					- tempWave.getDistanceTravelled();

			if (distance > tempWave.getWaveSpeed() && distance < minDistance[0]) {
				closestWave[0] = tempWave;
				minDistance[0] = distance;
			}

		});
		return closestWave[0];
	}

	@Override
	public void onNewTurnEvent(StatusEvent event) {

		waveList.forEach(wave -> wave.onNewTurn());

		// Αφαιρεί τα κύματα επιθέσεων που έχουν περάσει το robot μας.
		ArrayList<IWave> waveForDelete = new ArrayList<IWave>();
		this.waveList.forEach(wave -> {
			double distancefromStartPointToMineRobot = wave.getWaveStartPoint().distance(_mineRobot);
			// Αν η απόσταση που έχει διανύσει το κύμα είναι μεγαλύτερη από την απόσταση από
			// την αρχή του κύματος έως το robot μας τότε διαγράφεται.
			if (wave.getDistanceTravelled() > (distancefromStartPointToMineRobot + 50)) {
				waveForDelete.add(wave);
			}
		});
		if (!waveForDelete.isEmpty()) {
			FieldPoint whereIsTheTargetWhenTheWaveHit = (FieldPoint) _mineRobot.clone();
			waveForDelete.forEach(wave -> {
				WaveSurfer.this.learnForWave(wave, whereIsTheTargetWhenTheWaveHit, false);
			});
			waveList.removeAll(waveForDelete);
		}
		return;
	} // end of onNewTurnEvent(StatusEvent)

	/**
	 * Χρησιμοποιώντας το wave που μόλις πέρασε, καταγράφει πληροφορίες για την
	 * εξέλιξη του robot.
	 * 
	 * @param wave
	 * @param whereIsTheTargetWhenTheWaveHit
	 */
	private void learnForWave(IWave wave, FieldPoint whereIsTheTargetWhenTheWaveHit, boolean isHitFromBullet) {
		double directAngle = wave.getDirectAngle();
		double shootingAngle = wave.getWaveStartPoint().getAngleTo(whereIsTheTargetWhenTheWaveHit);
		double offsetAngle = shootingAngle - directAngle;
		double factor = Utils.normalRelativeAngle(offsetAngle)
				/ wave.getMineRobotPointAtShooting().getMaxEscapeAngle(wave.getWaveSpeed());
		// factor *=
		// wave.getMineRobotPointAtShooting().getLateralDirection(wave.getShooter());
		double weight = 1;
		if (isHitFromBullet == false) {
			return;
		}

		// Υπολογίζει το βάρος της εκπαίδευσης.
		if (isHitFromBullet) {
			// Σημαίνει πως ο αντιπάλος μας πέτυχε. Άρα αυτή γωνία είναι αυξημένου κινδύνου.
			weight = waveSurferProps.getWaveSurferHitAttackReward();
		} else {
			// Σημαίνει πως ο αντιπάλος δε μας πέτυχε. Άρα αυτή γωνία φαίνεται να είναι μια
			// ασφαλής γωνία.
			weight = waveSurferProps.getWaveSurferNoHitAttackReward();
		}
		// Υπολογίζει τους δείκτες για το segmentation.
		int distanceIndex = getIndex(wave.getWaveStartPoint().distance(wave.getMineRobotPointAtShooting()),
				waveSurferProps.getWaveSurferMaxDistance(), waveSurferProps.getWaveSurferDistanceBins());

		int velocityIndex = getIndex(wave.getMineRobotPointAtShooting().velocity, Rules.MAX_VELOCITY,
				waveSurferProps.getWaveSurferVeloctyBins());

		int factorIndex = (int) limit(0, factor * ((waveSurferProps.getWaveSurferBins() - 1) / 2)
				+ ((waveSurferProps.getWaveSurferBins() - 1) / 2), waveSurferProps.getWaveSurferBins() - 1);
		// Ανακτά τις πληροφορίες του αντιπάλου. Αν δεν υπάρχουν, δημιουργεί νέες.
		WaveSurferEnemyInfo info = enemies.get(wave.getShooterName());
		if (info == null) {
			// Αν δεν υπάρχει ο αντίπαλος, τότε τον εισάγει και επιστρέφει τις
			// πληροφορίες.
			// Προστασία σε περίπτωση που δεν έχει εισαχθεί ο στόχος με την
			// insertEnemy
			insertEnemy(wave.getShooterName());
			info = enemies.get(wave.getShooterName());
		}
		long rollingAverageCounter = info.getRollingAverageCounter();
		for (int velocityCount = 0; velocityCount < waveSurferProps.getWaveSurferVeloctyBins(); velocityCount++) {
			double velocityField = (Math.pow(velocityIndex - velocityCount, 2));
			for (int distanceCount = 0; distanceCount < waveSurferProps.getWaveSurferDistanceBins(); distanceCount++) {
				double distanceField = Math.pow(distanceIndex - distanceCount, 2);
				for (int offsetBin = 0; offsetBin < waveSurferProps.getWaveSurferBins(); offsetBin++) {
					double factorField = Math.pow(factorIndex - offsetBin, 2);
					double valueNow = info.getFactor(distanceIndex, velocityCount)[offsetBin];
					double newValue = 1 / (factorField + distanceField + velocityField + 1);
					double value = rollingAvg(newValue, valueNow, rollingAverageCounter, weight);
					info.getFactor(distanceCount, velocityCount)[offsetBin] = value;

				}
			}
		}
		if (rollingAverageCounter < waveSurferProps.getWaveSurferRollingAverageLimit()) {
			info.increaseRollingAverageCounter();
		}

	} // end of learnForWave

	private void insertEnemy(String enemyName) {
		WaveSurferEnemyInfo waveSurferEnemyInfo = new WaveSurferEnemyInfo(waveSurferProps);

		enemies.put(enemyName, waveSurferEnemyInfo);
	}

	@Override
	public void onRoundEnded(RoundEndedEvent event) {
		waveList.clear();
	}

	@Override
	public void onNewEnemyAttack(IEnemyAttack newAttack) {
		if (enemies.containsKey(newAttack.getEnemyName()) == false) {
			insertEnemy(newAttack.getEnemyName());
		}
		IWave wave = new Wave(newAttack);
		waveList.add(wave);

	} // end of onNewEnemyAttack

	@Override
	public void onPaint(Graphics2D paint) {
		super.onPaint(paint);

		// 1. Σχεδίαση όλων των ενεργών κυμάτων (όπως ήταν πριν)
		// waveList.forEach(wave -> wave.onPaint(paint));

//		// 2. Εντοπισμός του κύματος που ελέγχεται (το πλησιέστερο)
//		IWave currentWave = findClosestWave();
//
//		// 3. Σχεδίαση των Factors (Bins) αν υπάρχει κύμα
//		if (currentWave == null)
//			return;
		for (IWave currentWave : waveList) {
			// --- Ανάκτηση Δεδομένων Κινδύνου ---
			WaveSurferEnemyInfo info = enemies.get(currentWave.getShooterName());
			if (info == null) {
				// Δεν υπάρχουν δεδομένα εκμάθησης για αυτόν τον αντίπαλο.
				return;
			}

			// Υπολογισμός των factors (κινδύνων) με την ίδια λογική της getMovingInfo
			double distanceToShooter = currentWave.getShooter().distance(currentWave.getMineRobotPointAtShooting());
			double targetVelocity = currentWave.getMineRobotPointAtShooting().velocity;
			double[] factors = getFactors(info, distanceToShooter, targetVelocity);

			// --- Υπολογισμοί για τη Σχεδίαση ---

			FieldPoint waveOrigin = currentWave.getWaveStartPoint();
			double maxEscapeAngle = MaxEscapeAngle.getMaxEscapeAngle(Rules.MAX_VELOCITY, currentWave.getWaveSpeed());

			// Η ακτίνα του κύματος είναι η απόσταση που έχει διανύσει
			int radius = (int) currentWave.getDistanceTravelled();

			// Η γωνία εκκίνησης είναι η ευθεία γωνία (προς το robot μας τη στιγμή της
			// βολής)
			double directAngle = currentWave.getDirectAngle();

			// Υπολογισμός του μεγέθους κάθε bin σε μοίρες
			// Το συνολικό εύρος είναι 2 * maxEscapeAngle (από -GF_max έως +GF_max)
			double totalAngleRange = 2 * maxEscapeAngle;
			double anglePerBin = totalAngleRange / factors.length;

			// --- Σχεδίαση των Bins ---

			// Η αρχή του GF (GF = -1.0) σε απόλυτα ακτίνια
			double startAngleRad = directAngle - maxEscapeAngle;

			// Βρίσκουμε το μέγιστο κίνδυνο για κανονικοποίηση (Normalization)
			double maxFactorValue = 0;
			for (double f : factors) {
				if (f > maxFactorValue)
					maxFactorValue = f;
			}

			for (int i = 0; i < factors.length; i++) {
				double currentFactor = factors[i];

				// Κανονικοποίηση του κινδύνου για χρωματική κλίμακα [0.0, 1.0]
				double normalizedDanger = (maxFactorValue > 0) ? currentFactor / maxFactorValue : 0;

				// Μετατροπή της γωνίας εκκίνησης σε μοίρες (για τη μέθοδο drawArc)
				double currentArcStartAngleDeg = Math.toDegrees(startAngleRad + (i * anglePerBin));
				double arcSizeDeg = Math.toDegrees(anglePerBin);

				// 4. Επιλογή Χρώματος με βάση τον Κίνδυνο
				// Από Πράσινο (χαμηλός κίνδυνος) σε Κόκκινο (υψηλός κίνδυνος)
				int red = (int) (normalizedDanger * 255);
				int green = (int) ((1 - normalizedDanger) * 255);
				int alphaChannel = (int) (100 + normalizedDanger * (255 - 100));
				paint.setColor(new java.awt.Color(red, green, 0, alphaChannel)); // Χρησιμοποιούμε 150 για διαφάνεια
																					// (Alpha)

				// 5. Σχεδίαση του Τόξου
				// Οι συντεταγμένες drawArc είναι: x, y (άνω αριστερά γωνία του ορθογωνίου που
				// περιγράφει το τόξο),
				// width, height (διάμετροι), startAngle (μοίρες), arcAngle (μοίρες)
				paint.drawArc((int) waveOrigin.x - radius, (int) waveOrigin.y - radius, 2 * radius, 2 * radius,
						(int) currentArcStartAngleDeg, (int) arcSizeDeg + 1 // +1 για να μην υπάρχουν κενά
				);
			}
		}
		// Δείχνει την κατεύθυνση που επιλέχθηκε.
		paint.setColor(Color.green);
		FieldPoint tempPoint = _mineRobot.project(40, paintAngle);

		paint.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) tempPoint.x, (int) tempPoint.y);

		paint.fillOval((int) paintPredictPoint.x - 5, (int) paintPredictPoint.y - 5, 10, 10);
	} // end of onPaint(Graphics2D)

	@Override
	public void onHitByBullet() {
		IWave wave = findClosestWave();
		if (wave == null) {
			// System.out.println("No wave found");
			return;
		}
		this.waveList.remove(wave);
		learnForWave(wave, _mineRobot, true);
	} // end of onHitByBullet

	@Override
	public void onBulletHitBullet(FieldPoint hitBulletLocation) {
		IWave wave = findWave(hitBulletLocation);
		if (wave == null) {
			// System.out.println("No wave found");
			return;
		}
		this.waveList.remove(wave);
		learnForWave(wave, hitBulletLocation, true);

	}

} // end of class WaveSurfer
