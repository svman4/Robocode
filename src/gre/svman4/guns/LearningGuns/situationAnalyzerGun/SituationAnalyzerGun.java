package gre.svman4.guns.LearningGuns.situationAnalyzerGun;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;

import gre.svman4.attack.Attack;
import gre.svman4.guns.GunInformation;
import gre.svman4.guns.ICalculateBulletPower;
import gre.svman4.guns.LearningGuns.LearningGun;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.IBattleStatusListener;
import gre.svman4.useful.RobotState;
import robocode.StatusEvent;

public class SituationAnalyzerGun extends LearningGun implements IBattleStatusListener {

	private ISituationAnalyzerInfo info;
	// Ουρά (Deque) για να αποθηκεύονται οι καταστάσεις με χρονολογική σειρά.
	// Χρησιμοποιείται για την εφαρμογή του χρονικού ορίου (history size).
	private static Deque<Situation> history = null;
	private ICalculateBulletPower bulletPowerCalculator;
	// TreeMap για την αποθήκευση των καταστάσεων με βάση το υπολογισμένο κλειδί.
	// Επιτρέπει την γρήγορη αναζήτηση των πιο κοντινών καταστάσεων.
	private static final TreeMap<Double, TargetMovement> situationMap = new TreeMap<>();

	private java.awt.geom.Rectangle2D.Double battleField;
	private List<FieldPoint> paintPreviousAttackingTarget;
	private Cluster paintlargestCluster;

	/**
	 * Κατασκευαστής της κλάσης SituationAnalyzerGun.
	 * * @param mineRobot Το αντικείμενο RobotState που αντιπροσωπεύει το δικό μας ρομπότ.
	 * @param info Το αντικείμενο πληροφοριών για τη ρύθμιση του όπλου.
	 * @param calculateBulletPower Η στρατηγική υπολογισμού της ισχύος της σφαίρας.
	 */
	public SituationAnalyzerGun(RobotState mineRobot, ISituationAnalyzerInfo info,
			ICalculateBulletPower calculateBulletPower) {
		super(mineRobot);
		bulletPowerCalculator = calculateBulletPower;
		this.info = info;
		history = new ArrayDeque<>(info.getHistorySize() + 1);

	} // end of constructor

	/**
	 * Υπολογίζει ένα αριθμητικό κλειδί για την κατάσταση, χρησιμοποιώντας
	 * σταθμισμένες παραμέτρους.
	 * * @param situation Η κατάσταση για την οποία υπολογίζεται το κλειδί.
	 * @return Ένα μοναδικό αριθμητικό κλειδί.
	 */
	private double calculateKey(Situation situation) {
		double distanceWeight = info.getDistanceWeight();
		double velocityWeight = info.getVelocityWeight();
		double headingWeight = info.getHeadingWeight();
		double deltaVelocityWeight = info.getDeltaVelocityWeight();
		double deltaHeadingWeight = info.getDeltaHeadingWeight();
		return situation.distance * distanceWeight + situation.velocity * velocityWeight
				+ situation.heading * headingWeight + situation.deltaVelocity * deltaVelocityWeight
				+ situation.deltaHeading * deltaHeadingWeight;
	} // end of calculateKey(Situation

	/**
	 * Επιστρέφει τις κοντινότερες γωνίες βολής με βάση την τρέχουσα κατάσταση.
	 *
	 * @param currentSituation Η τρέχουσα κατάσταση.
	 * @param count            Ο αριθμός των γωνιών που θέλουμε να επιστρέψει (π.χ.,
	 *                         50).
	 * @return Μια λίστα με τις πιο κοντινές γωνίες βολής.
	 */
	public List<TargetMovement> getBestAngles(Situation currentSituation, int count) {
		List<TargetMovement> bestAngles = new ArrayList<>();
		double currentKey = calculateKey(currentSituation);

		// Βρίσκουμε το πιο κοντινό κλειδί
		Double floorKey = situationMap.floorKey(currentKey);
		Double ceilingKey = situationMap.ceilingKey(currentKey);

		// Συλλέγουμε τους "κοντινούς" γείτονες, ξεκινώντας από τα πλησιέστερα κλειδιά.
		if (floorKey != null) {
			bestAngles.add(situationMap.get(floorKey));
		}
		if (ceilingKey != null
				&& (floorKey == null || Math.abs(ceilingKey - currentKey) < Math.abs(currentKey - floorKey))) {
			if (bestAngles.isEmpty() || !bestAngles.get(0).equals(situationMap.get(ceilingKey))) {
				bestAngles.add(situationMap.get(ceilingKey));
			}
		}

		// Επεκτείνουμε την αναζήτηση για να βρούμε τον επιθυμητό αριθμό γωνιών
		if (bestAngles.size() < count) {
			// Χρησιμοποιούμε tailMap και headMap για να πάρουμε τα υποσύνολα
			// των κλειδιών πάνω και κάτω από το τρέχον κλειδί.
			SortedMap<Double, TargetMovement> tail = situationMap.tailMap(currentKey);
			SortedMap<Double, TargetMovement> head = situationMap.headMap(currentKey, true);

			// Προσθέτουμε γωνίες από το "κεφάλι" (προηγούμενα κλειδιά)
			head.values().stream().collect(Collectors.toCollection(() -> bestAngles));

			// Προσθέτουμε γωνίες από την "ουρά" (επόμενα κλειδιά)
			tail.values().stream().collect(Collectors.toCollection(() -> bestAngles));
		}

		// Επιστρέφουμε τα πρώτα 'count' στοιχεία
		return bestAngles.stream().distinct().limit(count).collect(Collectors.toList());
	}

