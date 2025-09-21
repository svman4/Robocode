package gre.svman4.guns.LearningGuns.situationAnalyzerGun;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.stream.Collectors;

import gre.svman4.attack.Attack;
import gre.svman4.guns.GunInformation;
import gre.svman4.guns.ICalculateBulletPower;
import gre.svman4.guns.LearningGuns.LearningGun;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.IBattleStatusListener;
import gre.svman4.useful.RobotState;
import robocode.StatusEvent;
import robocode.util.Utils;

public class SituationAnalyzerGun extends LearningGun implements IBattleStatusListener {

	// Εσωτερική κλάση για την αποθήκευση ενός ζεύγους κατάστασης και κίνησης στόχου.
	// Αυτή η δομή αντικαθιστά το TreeMap και εξασφαλίζει ότι δεν θα χαθούν δεδομένα.
	private static class HistoryEntry {
		public Situation situation;
		public TargetMovement targetMovement;
	} // end of private class

	private ISituationAnalyzerInfo info;
	// Ουρά (Deque) για να αποθηκεύονται τα ζεύγη (κατάσταση, κίνηση) με χρονολογική σειρά.
	// Χρησιμοποιείται για την εφαρμογή του χρονικού ορίου (history size).
	private static Deque<HistoryEntry> history = null;
	private ICalculateBulletPower bulletPowerCalculator;
	
	// Οι μεταβλητές για οπτικοποίηση
	private java.awt.geom.Rectangle2D.Double battleField;
	private List<FieldPoint> paintPreviousAttackingTarget;
	private List<FieldPoint> paintLargestClusterPoints;
	private double paintShootingAngle;
	private FieldPoint paintShootingPoint;

	/**
	 * Κατασκευαστής της κλάσης SituationAnalyzerGun.
	 * @param mineRobot Το αντικείμενο RobotState που αντιπροσωπεύει το δικό μας ρομπότ.
	 * @param info Το αντικείμενο πληροφοριών για τη ρύθμιση του όπλου.
	 * @param calculateBulletPower Η στρατηγική υπολογισμού της ισχύος της σφαίρας.
	 */
	public SituationAnalyzerGun(RobotState mineRobot, ISituationAnalyzerInfo info,
			ICalculateBulletPower calculateBulletPower) {
		super(mineRobot);
		bulletPowerCalculator = calculateBulletPower;
		this.info = info;
		// Η ουρά 'history' τώρα αποθηκεύει τα ζεύγη 'HistoryEntry'.
		history = new ArrayDeque<>(info.getHistorySize() + 1);
	} // end of constructor

	/**
	 * Υπολογίζει μια τιμή "σκορ" για την ομοιότητα δύο καταστάσεων.
	 * Ένα χαμηλότερο σκορ σημαίνει μεγαλύτερη ομοιότητα.
	 * @param s1 Η πρώτη κατάσταση.
	 * @param s2 Η δεύτερη κατάσταση.
	 * @return Μια αριθμητική τιμή που αντιπροσωπεύει την ομοιότητα.
	 */
	private double calculateSimilarityScore(Situation s1, Situation s2) {
		double distanceWeight = info.getDistanceWeight();
		double velocityWeight = info.getVelocityWeight();
		double headingWeight = info.getHeadingWeight();
		double deltaVelocityWeight = info.getDeltaVelocityWeight();
		double deltaHeadingWeight = info.getDeltaHeadingWeight();

		double score = 
				Math.pow((s1.distance - s2.distance) * distanceWeight, 2) +
				Math.pow((s1.velocity - s2.velocity) * velocityWeight, 2) +
				Math.pow(Utils.normalRelativeAngle(s1.heading - s2.heading) * headingWeight, 2) +
				Math.pow((s1.deltaVelocity - s2.deltaVelocity) * deltaVelocityWeight, 2) +
				Math.pow(Utils.normalRelativeAngle(s1.deltaHeading - s2.deltaHeading) * deltaHeadingWeight, 2);

		return Math.sqrt(score);
	}

