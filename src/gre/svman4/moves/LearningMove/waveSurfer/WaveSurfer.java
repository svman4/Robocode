package gre.svman4.moves.LearningMove.waveSurfer;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.util.ArrayList;
import java.util.HashMap;

import gre.svman4.attack.IEnemyAttack;
import gre.svman4.attack.IEnemyAttackListener;
import gre.svman4.leonidas.OnHitByBulletListener;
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

/**
 * Υλοποιεί την προηγμένη στρατηγική κίνησης "Wave Surfing".
 * <p>
 * Η κεντρική ιδέα είναι να αντιμετωπίζονται οι εχθρικές σφαίρες ως "κύματα" που
 * επεκτείνονται από το σημείο βολής. Το robot παρακολουθεί αυτά τα κύματα και
 * προσπαθεί να κινηθεί σε σημεία (που αντιστοιχούν σε "Guess Factors") όπου,
 * σύμφωνα με τα στατιστικά που έχει συλλέξει, είναι λιγότερο πιθανό να το
 * χτυπήσει η σφαίρα.
 * </p>
 * <p>
 * Για κάθε εχθρικό κύμα, το robot αξιολογεί έναν αριθμό πιθανών κατευθύνσεων
 * κίνησης. Για κάθε κατεύθυνση, προσομοιώνει τη μελλοντική του θέση τη στιγμή
 * της "συνάντησης" με το κύμα. Στη συνέχεια, αξιολογεί τον "κίνδυνο" αυτής της
 * θέσης με βάση τα αποθηκευμένα στατιστικά και επιλέγει να κινηθεί προς την
 * κατεύθυνση με τον μικρότερο κίνδυνο.
 * </p>
 * <p>
 * Η εκμάθηση γίνεται όταν μια σφαίρα χτυπά το robot. Το σημείο πρόσκρουσης
 * χρησιμοποιείται για να ενημερωθούν τα στατιστικά, αυξάνοντας τον "κίνδυνο"
 * για το συγκεκριμένο "Guess Factor" υπό τις συγκεκριμένες συνθήκες (απόσταση,
 * ταχύτητα κ.λπ.).
 * </p>
 */
public class WaveSurfer extends Move implements IEnemyAttackListener, OnHitByBulletListener {

	/**
	 * Αποθηκεύει τα στατιστικά δεδομένα κίνησης (surfing stats) για κάθε εχθρό
	 * ξεχωριστά. Το κλειδί είναι το όνομα του εχθρού και η τιμή ένα αντικείμενο
	 * WaveSurferEnemyInfo.
	 */
	private static final HashMap<String, WaveSurferEnemyInfo> enemies = new HashMap<String, WaveSurferEnemyInfo>();

	/** Το περιθώριο ασφαλείας από τους τοίχους. */
	private double wallMargin;

	/**
	 * Η λίστα με τα ενεργά εχθρικά "κύματα" (βολές) που ταξιδεύουν στο πεδίο της
	 * μάχης.
	 */
	private ArrayList<IWave> waveList = new ArrayList<IWave>();

	/** Αντικείμενο που παρέχει τις παραμέτρους διαμόρφωσης για το WaveSurfer. */
	private IWaveSurferInfo waveSurferProps;

	/** Μεταβλητή για την οπτικοποίηση της επιλεγμένης γωνίας κίνησης. */
	private double paintAngle;
	/**
	 * Το σημείο που θέλουμε στρατηγικά να κατευθυνθεί το robot Μας.
	 */
	private FieldPoint preferedPoint;

	/**
	 * Κατασκευαστής του WaveSurfer.
	 * 
	 * @param mineRobot Η κατάσταση του δικού μας robot.
	 * @param props     Οι παράμετροι διαμόρφωσης.
	 */
	public WaveSurfer(RobotState mineRobot, IWaveSurferInfo props) {
		super(mineRobot);
		wallMargin = props.getWallMargin();
		waveSurferProps = props;
	} // end of constructor(RobotState)