	/**
	 * Προσθέτει μια νέα κατάσταση και την αντίστοιχη κίνηση του στόχου στο ιστορικό.
	 * @param situation Η κατάσταση του πεδίου μάχης.
	 * @param hitSit Η κίνηση του στόχου τη στιγμή της βολής.
	 */
	public void addSituation(Situation situation, TargetMovement hitSit) {
		// 1. Δημιουργία κλειδιού για την τρέχουσα κατάσταση
		double key = calculateKey(situation);

		// 2. Προσθήκη της κατάστασης στην ουρά του ιστορικού.
		history.addLast(situation);
		// 3. Προσθήκη του κλειδιού και της γωνίας στο TreeMap για μελλοντική χρήση.
		situationMap.put(key, hitSit);

		// 4. Έλεγχος μεγέθους και αφαίρεση της παλαιότερης κατάστασης αν το ιστορικό έχει ξεπεράσει το όριό του.
		if (history.size() > info.getHistorySize()) {
			Situation oldSituation = history.removeFirst();
			double oldKey = calculateKey(oldSituation);
			situationMap.remove(oldKey);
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
		situation.deltaHeading = attack.targetRobot.deltaHeading;
		situation.deltaVelocity = attack.targetRobot.deltaVelocity;
		situation.velocity = attack.targetRobot.velocity;

		// Υπολογισμός των χαρακτηριστικών της επιτυχημένης βολής
		double targetMovingDistance = attack.targetLog.robotPoint.distance(attack.hitTargetLog.robotPoint);
		double targetMovingAngle = attack.targetLog.robotPoint.getAngleTo(attack.hitTargetLog.robotPoint);
		TargetMovement targetMovement = new TargetMovement();
		targetMovement.movingDistance = targetMovingDistance;
		targetMovement.movingAngle = targetMovingAngle-situation.heading;

		// Προσθήκη της κατάστασης στο ιστορικό
		addSituation(situation, targetMovement);
	} // end of onNewLearningAttackFound

	@Override
	public void onNewTurnEvent(StatusEvent event) {
		return;
	}

	/**
	 * Υπολογίζει την τελική γωνία στόχευσης με βάση την ομαδοποίηση των σημείων (clustering).
	 * @param currentSituation Η τρέχουσα κατάσταση του πεδίου μάχης.
	 * @param count Ο αριθμός των γωνιών προς εξέταση.
	 * @param tolerance Η ανοχή για την ομαδοποίηση των σημείων.
	 * @param fieldpoints Μια λίστα με τα σημεία στόχευσης.
	 * @return Η τελική γωνία στόχευσης.
	 */
	public double getFinalTargetingAngleByMode(Situation currentSituation, int count, double tolerance,
			List<FieldPoint> fieldpoints) {
		if (fieldpoints.isEmpty()) {
			return 0;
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
			// Βρίσκουμε άλλα σημεία που είναι αρκετά κοντά για να σχηματίσουν μια ομάδα.
			// We use an index-based loop to safely remove elements.
			for (int i = 1; i < remainingPoints.size(); i++) {
				FieldPoint otherPoint = remainingPoints.get(i);
				// A simple way to check proximity: distance to the first point of the cluster.
				// For more robustness, one could check the distance to the cluster's average
				// point.
				if (cluster.getMedianPoint().distance(otherPoint) <= tolerance) {
					cluster.points.add(otherPoint);
					cluster.x+=otherPoint.x;
					cluster.y+=otherPoint.y;
					cluster.counter++;
				}
			}

			// Add the new cluster to our list of clusters.
			clusters.add(cluster);

			// Remove the points that have been clustered from the remainingPoints list.
			remainingPoints.removeAll(cluster.points);
		}
		System.out.println("Clusters: "+clusters.size()+"points: "+fieldpoints.size());
		// Find the largest cluster.
		Cluster largestCluster = clusters.stream().max(Comparator.comparingInt(c -> c.points.size()) ).orElse(new Cluster());
		
		paintlargestCluster=largestCluster;
		// If no cluster is found (e.g., all points are outliers), return 0.
		if (largestCluster.counter==0) {
			return 0;
		}


		double avgX = largestCluster.x / largestCluster.counter;
		double avgY = largestCluster.y / largestCluster.counter;

		// Create a FieldPoint for the average position.
		FieldPoint averageTargetPoint = new FieldPoint(avgX, avgY);

		// Calculate the final targeting angle.
		// The angle is from our robot to the average point of the cluster.
		return _mineRobot.getAngleTo(averageTargetPoint);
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
		if (history.size()<info.getBestAnglesSize()) {
			return null;
		}
		GunInformation gunInfo = new GunInformation();
		gunInfo.bulletPower = bulletPowerCalculator.calculate(_mineRobot, target);
		
		// Δημιουργία τρέχουσας κατάστασης για αναζήτηση
		Situation situation = new Situation();
		situation.distance = _mineRobot.distance(target);
		situation.velocity = target.velocity;
		situation.heading = target.heading;

		// Λήψη των καλύτερων καταστάσεων από το ιστορικό
		List<TargetMovement> selectedTargetMovement = getBestAngles(situation, this.info.getBestAnglesSize());
		// Αφαίρεση όλων των πληροφοριών στόχευσης που βρίσκονται εκτός πεδίου μάχης.
		
		List<FieldPoint> fieldpoints = selectedTargetMovement.stream()
				.map(hitSit -> target.project(hitSit.movingDistance, hitSit.movingAngle+target.heading))
				.filter(point -> isOutsideOfBattlefield(point) == false).collect(Collectors.toList());
		if (fieldpoints.isEmpty()) {
			return null;
		}
		paintPreviousAttackingTarget = fieldpoints;
		// Υπολογισμός της τελικής γωνίας με βάση την ομαδοποίηση των σημείων
		double angle = getFinalTargetingAngleByMode(situation, info.getBestAnglesSize(), info.getClusterTolerance(), fieldpoints);

		
		
		gunInfo.shootingAngle = angle;
		return gunInfo;
	}

	/**
	 * Ελέγχει αν ένα σημείο βρίσκεται εκτός των ορίων του πεδίου μάχης.
	 * * @param point Το σημείο προς έλεγχο.
	 * @return true αν το σημείο είναι εκτός ορίων, αλλιώς false.
	 */
	private boolean isOutsideOfBattlefield(FieldPoint point) {
		if (!battleField.contains(point))
			return true;
		else
			return false;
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

		// Βρίσκουμε το μεγαλύτερο cluster για να το χρωματίσουμε διαφορετικά
		
		double distanceToTarget=_mineRobot.distance(target);
		// Σχεδιάζουμε τα σημεία των προηγούμενων επιθέσεων
		for (FieldPoint tempPoint : paintPreviousAttackingTarget) {
			if (paintlargestCluster.points.contains(tempPoint)) {
				// Χρωματίζουμε το cluster που χρησιμοποιήθηκε για τον υπολογισμό με πράσινο
				paint.setColor(Color.GREEN);
			} else {
				// Χρωματίζουμε τα υπόλοιπα σημεία με γκρι
				paint.setColor(Color.GRAY);
			}
			paint.drawOval((int) tempPoint.x - 10, (int) tempPoint.y - 10, (int) 20, (int) 20);
		}

		// Σχεδιάζει ένα βέλος που δείχνει τη γωνία που επιλέχθηκε για βολή.
		// Σχεδίαση της επιλεγμένης γωνίας στόχευσης με κόκκινο βέλος
		FieldPoint startPoint = target.project(0,0);
		FieldPoint endPoint = paintlargestCluster.getMedianPoint();

		paint.setColor(Color.RED);
		paint.setStroke(new java.awt.BasicStroke(2));
		paint.drawLine((int) startPoint.x, (int) startPoint.y, (int) endPoint.x, (int) endPoint.y);

		// Προσθήκη κεφαλίδας βέλους
		drawArrowHead(paint, startPoint.x, startPoint.y, endPoint.x, endPoint.y, 10, 10);

	} // end of onPaint(Graphics2D)

	

	/**
	 * Σχεδιάζει την κεφαλίδα ενός βέλους.
	 * 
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