	/**
	 * Επιστρέφει τις κοντινότερες γωνίες βολής με βάση την τρέχουσα κατάσταση,
	 * σαρώνοντας όλο το ιστορικό.
	 *
	 * @param currentSituation Η τρέχουσα κατάσταση.
	 * @param count            Ο αριθμός των γωνιών που θέλουμε να επιστρέψει (π.χ., 50).
	 * @return Μια λίστα με τις πιο κοντινές γωνίες βολής.
	 */
	public List<TargetMovement> getBestAngles(Situation currentSituation, int count) {
		if (history.isEmpty()) {
			return new ArrayList<>();
		}
		
		// Δημιουργούμε μια προσωρινή κλάση για να αποθηκεύσουμε τις γωνίες με τη διαφορά τους
		class AngleScore {
			TargetMovement targetMovement;
			double score;

			AngleScore(TargetMovement tm, double s) {
				this.targetMovement = tm;
				this.score = s;
			}
		}

		List<AngleScore> scores = new ArrayList<>();

		// Σαρώνουμε όλο το ιστορικό και βρίσκουμε τις διαφορές
		for (HistoryEntry entry : history) {
			double score = calculateSimilarityScore(currentSituation, entry.situation);
			scores.add(new AngleScore(entry.targetMovement, score));
		}

		// Ταξινομούμε τις γωνίες με βάση τη διαφορά (το χαμηλότερο σκορ είναι το καλύτερο)
		scores.sort(Comparator.comparingDouble(s -> s.score));

		// Επιστρέφουμε τις καλύτερες 'count' γωνίες
		return scores.stream().map(s -> s.targetMovement).limit(count).collect(Collectors.toList());
	}


	/**
	 * Προσθέτει μια νέα κατάσταση και την αντίστοιχη κίνηση του στόχου στο ιστορικό.
	 * @param situation Η κατάσταση του πεδίου μάχης.
	 * @param hitSit Η κίνηση του στόχου τη στιγμή της βολής.
	 */
	public void addSituation(Situation situation, TargetMovement hitSit) {
		// 1. Δημιουργία ενός νέου αντικειμένου HistoryEntry για να αποθηκεύσουμε τα δεδομένα
		HistoryEntry newEntry = new HistoryEntry();
		newEntry.situation = situation;
		newEntry.targetMovement = hitSit;
		
		// 2. Προσθήκη του νέου αντικειμένου στην ουρά του ιστορικού.
		history.addLast(newEntry);

		// 3. Έλεγχος μεγέθους και αφαίρεση της παλαιότερης κατάστασης αν το ιστορικό έχει ξεπεράσει το όριό του.
		if (history.size() > info.getHistorySize()) {
			history.removeFirst();
		}
	} // end of addSituation(Situation,double)

	/**
	 * Καταγράφει μια νέα επίθεση όταν βρεθεί, ώστε να χρησιμοποιηθεί για την εκμάθηση του όπλου.
	 * @param attack Το αντικείμενο της επίθεσης.
	 */
	@Override
	public void onNewLearningAttackFound(Attack attack) {
		// Δημιουργία αντικειμένου Situation από τα δεδομένα της επίθεσης
		Situation situation = new Situation();
		situation.distance = attack.shooterLog.robotPoint.distance(attack.targetLog.robotPoint);
		situation.heading = attack.targetRobot.heading;
		situation.velocity = attack.targetRobot.velocity;
		situation.deltaHeading = attack.targetRobot.deltaHeading;
		situation.deltaVelocity = attack.targetRobot.deltaVelocity;
		

		// Υπολογισμός των χαρακτηριστικών της επιτυχημένης βολής
		double targetMovingDistance = attack.targetLog.robotPoint.distance(attack.hitTargetLog.robotPoint);
		double targetMovingAngleOffset = attack.targetLog.robotPoint.getAngleTo(attack.hitTargetLog.robotPoint)-attack.targetLog.robotPoint.heading;
		TargetMovement targetMovement = new TargetMovement();
		targetMovement.movingDistance = targetMovingDistance;
		targetMovement.movingAngleOffset = targetMovingAngleOffset;

		// Προσθήκη της κατάστασης στο ιστορικό
		addSituation(situation, targetMovement);
	} // end of onNewLearningAttackFound

	@Override
	public void onNewTurnEvent(StatusEvent event) {
		return;
	}