	@Override
	public String getName() {
		return "Wave surfer";
	} // end of getName()

	/**
	 * Η κύρια μέθοδος που αποφασίζει την κίνηση του robot.
	 * 
	 * @return Ένα αντικείμενο MovingOrder με τις εντολές κίνησης.
	 */
	@Override
	public MovingOrder getMovingInfo() {
		// Βρίσκει το πιο κοντινό (πιο επικίνδυνο) κύμα που κατευθύνεται προς το robot.
		IWave wave = findClosestWave();
		MovingOrder order = new MovingOrder();
		if (wave == null) {
			// Αν δεν υπάρχει ενεργό κύμα.
			order.movingAngle =  WallSmoothing.run(_movingArea, wallMargin, _mineRobot,
					order.movingAngle, WallSmoothing.ORIENTATION_LEFT);
			order.speed = 8;
			order.distance = 50;
			return order;
		}

		// Ανακτά τα στατιστικά για τον εχθρό που εκτόξευσε το κύμα.
		WaveSurferEnemyInfo info = enemies.get(wave.getShooterName());

		if (info == null) {
			// Αν δεν υπάρχουν στατιστικά, κινείται απλά ευθεία με αποφυγή τοίχων.
			order.speed = 0;
			order.movingAngle = WallSmoothing.run(_movingArea, wallMargin, _mineRobot, order.movingAngle,
					WallSmoothing.ORIENTATION_LEFT);
			return order;
		}

		double minDanger = Double.MAX_VALUE;
		double targetAngle = _mineRobot.heading;
		double startAngle=wave.getMineRobotPointAtShooting().getAngleTo(_mineRobot)+Math.PI/2;
		// Ελέγχει έναν αριθμό από πιθανές γωνίες κίνησης γύρω από το robot.
		for (int angleIndex = 0; angleIndex < waveSurferProps.getNumberOfAngleForPrediction(); angleIndex++) {

			// Υπολογίζει μια υποψήφια γωνία κίνησης.
			double testAngle =startAngle+ angleIndex * (2 * Math.PI / waveSurferProps.getNumberOfAngleForPrediction());
			// Προσομοιώνει τη θέση του robot αν προσπαθούσε να κινηθεί προς αυτή τη γωνία.
			FieldPoint testPoint = predictPositionForAngle(wave, testAngle);
			// Αξιολογεί τον κίνδυνο σε εκείνη τη μελλοντική θέση.
			double testDanger = checkDanger(wave, testPoint, info);
			
			if(preferedPoint!=null ) {
				double currentDistance=_mineRobot.distance(preferedPoint);
				double futureDistance=testPoint.distance(preferedPoint);
				testDanger-=(currentDistance-futureDistance)*waveSurferProps.getDistanceDangerFactor();
			}
			
			// Αν βρεθεί μια κατεύθυνση με μικρότερο κίνδυνο, την αποθηκεύει.
			if (testDanger < minDanger) {
				minDanger = testDanger;
				// Εφαρμόζει και αποφυγή τοίχων στην καλύτερη γωνία που βρέθηκε.
				targetAngle = WallSmoothing.run(_movingArea, wallMargin, _mineRobot, testAngle,
						WallSmoothing.ORIENTATION_LEFT);
			}
		}

		// Ορίζει την κίνηση προς την ασφαλέστερη κατεύθυνση με μέγιστη ταχύτητα.
		order.movingAngle = targetAngle;
		order.speed = Rules.MAX_VELOCITY;

		paintAngle = order.movingAngle; // Αποθήκευση για οπτικοποίηση
		return order;
	} // end of getMovingInfo()

