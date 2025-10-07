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
 * Υλοποιεί την προηγμένη στρατηγική κίνησης "Wave Surfing" για αποφυγή εχθρικών
 * βολών.
 * <p>
 * <b>Ημερομηνίες & Εκδόσεις:</b>
 * <ul>
 * <li>(αρχική έκδοση)</li>
 * <li>07/10/2025: Προσθήκη αναλυτικής τεκμηρίωσης και σχολίων σε όλη την
 * κλάση.</li>
 * </ul>
 * </p>
 * <p>
 * <b>Κεντρική Ιδέα:</b> <br>
 * Η στρατηγική αντιμετωπίζει τις εχθρικές σφαίρες όχι ως απλά σημεία, αλλά ως
 * "κύματα" (Waves) που ξεκινούν από τον εχθρό τη στιγμή της βολής και
 * επεκτείνονται προς τα έξω με σταθερή ταχύτητα. Ο στόχος του ρομπότ μας είναι
 * να "σερφάρει" σε αυτά τα κύματα, κινούμενο προς την κατεύθυνση όπου ο
 * κίνδυνος πρόσκρουσης είναι ο ελάχιστος.
 * </p>
 * <p>
 * <b>Πώς Λειτουργεί:</b>
 * <ol>
 * <li><b>Ανίχνευση Βολής:</b> Όταν ένας εχθρός πυροβολεί
 * ({@link #onNewEnemyAttack}), δημιουργούμε ένα νέο αντικείμενο {@link Wave}.
 * Αυτό το "κύμα" περιέχει όλες τις πληροφορίες για τη βολή: σημείο εκκίνησης,
 * ταχύτητα σφαίρας, όνομα του σκοπευτή, και την κατάσταση του ρομπότ μας εκείνη
 * τη στιγμή.</li>
 *
 * <li><b>Παρακολούθηση Κυμάτων:</b> Σε κάθε γύρο του παιχνιδιού
 * ({@link #onNewTurnEvent}), η απόσταση που έχει διανύσει κάθε ενεργό κύμα
 * ενημερώνεται. Τα κύματα που μας έχουν πλέον προσπεράσει αφαιρούνται.</li>
 *
 * <li><b>Αξιολόγηση Κινδύνου:</b> Η καρδιά της στρατηγικής βρίσκεται στη μέθοδο
 * {@link #getMovingInfo()}. Για το πιο άμεσα επικίνδυνο κύμα, το ρομπότ
 * αξιολογεί ένα σύνολο από πιθανές κατευθύνσεις κίνησης. Αυτές οι κατευθύνσεις
 * δεν είναι τυχαίες, αλλά βρίσκονται γύρω από τις δύο κάθετες στην ευθεία
 * εχθρού-ρομπότ, καθώς εκεί στατιστικά βρίσκεται η καλύτερη πιθανότητα
 * αποφυγής.</li>
 *
 * <li><b>Προσομοίωση και Επιλογή:</b> Για κάθε υποψήφια κατεύθυνση:
 * <ul>
 * <li>Προσομοιώνουμε τη μελλοντική θέση του ρομπότ
 * ({@link #predictPositionForAngle}) τη στιγμή που το κύμα θα το φτάσει.</li>
 * <li>Για αυτή τη μελλοντική θέση, υπολογίζουμε έναν "Παράγοντα Εικασίας"
 * (Guess Factor - GF). Ο GF είναι μια τιμή από -1 έως 1 που περιγράφει πού θα
 * βρισκόμαστε σε σχέση με την ευθεία βολή. GF=0 σημαίνει ακριβώς πάνω στην
 * ευθεία, GF=1 σημαίνει στη μέγιστη γωνία διαφυγής προς τη μία κατεύθυνση, και
 * GF=-1 στην αντίθετη.</li>
 * <li>Μετατρέπουμε τον GF σε έναν δείκτη πίνακα (bin) και ανακτούμε τον
 * "κίνδυνο" ({@link #checkDanger}) από έναν πίνακα στατιστικών. Αυτός ο πίνακας
 * μας λέει πόσο συχνά έχουμε χτυπηθεί στο παρελθόν σε αυτό το GF υπό παρόμοιες
 * συνθήκες.</li>
 * </ul>
 * Τελικά, επιλέγεται η κατεύθυνση που οδηγεί στη θέση με τον μικρότερο
 * αποθηκευμένο κίνδυνο.</li>
 *
 * <li><b>Εκμάθηση (Learning):</b> Η εκμάθηση γίνεται όταν μας χτυπάει μια
 * σφαίρα ({@link #onHitByBullet}). Όταν συμβεί αυτό, βρίσκουμε το κύμα που μας
 * χτύπησε και τον GF της πρόσκρουσης. Στη συνέχεια, αυξάνουμε τον κίνδυνο στον
 * αντίστοιχο πίνακα στατιστικών ({@link #learnForWave}). Για να γίνεται η
 * εκμάθηση πιο ομαλή και να γενικεύεται καλύτερα, δεν αυξάνουμε μόνο το
 * συγκεκριμένο bin που χτυπήθηκε, αλλά και τα γειτονικά του (bin smoothing),
 * και χρησιμοποιούμε κυλιόμενο μέσο όρο (rolling average) για να ενσωματώσουμε
 * τα νέα δεδομένα.</li>
 * </ol>
 * </p>
 * <p>
 * <b>Τμηματοποίηση (Segmentation):</b> <br>
 * Ο κίνδυνος δεν εξαρτάται μόνο από τον GF. Ένας καλός σκοπευτής θα αλλάξει τη
 * στόχευσή του ανάλογα με την απόσταση, την ταχύτητά μας, κ.λπ. Για τον λόγο
 * αυτό, δεν έχουμε έναν μόνο πίνακα στατιστικών, αλλά πολλούς. Τα δεδομένα
 * είναι "τμηματοποιημένα" (segmented) με βάση την απόσταση από τον εχθρό και
 * την ταχύτητά μας τη στιγμή της βολής. Έτσι, το ρομπότ μαθαίνει τις συνήθειες
 * του αντιπάλου υπό διαφορετικές συνθήκες.
 * </p>
 */
public class WaveSurfer extends Move implements IEnemyAttackListener, OnHitByBulletListener {

	/**
	 * Αποθηκεύει τα στατιστικά δεδομένα κίνησης (surfing stats) για κάθε εχθρό
	 * ξεχωριστά. Το κλειδί είναι το όνομα του εχθρού και η τιμή ένα αντικείμενο
	 * {@link WaveSurferEnemyInfo}, το οποίο περιέχει τους πολυδιάστατους πίνακες
	 * κινδύνου (bins) για τον συγκεκριμένο εχθρό.
	 */
	private static final HashMap<String, WaveSurferEnemyInfo> enemies = new HashMap<String, WaveSurferEnemyInfo>();

	private static final double DISTANCE_FOR_TEST_ANGLE_LINE = 40;

	/**
	 * Το περιθώριο ασφαλείας που προσπαθούμε να κρατήσουμε από τους τοίχους κατά
	 * την κίνηση.
	 */
	private double wallMargin;

	/**
	 * Η λίστα με τα ενεργά εχθρικά "κύματα" (βολές) που ταξιδεύουν στο πεδίο της
	 * μάχης. Κάθε φορά που ένας εχθρός πυροβολεί, ένα νέο {@link IWave} προστίθεται
	 * εδώ.
	 */
	private ArrayList<IWave> waveList = new ArrayList<IWave>();

	/**
	 * Αντικείμενο που παρέχει τις παραμέτρους διαμόρφωσης για το WaveSurfer (π.χ.,
	 * αριθμός bins, rolling average).
	 */
	private IWaveSurferInfo waveSurferProps;

	/**
	 * Μεταβλητή για την οπτικοποίηση (debugging) της τελικά επιλεγμένης γωνίας
	 * κίνησης.
	 */
	private double paintAngle;

	/**
	 * Ένα προαιρετικό στρατηγικό σημείο στο πεδίο μάχης. Αν οριστεί, η λογική
	 * αξιολόγησης κινδύνου θα προσθέσει ένα "bonus" στις κατευθύνσεις που μας
	 * φέρνουν πιο κοντά σε αυτό το σημείο, επηρεάζοντας την τελική απόφαση κίνησης.
	 */
	private FieldPoint preferedPoint;

	/**
	 * Μια προσωρινή λίστα που αποθηκεύει τις υποψήφιες γωνίες κίνησης και τον
	 * υπολογισμένο κίνδυνό τους. Χρησιμοποιείται κυρίως για την οπτικοποίηση των
	 * επιλογών.
	 */
	private ArrayList<PaintAnglesValue> candidateAngles = new ArrayList<>();

	/**
	 * Εσωτερική κλάση που συνδυάζει μια γωνία και την τιμή κινδύνου της.
	 * Χρησιμοποιείται για την οπτικοποίηση των δεδομένων.
	 */
	private class PaintAnglesValue {
		public double angle;
		public double danger;
	}

	/**
	 * Κατασκευαστής του WaveSurfer.
	 * 
	 * @param mineRobot Η τρέχουσα κατάσταση του δικού μας ρομπότ.
	 * @param props     Οι παράμετροι διαμόρφωσης (IWaveSurferInfo) που καθορίζουν
	 *                  τη συμπεριφορά του αλγορίθμου.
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
	 * Η κύρια μέθοδος που αποφασίζει την κίνηση του ρομπότ σε κάθε γύρο. Αναλύει τα
	 * ενεργά κύματα, αξιολογεί τις πιθανές κινήσεις και επιστρέφει την ασφαλέστερη.
	 * 
	 * @return Ένα αντικείμενο {@link MovingOrder} με τις εντολές κίνησης (γωνία,
	 *         ταχύτητα, απόσταση).
	 */
	@Override
	public MovingOrder getMovingInfo() {
		// 1. Βρίσκει το πιο κοντινό (και άρα πιο άμεσα επικίνδυνο) κύμα που
		// κατευθύνεται προς το ρομπότ.
		IWave wave = findClosestWave();
		MovingOrder order = new MovingOrder();
		candidateAngles.clear();

		// 2. Αν δεν υπάρχει κανένα ενεργό κύμα, εκτελεί μια προκαθορισμένη κίνηση (π.χ.
		// κύκλους με αποφυγή τοίχων).
		if (wave == null) {
			order.movingAngle = WallSmoothing.run(_movingArea, wallMargin, _mineRobot, order.movingAngle,
					WallSmoothing.ORIENTATION_LEFT);
			order.speed = 8;
			order.distance = 50;
			return order;
		}

				// 4. Υπολογίζει την κάθετη γωνία στην ευθεία που ενώνει το ρομπότ μας με την
		// παλιά θέση του εχθρού.
		// Αυτή είναι η βάση για την εξερεύνηση των κατευθύνσεων αποφυγής.
		double startAngle = wave.getMineRobotPointAtShooting().getAngleTo(_mineRobot) + Math.PI / 2;

		// 5. Δημιουργεί τις "βεντάλιες" των υποψήφιων γωνιών που θα ελεγχθούν.
		generateCandidateAngles(startAngle);

		double minDanger = Double.MAX_VALUE;
		double targetAngle = _mineRobot.heading;

		// 6. Κύριος βρόχος: Ελέγχει κάθε υποψήφια γωνία για να βρει την ασφαλέστερη.
		for (PaintAnglesValue anglesValue : candidateAngles) {
			double testDanger=0;
			double testAngle = anglesValue.angle;
			FieldPoint testPoint=null;
			// 6a. Προσομοιώνει τη θέση του ρομπότ αν προσπαθούσε να κινηθεί προς αυτή τη
			// γωνία.
			if (wave != null) {
				WaveSurferEnemyInfo info = enemies.get(wave.getShooterName());
				if (info!=null) {
					// Αν δεν υπάρχουν στατιστικά για αυτόν τον εχθρό, δεν μπορούμε να κάνουμε
					// πρόβλεψη.
				
				testPoint = predictPositionForAngle(wave, testAngle);
				// 6b. Αξιολογεί τον κίνδυνο σε εκείνη τη μελλοντική θέση με βάση τα στατιστικά.
				 testDanger+= checkDanger(wave, testPoint, info);
				}
			}
			if(testPoint==null) {
				testPoint=_mineRobot.project(50, testAngle);
			}

			// 6c. (Προαιρετικό) Αν έχει οριστεί 'preferedPoint', προσθέτει ένα
			// bonus/penalty
			// ανάλογα με το αν η κίνηση μας φέρνει πιο κοντά ή πιο μακριά από αυτό.
			if (preferedPoint != null) {
				double currentDistance = _mineRobot.distance(preferedPoint);
				double futureDistance = testPoint.distance(preferedPoint);
				// Μειώνουμε τον "κίνδυνο" για κινήσεις που μας φέρνουν πιο κοντά στο
				// preferedPoint.
				testDanger -= (currentDistance - futureDistance) * waveSurferProps.getDistanceDangerFactor();
			}

			anglesValue.danger = testDanger; // Αποθήκευση για οπτικοποίηση.
			// 6d. Αν βρεθεί μια κατεύθυνση με μικρότερο κίνδυνο, την αποθηκεύει ως την
			// καλύτερη μέχρι στιγμής.
			if (testDanger < minDanger) {
				minDanger = testDanger;
				// Εφαρμόζει και αποφυγή τοίχων (Wall Smoothing) στην καλύτερη γωνία που
				// βρέθηκε.
				targetAngle = WallSmoothing.run(_movingArea, wallMargin, _mineRobot, testAngle,
						WallSmoothing.ORIENTATION_LEFT);
			}
		}

		// 7. Ορίζει την τελική κίνηση προς την ασφαλέστερη κατεύθυνση με μέγιστη
		// ταχύτητα.
		order.movingAngle = targetAngle;
		order.speed = minDanger!=0?Rules.MAX_VELOCITY:0;

		paintAngle = order.movingAngle; // Αποθήκευση για οπτικοποίηση.
		return order;

	} // end of getMovingInfo()

	/**
	 * Δημιουργεί τις γωνίες που θα ελεγχθούν για την εύρεση της καλύτερης κίνησης.
	 * Η μέθοδος δημιουργεί δύο "βεντάλιες" γωνιών γύρω από τις δύο κάθετες
	 * κατευθύνσεις ως προς την αρχική γωνία (startAngle), η οποία αντιπροσωπεύει
	 * την κατεύθυνση του κύματος. Αυτό εστιάζει την αναζήτηση στις πιο πιθανές και
	 * ασφαλείς διαδρομές αποφυγής.
	 *
	 * @param startAngle Η αρχική γωνία (κατεύθυνση του κύματος) σε ακτίνια.
	 */
	private void generateCandidateAngles(double startAngle) {
		candidateAngles.clear(); // Καθαρίζει τη λίστα από προηγούμενους υπολογισμούς.

		// Ο αριθμός των γωνιών που θα ελεγχθούν σε κάθε "βεντάλια".
		// Χρησιμοποιούμε το ήμισυ του συνολικού αριθμού, καθώς έχουμε δύο βεντάλιες.
		int numberOfAngles = waveSurferProps.getNumberOfExtraCoupleAngleForPrediction() + 1;

		// Το εύρος της κάθε βεντάλιας σε ακτίνια (π.χ., 90 μοίρες ή PI/2).
		double fanWidth = waveSurferProps.getFanWidth();
		// Η γωνιακή απόσταση μεταξύ των γωνιών μέσα σε μια βεντάλια.
		double angleStep = fanWidth / (numberOfAngles - 1);

		// --- Πρώτη Βεντάλια (γύρω από την πρώτη κάθετο) ---
		// Υπολογισμός της πρώτης κάθετης γωνίας (-90 μοίρες από τη startAngle).
		double firstPerpendicular = startAngle - Math.PI / 2;
		// Η αρχική γωνία της πρώτης βεντάλιας.
		double fanStartAngle1 = firstPerpendicular - fanWidth / 2;

		for (int i = 0; i < numberOfAngles; i++) {
			double newAngle = fanStartAngle1 + i * angleStep;

			PaintAnglesValue newAngleclass = new PaintAnglesValue();
			newAngleclass.angle = newAngle;
			candidateAngles.add(newAngleclass);
		}

		// --- Δεύτερη Βεντάλια (γύρω από τη δεύτερη κάθετο) ---
		// Υπολογισμός της δεύτερης κάθετης γωνίας (+90 μοίρες από τη startAngle).
		double secondPerpendicular = startAngle + Math.PI / 2;
		// Η αρχική γωνία της δεύτερης βεντάλιας.
		double fanStartAngle2 = secondPerpendicular - fanWidth / 2;

		for (int i = 0; i < numberOfAngles; i++) {
			double newAngle = fanStartAngle2 + i * angleStep;
			PaintAnglesValue newAngleclass = new PaintAnglesValue();
			newAngleclass.angle = newAngle;
			candidateAngles.add(newAngleclass);
		}
	}

	/**
	 * Αξιολογεί τον κίνδυνο για μια δεδομένη μελλοντική θέση, με βάση τα
	 * αποθηκευμένα στατιστικά.
	 * 
	 * @param wave      Το κύμα που προσπαθούμε να αποφύγουμε.
	 * @param testPoint Η υποθετική μελλοντική θέση του ρομπότ.
	 * @param info      Τα στατιστικά του εχθρού που εκτόξευσε το κύμα.
	 * @return Μια αριθμητική τιμή που αναπαριστά τον κίνδυνο. Μεγαλύτερη τιμή
	 *         σημαίνει μεγαλύτερος κίνδυνος.
	 */
	private double checkDanger(IWave wave, FieldPoint testPoint, WaveSurferEnemyInfo info) {
		// 1. Υπολογίζει τον "Παράγοντα Εικασίας" (Guess Factor) για την υποθετική θέση.
		double factor = wave.getFactor(testPoint);

		// 2. Μετατρέπει τον παράγοντα (τιμή από -1 έως 1) σε έναν ακέραιο δείκτη πίνακα
		// (bin index).
		int factorIndex = (int) limit(0, factor * ((waveSurferProps.getWaveSurferBins() - 1) / 2)
				+ ((waveSurferProps.getWaveSurferBins() - 1) / 2), waveSurferProps.getWaveSurferBins() - 1);

		// 3. Ανακτά τον σωστό μονοδιάστατο πίνακα στατιστικών (bins) με βάση την
		// τμηματοποίηση
		// (απόσταση και ταχύτητα κατά τη στιγμή της βολής).
		double[] factors = getFactors(info, wave.getWaveStartPoint().distance(wave.getMineRobotPointAtShooting()),
				wave.getMineRobotPointAtShooting().velocity);

		// 4. Ο κίνδυνος είναι η τιμή που είναι αποθηκευμένη στο αντίστοιχο bin του
		// πίνακα.
		return factors[factorIndex];
	}

	/**
	 * Προσομοιώνει τη μελλοντική θέση του ρομπότ, υποθέτοντας ότι προσπαθεί να
	 * κινηθεί προς μια συγκεκριμένη απόλυτη γωνία, λαμβάνοντας υπόψη τους κανόνες
	 * κίνησης του Robocode.
	 * 
	 * @param surfWave Το κύμα που προσπαθούμε να αποφύγουμε.
	 * @param angle    Η απόλυτη γωνία (σε rad) προς την οποία θέλουμε να κινηθούμε.
	 * @return Το σημείο (FieldPoint) όπου προβλέπεται ότι το ρομπότ θα "συναντήσει"
	 *         το κύμα.
	 */
	private FieldPoint predictPositionForAngle(IWave surfWave, double angle) {

		// Αρχικοποίηση της προσομοίωσης με την τρέχουσα κατάσταση του ρομπότ.
		FieldPoint predictedPosition = (FieldPoint) _mineRobot.clone();
		double predictedVelocity = _mineRobot.velocity;
		double predictedHeading = _mineRobot.heading;

		// Καθορισμός της κατεύθυνσης (αριστερά/δεξιά) για το Wall Smoothing.
		double relativeAngleToTarget = Utils.normalRelativeAngle(angle - predictedHeading);
		int direction = (relativeAngleToTarget >= 0) ? WallSmoothing.ORIENTATION_LEFT : WallSmoothing.ORIENTATION_RIGHT;

		double maxTurning, moveAngle, moveDir;
		int counter = 0; // Μετρητής γύρων προσομοίωσης.
		boolean intercepted = false;

		double targetAngle = angle;

		// Βρόχος προσομοίωσης: εκτελείται tick-by-tick μέχρι το κύμα να "χτυπήσει"
		// την προσομοιωμένη θέση του ρομπότ.
		do {
			// Εφαρμογή αποφυγής τοίχων στην επιθυμητή γωνία κίνησης.
			double desiredAngleAfterSmoothing = WallSmoothing.run(_movingArea, waveSurferProps.getWallMargin(),
					_mineRobot, targetAngle, direction);

			moveAngle = desiredAngleAfterSmoothing - predictedHeading;

			// Λογική κίνησης και στροφής σύμφωνα με τους κανόνες του Robocode.
			// Καθορισμός κατεύθυνσης (μπροστά ή πίσω).
			moveDir = 1;
			if (Math.cos(moveAngle) < 0) {
				moveAngle += Math.PI;
				moveDir = -1;
			}
			moveAngle = Utils.normalRelativeAngle(moveAngle);

			// Περιορισμός μέγιστης στροφής ανάλογα με την ταχύτητα.
			maxTurning = Math.PI / 720d * (40d - 3d * Math.abs(predictedVelocity));
			predictedHeading = Utils.normalRelativeAngle(predictedHeading + limit(-maxTurning, moveAngle, maxTurning));

			// Προσαρμογή ταχύτητας (επιτάχυνση/επιβράδυνση).
			predictedVelocity += (predictedVelocity * moveDir < 0 ? 2 * moveDir : moveDir);
			predictedVelocity = limit(-8, predictedVelocity, 8); // Περιορισμός στα όρια του Robocode.

			// Υπολογισμός νέας θέσης με βάση την ταχύτητα και την κατεύθυνση.
			predictedPosition = predictedPosition.project(predictedVelocity, predictedHeading);

			counter++;

			// Έλεγχος αν το κύμα έχει φτάσει ή προσπεράσει την προσομοιωμένη θέση.
			// Η απόσταση του ρομπότ από την πηγή του κύματος συγκρίνεται με την απόσταση
			// που έχει διανύσει το κύμα.
			if (predictedPosition.distance(surfWave.getWaveStartPoint()) < surfWave.getDistanceTravelled()
					+ (counter * surfWave.getWaveSpeed()) + surfWave.getWaveSpeed()) {
				intercepted = true; // Το κύμα έφτασε το ρομπότ.
			}

		} while (!intercepted && counter < 500); // Όριο ασφαλείας για αποφυγή άπειρων βρόχων.

		return predictedPosition;
	}

	/**
	 * Επιλέγει τον κατάλληλο μονοδιάστατο πίνακα στατιστικών (bins) από τον
	 * πολυδιάστατο πίνακα, με βάση την τρέχουσα απόσταση και ταχύτητα (διαδικασία
	 * τμηματοποίησης - segmentation).
	 * 
	 * @param info           Το αντικείμενο στατιστικών του εχθρού.
	 * @param distance       Η απόσταση από τον εχθρό τη στιγμή της βολής.
	 * @param targetVelocity Η ταχύτητα του ρομπότ μας τη στιγμή της βολής.
	 * @return Ένας μονοδιάστατος πίνακας (double[]) που περιέχει τις τιμές κινδύνου
	 *         για κάθε bin.
	 */
	private double[] getFactors(WaveSurferEnemyInfo info, double distance, double targetVelocity) {
		int distanceIndex = getIndex(distance, waveSurferProps.getWaveSurferMaxDistance(),
				waveSurferProps.getWaveSurferDistanceBins());
		int velocityIndex = getIndex(targetVelocity, Rules.MAX_VELOCITY, waveSurferProps.getWaveSurferVeloctyBins());

		return info.getFactor(distanceIndex, velocityIndex);
	}

	/**
	 * Μετατρέπει μια συνεχόμενη τιμή (π.χ. απόσταση) σε έναν ακέραιο δείκτη πίνακα
	 * (bin index), κανονικοποιώντας την τιμή σε σχέση με μια μέγιστη τιμή και τον
	 * αριθμό των bins.
	 */
	private int getIndex(double value, double maxValue, int bins) {
		double index = value * bins / maxValue;
		return (int) Math.floor(limit(1, index, bins) - 1);
	}

	/**
	 * Βρίσκει το πιο κοντινό (και άρα πιο άμεσα επικίνδυνο) κύμα στο ρομπότ.
	 */
	private IWave findClosestWave() {
		return findWave(_mineRobot);
	} // end of findClosestWave

	/**
	 * Βρίσκει το κύμα που είναι πιο κοντά σε ένα δεδομένο σημείο (π.χ. το ρομπότ
	 * μας ή ένα σημείο σύγκρουσης).
	 * 
	 * @param hitBulletLocation Το σημείο για το οποίο αναζητούμε το κοντινότερο
	 *                          κύμα.
	 * @return Το αντικείμενο IWave που είναι πιο κοντά, ή null αν δεν βρεθεί
	 *         κανένα.
	 */
	private IWave findWave(FieldPoint hitBulletLocation) {
		final double[] minDistance = { Double.MAX_VALUE };
		final IWave[] closestWave = { null };
		waveList.forEach(tempWave -> {
			// Υπολογίζει πόσο απέχει το μέτωπο του κύματος από το δεδομένο σημείο.
			double distance = tempWave.getWaveStartPoint().distance(hitBulletLocation)
					- tempWave.getDistanceTravelled();

			// Επιλέγει το κύμα που είναι ακόμα "ενεργό" (δεν έχει φτάσει στο σημείο) και
			// είναι το πιο κοντινό.
			if (distance > tempWave.getWaveSpeed() && distance < minDistance[0]) {
				closestWave[0] = tempWave;
				minDistance[0] = distance;
			}

		});
		return closestWave[0];
	}

	/**
	 * Καλείται σε κάθε νέο γύρο (tick) του παιχνιδιού για να ενημερώσει την
	 * κατάσταση των κυμάτων.
	 */
	@Override
	public void onNewTurnEvent(StatusEvent event) {

		// 1. Ενημερώνει την απόσταση που έχει διανύσει (ακτίνα) κάθε ενεργού κύματος.
		waveList.forEach(wave -> wave.onNewTurn());

		// 2. Εντοπίζει τα κύματα που έχουν ήδη προσπεράσει το ρομπότ μας και πρέπει να
		// αφαιρεθούν.
		ArrayList<IWave> waveForDelete = new ArrayList<IWave>();
		this.waveList.forEach(wave -> {
			double distancefromStartPointToMineRobot = wave.getWaveStartPoint().distance(_mineRobot);
			// Αν το κύμα έχει ταξιδέψει περισσότερο από την απόσταση μέχρι το ρομπότ ( συν
			// ένα περιθώριο),
			// θεωρείται ότι μας έχει προσπεράσει.
			if (wave.getDistanceTravelled() > (distancefromStartPointToMineRobot + 50)) {
				waveForDelete.add(wave);
			}
		});

		// 3. Αφαιρεί τα παλιά κύματα από την κύρια λίστα.
		if (!waveForDelete.isEmpty()) {
			// Σημείωση: Η εκμάθηση από κύματα που απλά μας προσπερνούν (χωρίς να μας
			// χτυπήσουν)
			// είναι απενεργοποιημένη στην τρέχουσα υλοποίηση (βλ. learnForWave).
			FieldPoint whereIsTheTargetWhenTheWaveHit = (FieldPoint) _mineRobot.clone();
			waveForDelete.forEach(wave -> {
				WaveSurfer.this.learnForWave(wave, whereIsTheTargetWhenTheWaveHit, false);
			});
			waveList.removeAll(waveForDelete);
		}
		return;
	} // end of onNewTurnEvent(StatusEvent)

	/**
	 * Η μέθοδος εκμάθησης. Ενημερώνει τα στατιστικά (bins) με βάση το αποτέλεσμα
	 * ενός κύματος.
	 * 
	 * @param wave                           Το κύμα από το οποίο μαθαίνουμε.
	 * @param whereIsTheTargetWhenTheWaveHit Η θέση του ρομπότ όταν το κύμα το
	 *                                       έφτασε.
	 * @param isHitFromBullet                True αν το κύμα ήταν επιτυχής βολή,
	 *                                       False διαφορετικά.
	 */
	private void learnForWave(IWave wave, FieldPoint whereIsTheTargetWhenTheWaveHit, boolean isHitFromBullet) {
		// Στην τρέχουσα έκδοση, η εκμάθηση γίνεται ΜΟΝΟ από πραγματικά χτυπήματα.
		// Δεν μαθαίνουμε τίποτα από σφαίρες που απλά μας προσπερνούν.
		if (isHitFromBullet == false) {
			return;
		}

		// 1. Υπολογίζει το Guess Factor της θέσης όπου μας χτύπησε η σφαίρα.
		double factor = wave.getFactor(whereIsTheTargetWhenTheWaveHit);

		// 2. Καθορίζει το "βάρος" της εκμάθησης. Τα χτυπήματα έχουν θετικό βάρος
		// (αυξάνουν τον κίνδυνο).
		double weight = waveSurferProps.getWaveSurferHitAttackReward();

		// 3. Υπολογίζει τους δείκτες τμηματοποίησης (απόσταση, ταχύτητα) για να βρει
		// τον σωστό πίνακα στατιστικών.
		int distanceIndex = getIndex(wave.getWaveStartPoint().distance(wave.getMineRobotPointAtShooting()),
				waveSurferProps.getWaveSurferMaxDistance(), waveSurferProps.getWaveSurferDistanceBins());

		int velocityIndex = getIndex(wave.getMineRobotPointAtShooting().velocity, Rules.MAX_VELOCITY,
				waveSurferProps.getWaveSurferVeloctyBins());

		int factorIndex = (int) limit(0, factor * ((waveSurferProps.getWaveSurferBins() - 1) / 2)
				+ ((waveSurferProps.getWaveSurferBins() - 1) / 2), waveSurferProps.getWaveSurferBins() - 1);

		WaveSurferEnemyInfo info = enemies.get(wave.getShooterName());

		// 4. Εφαρμόζει "bin smoothing" και "rolling average" για να ενημερώσει τα
		// στατιστικά.
		// Αυτό σημαίνει ότι δεν ενημερώνουμε μόνο το ακριβές bin που χτυπήθηκε, αλλά
		// και τα γειτονικά του,
		// με φθίνουσα ένταση. Αυτό βοηθά στη γενίκευση της γνώσης.
		long rollingAverageCounter = info.getRollingAverageCounter();
		for (int velocityCount = 0; velocityCount < waveSurferProps.getWaveSurferVeloctyBins(); velocityCount++) {
			double velocityBinDiff = velocityIndex - velocityCount;
			if (velocityBinDiff >= 3)
				continue;
			double velocityField = velocityBinDiff * velocityBinDiff;
			for (int distanceCount = 0; distanceCount < waveSurferProps.getWaveSurferDistanceBins(); distanceCount++) {
				double distanceFieldDiff = distanceIndex - distanceCount;
				if (distanceFieldDiff >= 3)
					continue;
				double distanceField = distanceFieldDiff * distanceFieldDiff;
				for (int offsetBin = 0; offsetBin < waveSurferProps.getWaveSurferBins(); offsetBin++) {
					double factorField = Math.pow(factorIndex - offsetBin, 2);
					double valueNow = info.getFactor(distanceIndex, velocityCount)[offsetBin];
					// Η νέα τιμή κινδύνου υπολογίζεται με βάση την απόσταση από το πραγματικό
					// χτύπημα.
					double newValue = 1 / (factorField + distanceField + velocityField + 1);
					// Εφαρμογή κυλιόμενου μέσου όρου για να ενσωματωθεί η νέα τιμή στην παλιά.
					double value = rollingAvg(valueNow, newValue, rollingAverageCounter, weight);
					info.getFactor(distanceCount, velocityCount)[offsetBin] = value;

				}
			}
		}
		// Αυξάνει τον μετρητή του κυλιόμενου μέσου όρου για να δίνει λιγότερο βάρος στα
		// παλιά δεδομένα στο μέλλον.
		if (rollingAverageCounter < waveSurferProps.getWaveSurferRollingAverageLimit()) {
			info.increaseRollingAverageCounter();
		}

	} // end of learnForWave

	/**
	 * Δημιουργεί μια νέα εγγραφή στατιστικών ({@link WaveSurferEnemyInfo}) για έναν
	 * νέο εχθρό που δεν έχουμε ξανασυναντήσει.
	 */
	private void insertEnemy(String enemyName) {
		WaveSurferEnemyInfo waveSurferEnemyInfo = new WaveSurferEnemyInfo(waveSurferProps);
		enemies.put(enemyName, waveSurferEnemyInfo);
	}

	@Override
	public void onRoundEnded(RoundEndedEvent event) {
		waveList.clear(); // Καθαρίζει τη λίστα με τα ενεργά κύματα στο τέλος κάθε γύρου.
	}

	/**
	 * Καλείται όταν το σύστημα ανίχνευσης βολών (π.χ. από το gun) εντοπίσει μια νέα
	 * εχθρική βολή.
	 * 
	 * @param newAttack Το αντικείμενο που περιέχει τις πληροφορίες της εχθρικής
	 *                  επίθεσης.
	 */
	@Override
	public void onNewEnemyAttack(IEnemyAttack newAttack) {
		// Αν είναι η πρώτη φορά που βλέπουμε αυτόν τον εχθρό, δημιουργούμε νέα εγγραφή
		// στατιστικών.
		if (enemies.containsKey(newAttack.getEnemyName()) == false) {
			insertEnemy(newAttack.getEnemyName());
		}
		// Δημιουργεί ένα νέο αντικείμενο Wave για τη βολή και το προσθέτει στη λίστα
		// των ενεργών κυμάτων.
		IWave wave = new Wave(newAttack);
		waveList.add(wave);

	} // end of onNewEnemyAttack

	/**
	 * Μέθοδος για την οπτικοποίηση των δεδομένων του WaveSurfer (χρησιμοποιείται
	 * για debugging). Σχεδιάζει τα κύματα, τους πίνακες κινδύνου και τις υποψήφιες
	 * κινήσεις.
	 */
	@Override
	public void onPaint(Graphics2D paint) {
		super.onPaint(paint);
		Stroke defaultStroke = paint.getStroke();
		// Σχεδιάζει όλα τα ενεργά κύματα ως κύκλους.
		waveList.forEach(wave -> wave.onPaint(paint));

		// Για κάθε κύμα, σχεδιάζει τα "bins" κινδύνου ως χρωματιστά τόξα.
		for (IWave currentWave : waveList) {
			WaveSurferEnemyInfo info = enemies.get(currentWave.getShooterName());
			if (info == null) {
				continue; // Παράλειψη αν δεν υπάρχουν δεδομένα στατιστικών.
			}

			// Παίρνει τον σωστό πίνακα παραγόντων με βάση την τμηματοποίηση.
			double[] factors = getFactors(info,
					currentWave.getShooter().distance(currentWave.getMineRobotPointAtShooting()),
					currentWave.getMineRobotPointAtShooting().velocity);

			FieldPoint waveOrigin = currentWave.getWaveStartPoint();
			double maxEscapeAngle = MaxEscapeAngle.getMaxEscapeAngle(Rules.MAX_VELOCITY, currentWave.getWaveSpeed());
			int radius = (int) currentWave.getDistanceTravelled();
			double directAngle = currentWave.getDirectAngle();

			// Βρίσκει τη μέγιστη τιμή κινδύνου στον πίνακα για να κανονικοποιήσει τα
			// χρώματα (0-1).
			double maxFactorValue = 0;
			for (double f : factors) {
				if (f > maxFactorValue)
					maxFactorValue = f;
			}

			// Σχεδιάζει ένα τόξο για κάθε bin στον πίνακα.
			for (int i = 0; i < factors.length; i++) {
				double currentFactor = factors[i];
				double normalizedDanger = (maxFactorValue > 0) ? currentFactor / maxFactorValue : 0;

				// Το χρώμα του τόξου εξαρτάται από τον κίνδυνο (Πράσινο=Ασφαλές,
				// Κόκκινο=Επικίνδυνο).
				int red = (int) (normalizedDanger * 255);
				int green = (int) ((1 - normalizedDanger) * 255);
				int alphaChannel = (int) (50 + normalizedDanger * (255 - 50)); // Η διαφάνεια δείχνει επίσης τον
																				// κίνδυνο.
				float stroke = (float) (normalizedDanger * 5); // Το πάχος της γραμμής δείχνει τον κίνδυνο.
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

		// Σχεδιάζει τις υποψήφιες γωνίες που ελέγχθηκαν.
		paintTestAngles(paint);

		// Σχεδιάζει μια πράσινη γραμμή που δείχνει την τελικά επιλεγμένη κατεύθυνση
		// κίνησης.
		paint.setColor(Color.green);
		FieldPoint tempPoint = _mineRobot.project(40, paintAngle);
		paint.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) tempPoint.x, (int) tempPoint.y);
	} // end of onPaint(Graphics2D)

	/**
	 * Βοηθητική μέθοδος για την οπτικοποίηση των υποψήφιων γωνιών που ελέγχονται.
	 */
	private void paintTestAngles(Graphics2D paint) {
		double maxDanger = 0;
		double minDanger=maxDanger;
		for (PaintAnglesValue testAngle : candidateAngles) {
			maxDanger = Math.max(maxDanger, testAngle.danger);
			minDanger=Math.min(minDanger, testAngle.danger);
		}
		if (maxDanger == 0)
			return;
		paint.setColor(Color.ORANGE);
		for (PaintAnglesValue testAngle : candidateAngles) {
			// Σχεδιάζει μια γραμμή για κάθε υποψήφια γωνία.
			double normalizedDistance=(testAngle.danger-minDanger) / (maxDanger-minDanger);
			double paintPointDistance=DISTANCE_FOR_TEST_ANGLE_LINE*normalizedDistance;
			paint.setColor(getColor(minDanger, normalizedDistance, maxDanger));
			FieldPoint testPoint = _mineRobot.project(paintPointDistance,
					testAngle.angle);
			paint.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) testPoint.x, (int) testPoint.y);
		}

	} // end of paintTestAngles

	/**
	 * Καλείται όταν το ρομπότ μας χτυπηθεί από εχθρική σφαίρα. Αυτό είναι το κύριο
	 * έναυσμα για τη διαδικασία εκμάθησης.
	 */
	@Override
	public void onHitByBullet() {
		// Βρίσκει το κύμα που πιθανότατα μας χτύπησε (το πιο κοντινό).
		IWave wave = findClosestWave();
		if (wave == null) {
			return; // Δεν βρέθηκε αντίστοιχο κύμα, δεν μπορούμε να μάθουμε.
		}
		// Καλεί τη μέθοδο εκμάθησης, δηλώνοντας ότι πρόκειται για επιτυχές χτύπημα.
		learnForWave(wave, _mineRobot, true);
		// Αφαιρεί το κύμα από τη λίστα, καθώς έχει ολοκληρώσει τον σκοπό του.
		this.waveList.remove(wave);
	} // end of onHitByBullet

	/**
	 * Καλείται όταν μια σφαίρα του ρομπότ μας συγκρουστεί με εχθρική σφαίρα στον
	 * αέρα. Αντιμετωπίζεται ως επιτυχές χτύπημα για σκοπούς εκμάθησης, καθώς μας
	 * δίνει πληροφορίες για τη στόχευση του εχθρού.
	 */
	@Override
	public void onBulletHitBullet(FieldPoint hitBulletLocation) {
		// Βρίσκει το εχθρικό κύμα που ενεπλάκη στη σύγκρουση.
		IWave wave = findWave(hitBulletLocation);
		if (wave == null) {
			return;
		}
		// Μαθαίνει από αυτό το γεγονός, θεωρώντας το σημείο σύγκρουσης ως το σημείο
		// "χτυπήματος".
		learnForWave(wave, hitBulletLocation, true);
		this.waveList.remove(wave);
	}

	// --- Βοηθητικές Μέθοδοι ---

	/**
	 * Μια εναλλακτική μέθοδος προσομοίωσης που δεν χρησιμοποιείται στην τρέχουσα
	 * υλοποίηση. Αντί να προβλέπει για μια γωνία, προβλέπει για έναν συγκεκριμένο
	 * Guess Factor.
	 */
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

	/**
	 * Ορίζει ένα προτιμώμενο σημείο στο πεδίο της μάχης, προς το οποίο θα προσπαθεί
	 * να κατευθυνθεί το ρομπότ, εφόσον δεν αυξάνει σημαντικά τον κίνδυνο.
	 * 
	 * @param targetPoint Το στρατηγικό σημείο-στόχος.
	 */
	public void setPreferredPoint(FieldPoint targetPoint) {
		preferedPoint = targetPoint;
	} // end of setPreferredPoint

} // end of class WaveSurfer