	/**
	 * Υπολογίζει την τελική γωνία στόχευσης με βάση την ομαδοποίηση των σημείων (clustering).
	 * @param fieldpoints Μια λίστα με τα σημεία στόχευσης.
	 * @param tolerance Η ανοχή για την ομαδοποίηση των σημείων.
	 * @return Το σημείο που υπολογίζεται πως θα βρίσκεται ο αντίπαλος.
	 */
	public FieldPoint getFinalTargetingAngleByMode(List<FieldPoint> fieldpoints, double tolerance) {
		if (fieldpoints.isEmpty()) {
			return null;
		}
		
		// Λίστα για την αποθήκευση των ομάδων (clusters). Κάθε ομάδα είναι μια λίστα σημείων.
		List<Cluster> clusters = new ArrayList<>();

		// Προσωρινή λίστα σημείων προς επεξεργασία.
		List<FieldPoint> remainingPoints = new ArrayList<>(fieldpoints);

		// Επαναλαμβάνουμε μέχρι όλα τα σημεία να έχουν αντιστοιχηθεί σε μια ομάδα.
		while (!remainingPoints.isEmpty()) {
			// Ξεκινάμε μια νέα ομάδα με το πρώτο εναπομείναν σημείο.
			Cluster cluster=new Cluster();
			FieldPoint firstPoint = remainingPoints.get(0);
			cluster.points.add(firstPoint);
			cluster.x+=firstPoint.x;
			cluster.y+=firstPoint.y;
			cluster.counter++;
			
			List<FieldPoint> pointsInCurrentCluster = new ArrayList<>();
			pointsInCurrentCluster.add(firstPoint);
			
			// Βρίσκουμε άλλα σημεία που είναι αρκετά κοντά για να σχηματίσουν μια ομάδα.
			for (int i = 1; i < remainingPoints.size(); i++) {
				FieldPoint otherPoint = remainingPoints.get(i);
				if (cluster.getMedianPoint().distance(otherPoint) <= tolerance) {
					cluster.points.add(otherPoint);
					cluster.x+=otherPoint.x;
					cluster.y+=otherPoint.y;
					cluster.counter++;
					pointsInCurrentCluster.add(otherPoint);
				}
			}

			// Add the new cluster to our list of clusters.
			clusters.add(cluster);

			// Remove the points that have been clustered from the remainingPoints list.
			remainingPoints.removeAll(pointsInCurrentCluster);
		}
		
		// Find the largest cluster.
		Cluster largestCluster = clusters.stream().max(Comparator.comparingInt(c -> c.points.size())).orElse(new Cluster());
		
		paintLargestClusterPoints = largestCluster.points;
		
		// If no cluster is found (e.g., all points are outliers), return 0.
		if (largestCluster.counter==0) {
			return null;
		}

		double avgX = largestCluster.x / largestCluster.counter;
		double avgY = largestCluster.y / largestCluster.counter;

		// Create a FieldPoint for the average position.
		FieldPoint averageTargetPoint = new FieldPoint(avgX, avgY);


		return averageTargetPoint;
	}

	/**
	 * Υπολογίζει τις πληροφορίες βολής του όπλου.
	 * Αυτή η μέθοδος καλείται σε κάθε γύρο για να καθορίσει την ισχύ και τη γωνία του πυροβολισμού.
	 *
	 * @return Ένα αντικείμενο GunInformation που περιέχει την ισχύ και τη γωνία βολής,
	 * ή null αν ο στόχος δεν είναι διαθέσιμος.
	 */
	@Override
	public GunInformation getFiringInformation() {
		if (this.target == null || target.alive == false) {
			// Αν ο στόχος είναι νεκρός ή δεν έχει ορισθεί ακόμη επιστρέφει χωρίς
			// αποτέλεσμα.
			return null;
		}
		if (history.size() < info.getBestSituationSize()) {
			return null;
		}
		GunInformation gunInfo = new GunInformation();
		gunInfo.bulletPower = bulletPowerCalculator.calculate(_mineRobot, target);
		
		// Δημιουργία τρέχουσας κατάστασης για αναζήτηση
		Situation situation = new Situation();
		situation.distance = _mineRobot.distance(target);
		situation.velocity = target.velocity;
		situation.heading = target.heading;
		situation.deltaHeading=target.deltaHeading;
		situation.deltaVelocity=target.deltaVelocity;

		// Λήψη των καλύτερων καταστάσεων από το ιστορικό
		List<TargetMovement> selectedTargetMovement = getBestAngles(situation, this.info.getBestSituationSize());
		// Αφαίρεση όλων των πληροφοριών στόχευσης που βρίσκονται εκτός πεδίου μάχης.
		
		List<FieldPoint> fieldpoints = selectedTargetMovement.stream()
				.map(hitSit -> target.project(hitSit.movingDistance, target.heading+hitSit.movingAngleOffset))
				.filter(point -> !isOutsideOfBattlefield(point)).collect(Collectors.toList());
		if (fieldpoints.isEmpty()) {
			return null;
		}
		paintPreviousAttackingTarget = fieldpoints;
		// Υπολογισμός της τελικής γωνίας με βάση την ομαδοποίηση των σημείων
		FieldPoint shootingPoint = getFinalTargetingAngleByMode(fieldpoints, info.getClusterTolerance());
		if (shootingPoint==null ) { 
			return null;
		}
		paintShootingPoint=shootingPoint;
		
		gunInfo.shootingAngle = _mineRobot.getAngleTo(shootingPoint);
		return gunInfo;
	}

	/**
	 * Ελέγχει αν ένα σημείο βρίσκεται εκτός των ορίων του πεδίου μάχης.
	 * @param point Το σημείο προς έλεγχο.
	 * @return true αν το σημείο είναι εκτός ορίων, αλλιώς false.
	 */
	private boolean isOutsideOfBattlefield(FieldPoint point) {
		if (battleField == null) return false;
		return !battleField.contains(point);
	}