	/**
	 * Αξιολογεί τον κίνδυνο για μια δεδομένη μελλοντική θέση, με βάση τα
	 * στατιστικά.
	 * 
	 * @param wave      Το κύμα που αποφεύγουμε.
	 * @param testPoint Η υποθετική μελλοντική θέση του robot.
	 * @param info      Τα στατιστικά του εχθρού.
	 * @return Μια τιμή που αναπαριστά τον κίνδυνο.
	 */
	private double checkDanger(IWave wave, FieldPoint testPoint, WaveSurferEnemyInfo info) {
		// Υπολογίζει το Guess Factor για την υποθετική θέση.
		double factor = wave.getFactor(testPoint);

		// Μετατρέπει το factor (-1 έως 1) σε δείκτη πίνακα (bin index).
		int factorIndex = (int) limit(0, factor * ((waveSurferProps.getWaveSurferBins() - 1) / 2)
				+ ((waveSurferProps.getWaveSurferBins() - 1) / 2), waveSurferProps.getWaveSurferBins() - 1);

		// Ανακτά τον πίνακα στατιστικών για την τρέχουσα κατάσταση (τμηματοποίηση).
		double[] factors = getFactors(info, wave.getWaveStartPoint().distance(wave.getMineRobotPointAtShooting()),
				wave.getMineRobotPointAtShooting().velocity);

		// Ο κίνδυνος είναι η τιμή που είναι αποθηκευμένη στο αντίστοιχο bin.
		return factors[factorIndex];
	}

	/**
	 * Προσομοιώνει τη μελλοντική θέση του robot, υποθέτοντας ότι προσπαθεί να
	 * κινηθεί προς μια συγκεκριμένη απόλυτη γωνία.
	 * 
	 * @param surfWave Το κύμα που προσπαθούμε να αποφύγουμε.
	 * @param angle    Η απόλυτη γωνία (σε rad) προς την οποία θέλουμε να κινηθούμε.
	 * @return Το σημείο (FieldPoint) όπου προβλέπεται ότι το robot θα συναντήσει το
	 *         κύμα.
	 */
	private FieldPoint predictPositionForAngle(IWave surfWave, double angle) {

		// Αρχικοποίηση της προσομοίωσης με την τρέχουσα κατάσταση του robot.
		FieldPoint predictedPosition = (FieldPoint) _mineRobot.clone();
		double predictedVelocity = _mineRobot.velocity;
		double predictedHeading = _mineRobot.heading;

		// Καθορισμός της κατεύθυνσης για το Wall Smoothing.
		double relativeAngleToTarget = Utils.normalRelativeAngle(angle - predictedHeading);
		int direction = (relativeAngleToTarget >= 0) ? WallSmoothing.ORIENTATION_LEFT : WallSmoothing.ORIENTATION_RIGHT;

		double maxTurning, moveAngle, moveDir;
		int counter = 0;
		boolean intercepted = false;

		double targetAngle = angle;

		// Βρόχος προσομοίωσης: εκτελείται μέχρι το κύμα να "χτυπήσει" την προσομοιωμένη
		// θέση.
		do {
			// Εφαρμογή αποφυγής τοίχων στην επιθυμητή γωνία.
			double desiredAngleAfterSmoothing = WallSmoothing.run(_movingArea, waveSurferProps.getWallMargin(),
					_mineRobot, targetAngle, direction);

			moveAngle = desiredAngleAfterSmoothing - predictedHeading;

			// Λογική κίνησης και στροφής σύμφωνα με τους κανόνες του Robocode.
			moveDir = 1;
			if (Math.cos(moveAngle) < 0) {
				moveAngle += Math.PI;
				moveDir = -1;
			}
			moveAngle = Utils.normalRelativeAngle(moveAngle);

			// Περιορισμός στροφής.
			maxTurning = Math.PI / 720d * (40d - 3d * Math.abs(predictedVelocity));
			predictedHeading = Utils.normalRelativeAngle(predictedHeading + limit(-maxTurning, moveAngle, maxTurning));

			// Προσαρμογή ταχύτητας.
			predictedVelocity += (predictedVelocity * moveDir < 0 ? 2 * moveDir : moveDir);
			predictedVelocity = limit(-8, predictedVelocity, 8);

			// Υπολογισμός νέας θέσης.
			predictedPosition = predictedPosition.project(predictedVelocity, predictedHeading);

			counter++;

			// Έλεγχos αν το κύμα έχει φτάσει την προσομοιωμένη θέση.
			if (predictedPosition.distance(surfWave.getWaveStartPoint()) < surfWave.getDistanceTravelled()
					+ (counter * surfWave.getWaveSpeed()) + surfWave.getWaveSpeed()) {

				intercepted = true;
			}

		} while (!intercepted && counter < 500); // Όριο ασφαλείας για τον βρόχο

		return predictedPosition;
	}

	/**
	 * Επιλέγει τον κατάλληλο μονοδιάστατο πίνακα στατιστικών (bins) από τον
	 * πολυδιάστατο πίνακα, με βάση την τρέχουσα απόσταση και ταχύτητα
	 * (τμηματοποίηση).
	 */
	private double[] getFactors(WaveSurferEnemyInfo info, double distance, double targetVelocity) {
		int distanceIndex = getIndex(distance, waveSurferProps.getWaveSurferMaxDistance(),
				waveSurferProps.getWaveSurferDistanceBins());
		int velocityIndex = getIndex(targetVelocity, Rules.MAX_VELOCITY, waveSurferProps.getWaveSurferVeloctyBins());

		return info.getFactor(distanceIndex, velocityIndex);
	}

	/**
	 * Μετατρέπει μια συνεχόμενη τιμή σε έναν ακέραιο δείκτη πίνακα.
	 */
	private int getIndex(double value, double maxValue, int bins) {
		double index = value * bins / maxValue;
		return (int) Math.floor(limit(1, index, bins) - 1);
	}

	/**
	 * Βρίσκει το πιο κοντινό (και άρα πιο άμεσα επικίνδυνο) κύμα στο robot.
	 */
	private IWave findClosestWave() {
		return findWave(_mineRobot);

	} // end of findClosestWave

	/**
	 * Βρίσκει το κύμα που είναι πιο κοντά σε ένα δεδομένο σημείο.
	 */
	private IWave findWave(FieldPoint hitBulletLocation) {
		final double[] minDistance = { Double.MAX_VALUE };
		final IWave[] closestWave = { null };
		waveList.forEach(tempWave -> {
			// Υπολογίζει πόσο απέχει το μέτωπο του κύματος από το σημείο.
			double distance = tempWave.getWaveStartPoint().distance(hitBulletLocation)
					- tempWave.getDistanceTravelled();

			// Επιλέγει το κύμα που είναι μπροστά από το robot και πιο κοντά σε αυτό.
			if (distance > tempWave.getWaveSpeed() && distance < minDistance[0]) {
				closestWave[0] = tempWave;
				minDistance[0] = distance;
			}

		});
		return closestWave[0];
	}

	/**
	 * Καλείται σε κάθε γύρο για να ενημερώσει την κατάσταση των κυμάτων.
	 */
	@Override
	public void onNewTurnEvent(StatusEvent event) {

		// Ενημερώνει τη θέση (ακτίνα) κάθε ενεργού κύματος.
		waveList.forEach(wave -> wave.onNewTurn());

		// Εντοπίζει τα κύματα που έχουν ήδη προσπεράσει το robot.
		ArrayList<IWave> waveForDelete = new ArrayList<IWave>();
		this.waveList.forEach(wave -> {
			double distancefromStartPointToMineRobot = wave.getWaveStartPoint().distance(_mineRobot);
			if (wave.getDistanceTravelled() > (distancefromStartPointToMineRobot + 50)) {
				waveForDelete.add(wave);
			}
		});
		// Αφαιρεί τα παλιά κύματα από τη λίστα.
		if (!waveForDelete.isEmpty()) {
			// Σημείωση: Η εκμάθηση από κύματα που απλά μας προσπερνούν είναι
			// απενεργοποιημένη
			// στην τρέχουσα υλοποίηση (βλ. learnForWave).
			FieldPoint whereIsTheTargetWhenTheWaveHit = (FieldPoint) _mineRobot.clone();
			waveForDelete.forEach(wave -> {
				WaveSurfer.this.learnForWave(wave, whereIsTheTargetWhenTheWaveHit, false);
			});
			waveList.removeAll(waveForDelete);
		}
		return;
	} // end of onNewTurnEvent(StatusEvent)