	@Override
	public String getName() {
		return "SAGun";
	}

	/**
	 * Σχεδιάζει οπτικά στοιχεία στο πεδίο μάχης για να βοηθήσει στην κατανόηση της στρατηγικής του όπλου.
	 * @param paint Το αντικείμενο Graphics2D για τη σχεδίαση.
	 */
	@Override
	public void onPaint(Graphics2D paint) {
		super.onPaint(paint);
		if (paintPreviousAttackingTarget == null) {
			return;
		}
		
		double distanceToTarget = _mineRobot.distance(target);

		// Σχεδιάζουμε τα σημεία των προηγούμενων επιθέσεων
		for (FieldPoint tempPoint : paintPreviousAttackingTarget) {
			if (paintLargestClusterPoints != null && paintLargestClusterPoints.contains(tempPoint)) {
				// Χρωματίζουμε το cluster που χρησιμοποιήθηκε για τον υπολογισμό με πράσινο
				paint.setColor(Color.GREEN);
			} else {
				// Χρωματίζουμε τα υπόλοιπα σημεία με γκρι
				paint.setColor(Color.GRAY);
			}
			paint.fillOval((int) tempPoint.x - 3, (int) tempPoint.y - 3, (int) 6, (int) 6);
		}

		// Σχεδιάζει ένα βέλος που δείχνει τη γωνία που επιλέχθηκε για βολή.
		// Σχεδίαση της επιλεγμένης γωνίας στόχευσης με κόκκινο βέλος
		paint.setColor(Color.RED);
		paint.fillOval((int) paintShootingPoint.x - 4, (int) paintShootingPoint.y - 4, (int) 8, (int) 8);
//		FieldPoint startPoint = _mineRobot.project(distanceToTarget / 4 - 20, paintShootingAngle);
//		FieldPoint endPoint = _mineRobot.project(distanceToTarget / 4 + 20, paintShootingAngle);
//
//		paint.setColor(Color.RED);
//		paint.setStroke(new java.awt.BasicStroke(2));
//		paint.drawLine((int) startPoint.x, (int) startPoint.y, (int) endPoint.x, (int) endPoint.y);
//		
//		// Προσθήκη κεφαλίδας βέλους
//		drawArrowHead(paint, startPoint.x, startPoint.y, endPoint.x, endPoint.y, 10, 10);
	} // end of onPaint(Graphics2D)

	/**
	 * Σχεδιάζει την κεφαλίδα ενός βέλους.
	 * @param paint  Το αντικείμενο Graphics2D.
	 * @param x1     Η x συντεταγμένη της αρχής του βέλους.
	 * @param y1     Η y συντεταγμένη της αρχής του βέλους.
	 * @param x2     Η x συντεταγμένη του τέλους του βέλους.
	 * @param y2     Η y συντεταγμένη του τέλους του βέλους.
	 * @param width  Το πλάτος της κεφαλίδας.
	 * @param height Το ύψος της κεφαλίδας.
	 */
	private void drawArrowHead(Graphics2D paint, double x1, double y1, double x2, double y2, int width, int height) {
		double dx = x2 - x1;
		double dy = y2 - y1;
		double angle = Math.atan2(dy, dx);
		java.awt.geom.AffineTransform at = java.awt.geom.AffineTransform.getTranslateInstance(x2, y2);
		at.rotate(angle - Math.PI / 2);

		java.awt.Polygon arrowHead = new java.awt.Polygon();
		arrowHead.addPoint(0, 0);
		arrowHead.addPoint(-width / 2, -height);
		arrowHead.addPoint(width / 2, -height);

		paint.fill(at.createTransformedShape(arrowHead));

	}

	/**
	 * Ρυθμίζει τα όρια του πεδίου μάχης, ώστε να γίνονται σωστοί έλεγχοι για σημεία εντός/εκτός.
	 * @param _battleField Το αντικείμενο Rectangle2D.Double που αντιπροσωπεύει
	 * το πεδίο μάχης.
	 */
	public void setBattleField(java.awt.geom.Rectangle2D.Double _battleField) {
		this.battleField = _battleField;

	}
	class Cluster {
		public List<FieldPoint> points=new ArrayList<FieldPoint>();
		public int counter=0;
		public double x=0;
		public double y=0;
		public FieldPoint getMedianPoint() {
			if (counter==0) {
				return new FieldPoint(0,0);
			}
			return new FieldPoint(x/((double)counter),y/((double)counter));
		}// end of getMedianPoint
	} // end of innter class Cluster
} // end of class SituationAnalyzerGun