	/**
	 * Η μέθοδος εκμάθησης. Ενημερώνει τα στατιστικά με βάση το αποτέλεσμα ενός
	 * κύματος.
	 * 
	 * @param wave                           Το κύμα από το οποίο μαθαίνουμε.
	 * @param whereIsTheTargetWhenTheWaveHit Η θέση του robot όταν το κύμα το
	 *                                       έφτασε.
	 * @param isHitFromBullet                True αν το κύμα ήταν επιτυχής βολή,
	 *                                       False διαφορετικά.
	 */
	private void learnForWave(IWave wave, FieldPoint whereIsTheTargetWhenTheWaveHit, boolean isHitFromBullet) {
		// Στην τρέχουσα έκδοση, η εκμάθηση είναι απενεργοποιημένη για τις περιπτώσεις
		// που η σφαίρα απλώς μας προσπερνά. Μόνο τα χτυπήματα καταγράφονται.
		if (isHitFromBullet == false) {
			return;
		}

		// Υπολογίζει το Guess Factor όπου βρέθηκε το robot.
		double factor = wave.getFactor(whereIsTheTargetWhenTheWaveHit);

		// Καθορίζει το "βάρος" της εκμάθησης. Τα χτυπήματα έχουν θετικό βάρος (αυξάνουν
		// τον κίνδυνο).
		double weight = waveSurferProps.getWaveSurferHitAttackReward();

		// Υπολογίζει τους δείκτες τμηματοποίησης (απόσταση, ταχύτητα).
		int distanceIndex = getIndex(wave.getWaveStartPoint().distance(wave.getMineRobotPointAtShooting()),
				waveSurferProps.getWaveSurferMaxDistance(), waveSurferProps.getWaveSurferDistanceBins());

		int velocityIndex = getIndex(wave.getMineRobotPointAtShooting().velocity, Rules.MAX_VELOCITY,
				waveSurferProps.getWaveSurferVeloctyBins());

		int factorIndex = (int) limit(0, factor * ((waveSurferProps.getWaveSurferBins() - 1) / 2)
				+ ((waveSurferProps.getWaveSurferBins() - 1) / 2), waveSurferProps.getWaveSurferBins() - 1);

		WaveSurferEnemyInfo info = enemies.get(wave.getShooterName());

		// Εφαρμόζει "bin smoothing" και "rolling average" για να ενημερώσει τα
		// στατιστικά.
		long rollingAverageCounter = info.getRollingAverageCounter();
		for (int velocityCount = 0; velocityCount < waveSurferProps.getWaveSurferVeloctyBins(); velocityCount++) {
			double velocityField = (Math.pow(velocityIndex - velocityCount, 2));
			for (int distanceCount = 0; distanceCount < waveSurferProps.getWaveSurferDistanceBins(); distanceCount++) {
				double distanceField = Math.pow(distanceIndex - distanceCount, 2);
				for (int offsetBin = 0; offsetBin < waveSurferProps.getWaveSurferBins(); offsetBin++) {
					double factorField = Math.pow(factorIndex - offsetBin, 2);
					double valueNow = info.getFactor(distanceIndex, velocityCount)[offsetBin];
					double newValue = 1 / (factorField + distanceField + velocityField + 1);
					double value = rollingAvg(valueNow, newValue, rollingAverageCounter, weight);
					info.getFactor(distanceCount, velocityCount)[offsetBin] = value;

				}
			}
		}
		if (rollingAverageCounter < waveSurferProps.getWaveSurferRollingAverageLimit()) {
			info.increaseRollingAverageCounter();
		}

	} // end of learnForWave

	/**
	 * Δημιουργεί μια νέα εγγραφή στατιστικών για έναν νέο εχθρό.
	 */
	private void insertEnemy(String enemyName) {
		WaveSurferEnemyInfo waveSurferEnemyInfo = new WaveSurferEnemyInfo(waveSurferProps);
		enemies.put(enemyName, waveSurferEnemyInfo);
	}

	@Override
	public void onRoundEnded(RoundEndedEvent event) {
		waveList.clear(); // Καθαρίζει τα κύματα στο τέλος του γύρου.
	}

	/**
	 * Καλείται όταν ανιχνεύεται μια νέα εχθρική βολή.
	 */
	@Override
	public void onNewEnemyAttack(IEnemyAttack newAttack) {
		if (enemies.containsKey(newAttack.getEnemyName()) == false) {
			insertEnemy(newAttack.getEnemyName());
		}
		// Δημιουργεί ένα νέο αντικείμενο Wave και το προσθέτει στη λίστα.
		IWave wave = new Wave(newAttack);
		waveList.add(wave);

	} // end of onNewEnemyAttack

	/**
	 * Μέθοδος για την οπτικοποίηση των δεδομένων του WaveSurfer (debugging).
	 */
	@Override
	public void onPaint(Graphics2D paint) {
		super.onPaint(paint);
		Stroke defaultStroke = paint.getStroke();
		// Σχεδιάζει όλα τα ενεργά κύματα.
		waveList.forEach(wave -> wave.onPaint(paint));

		// Για κάθε κύμα, σχεδιάζει τα "bins" κινδύνου ως χρωματιστά τόξα.
		for (IWave currentWave : waveList) {
			WaveSurferEnemyInfo info = enemies.get(currentWave.getShooterName());
			if (info == null) {
				continue; // Παράλειψη αν δεν υπάρχουν δεδομένα.
			}

			double[] factors = getFactors(info,
					currentWave.getShooter().distance(currentWave.getMineRobotPointAtShooting()),
					currentWave.getMineRobotPointAtShooting().velocity);

			FieldPoint waveOrigin = currentWave.getWaveStartPoint();
			double maxEscapeAngle = MaxEscapeAngle.getMaxEscapeAngle(Rules.MAX_VELOCITY, currentWave.getWaveSpeed());
			int radius = (int) currentWave.getDistanceTravelled();
			double directAngle = currentWave.getDirectAngle();

			// Βρίσκει τη μέγιστη τιμή κινδύνου για να κανονικοποιήσει τα χρώματα.
			double maxFactorValue = 0;
			for (double f : factors) {
				if (f > maxFactorValue)
					maxFactorValue = f;
			}

			for (int i = 0; i < factors.length; i++) {
				double currentFactor = factors[i];
				double normalizedDanger = (maxFactorValue > 0) ? currentFactor / maxFactorValue : 0;

				// Το χρώμα του τόξου εξαρτάται από τον κίνδυνο (Πράσινο=Ασφαλές,
				// Κόκκινο=Επικίνδυνο).
				int red = (int) (normalizedDanger * 255);
				int green = (int) ((1 - normalizedDanger) * 255);
				int alphaChannel = (int) (50 + normalizedDanger * (255 - 50));
				float stroke = (float) (normalizedDanger * 5);
				paint.setColor(new java.awt.Color(red, green, 0, alphaChannel));
				paint.setStroke(new BasicStroke(stroke));

				// Σχεδίαση του τόξου που αντιστοιχεί στο bin.
				double anglePerBin = (2 * maxEscapeAngle) / factors.length;
				double startAngleRad = directAngle - maxEscapeAngle;
				double currentArcStartAngleDeg = Math.toDegrees(startAngleRad + (i * anglePerBin));
				double arcSizeDeg = Math.toDegrees(anglePerBin);
				paint.drawArc((int) waveOrigin.x - radius, (int) waveOrigin.y - radius, 2 * radius, 2 * radius,
						(int) currentArcStartAngleDeg, (int) arcSizeDeg + 1);
			}
		}
		
		paint.setStroke(defaultStroke);

		// Σχεδιάζει μια πράσινη γραμμή που δείχνει την τελικά επιλεγμένη κατεύθυνση
		// κίνησης.
		paint.setColor(Color.green);
		FieldPoint tempPoint = _mineRobot.project(40, paintAngle);
		paint.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) tempPoint.x, (int) tempPoint.y);
	} // end of onPaint(Graphics2D)

	/**
	 * Καλείται όταν το robot χτυπηθεί από σφαίρα.
	 */
	@Override
	public void onHitByBullet() {
		IWave wave = findClosestWave();
		if (wave == null) {
			return;
		}
		// Μαθαίνει από το χτύπημα και αφαιρεί το κύμα.
		learnForWave(wave, _mineRobot, true);
		this.waveList.remove(wave);
	} // end of onHitByBullet

	/**
	 * Καλείται όταν μια σφαίρα του robot μας συγκρουστεί με εχθρική σφαίρα.
	 */
	@Override
	public void onBulletHitBullet(FieldPoint hitBulletLocation) {
		IWave wave = findWave(hitBulletLocation);
		if (wave == null) {
			return;
		}
		// Αντιμετωπίζεται ως επιτυχές χτύπημα για σκοπούς εκμάθησης.
		learnForWave(wave, hitBulletLocation, true);
		this.waveList.remove(wave);
	}

	// --- Βοηθητικές Μέθοδοι ---
	// Η παρακάτω μέθοδος είναι μια εναλλακτική για την προσομοίωση, αλλά δεν
	// χρησιμοποιείται στην τρέχουσα υλοποίηση.
	@SuppressWarnings("unused")
	private FieldPoint predictPositionForBin(final IWave surfWave, final double guessFactor) {
		FieldPoint predictedPosition = (FieldPoint) _mineRobot.clone();
		double predictedVelocity = _mineRobot.velocity;
		double predictedHeading = _mineRobot.heading;
		int direction = (guessFactor >= 0) ? WallSmoothing.ORIENTATION_RIGHT : WallSmoothing.ORIENTATION_LEFT;
		double maxTurning, moveAngle, moveDir;
		int counter = 0;
		boolean intercepted = false;
		double maxEscapeAngle = MaxEscapeAngle.getMaxEscapeAngle(Rules.MAX_VELOCITY, surfWave.getWaveSpeed());
		double targetAngle = surfWave.getWaveStartPoint().getAngleTo(predictedPosition)
				+ (guessFactor * maxEscapeAngle);
		do {
			moveAngle = WallSmoothing.run(_movingArea, waveSurferProps.getWallMargin(), _mineRobot, targetAngle,
					direction) - predictedHeading;
			moveDir = 1;
			if (Math.cos(moveAngle) < 0) {
				moveAngle += Math.PI;
				moveDir = -1;
			}
			moveAngle = Utils.normalRelativeAngle(moveAngle);
			maxTurning = Math.PI / 720d * (40d - 3d * Math.abs(predictedVelocity));
			predictedHeading = Utils.normalRelativeAngle(predictedHeading + limit(-maxTurning, moveAngle, maxTurning));
			predictedVelocity += (predictedVelocity * moveDir < 0 ? 2 * moveDir : moveDir);
			predictedVelocity = limit(-8, predictedVelocity, 8);
			predictedPosition = predictedPosition.project(predictedVelocity, predictedHeading);
			counter++;
			targetAngle = surfWave.getWaveStartPoint().getAngleTo(predictedPosition) + (guessFactor * maxEscapeAngle);
			if (predictedPosition.distance(surfWave.getWaveStartPoint()) < surfWave.getDistanceTravelled()
					+ (counter * surfWave.getWaveSpeed()) + surfWave.getWaveSpeed()) {
				intercepted = true;
			}
		} while (!intercepted && counter < 500);
		return predictedPosition;
	}

	public void setPreferredPoint(FieldPoint targetPoint) {
			preferedPoint=targetPoint;
	} // end of setPreferredPoint
	
} // end of class WaveSurfer
