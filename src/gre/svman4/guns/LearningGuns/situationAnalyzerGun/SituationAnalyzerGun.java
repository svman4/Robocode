package gre.svman4.guns.LearningGuns.situationAnalyzerGun;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayDeque;
import java.util.ArrayList;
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
	private static Deque<Situation> history = null;
	private ICalculateBulletPower bulletPowerCalculator;
	private static final TreeMap<Double, HitSituation> situationMap = new TreeMap<>();

	private double paintShootingAngle = 0;
	private java.awt.geom.Rectangle2D.Double battleField;
	private List<FieldPoint> paintPreviousAttackingTarget;

	public SituationAnalyzerGun(RobotState mineRobot, ISituationAnalyzerInfo info,
			ICalculateBulletPower calculateBulletPower) {
		super(mineRobot);
		bulletPowerCalculator = calculateBulletPower;
		this.info = info;
		history = new ArrayDeque<>(info.getHistorySize() + 1);

	} // end of constructor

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
	 * @param count            Ο αριθμός των γωνιών που θέλουμε να επιστρέψει (π.χ.,
	 *                         50).
	 * @return Μια λίστα με τις πιο κοντινές γωνίες βολής.
	 */
	public List<HitSituation> getBestAngles(Situation currentSituation, int count) {
		List<HitSituation> bestAngles = new ArrayList<>();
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
			SortedMap<Double, HitSituation> tail = situationMap.tailMap(currentKey);
			SortedMap<Double, HitSituation> head = situationMap.headMap(currentKey, true);

			// Προσθέτουμε γωνίες από το "κεφάλι" (προηγούμενα κλειδιά)
			head.values().stream().collect(Collectors.toCollection(() -> bestAngles));

			// Προσθέτουμε γωνίες από την "ουρά" (επόμενα κλειδιά)
			tail.values().stream().collect(Collectors.toCollection(() -> bestAngles));
		}

		// Επιστρέφουμε τα πρώτα 'count' στοιχεία
		return bestAngles.stream().distinct().limit(count).collect(Collectors.toList());
	}

	public void addSituation(Situation situation, HitSituation hitSit) {
		// 1. Δημιουργία κλειδιού για την τρέχουσα κατάσταση
		double key = calculateKey(situation);

		// 2. Προσθήκη της κατάστασης στην ουρά
		history.addLast(situation);
		// 3. Προσθήκη του κλειδιού και της γωνίας στο TreeMap
		situationMap.put(key, hitSit);

		// 4. Έλεγχος μεγέθους και αφαίρεση παλαιότερης
		if (history.size() > info.getHistorySize()) {
			Situation oldSituation = history.removeFirst();
			double oldKey = calculateKey(oldSituation);
			situationMap.remove(oldKey);
		}
	} // end of addSituation(Situation,double)

	@Override
	public void onNewLearningAttackFound(Attack attack) {
		Situation situation = new Situation();
		situation.distance = attack.shooterLog.robotPoint.distance(attack.targetLog.robotPoint);
		situation.heading = attack.targetRobot.heading;
		situation.deltaHeading = attack.targetRobot.deltaHeading;
		situation.deltaVelocity = attack.targetRobot.deltaVelocity;
		situation.velocity = attack.targetRobot.velocity;

		double targetMovingDistance = attack.targetLog.robotPoint.distance(attack.hitTargetLog.robotPoint);
		double targetMovingAngle = attack.targetLog.robotPoint.getAngleTo(attack.hitTargetLog.robotPoint);
		HitSituation hitSit = new HitSituation();
		hitSit.movingDistance = targetMovingDistance;
		hitSit.movingAngle = targetMovingAngle;

		addSituation(situation, hitSit);
	} // end of onNewLearningAttackFound

	@Override
	public void onNewTurnEvent(StatusEvent event) {
		return;
	}

	public double getFinalTargetingAngleByMode(Situation currentSituation, int count, double tolerance,
			List<FieldPoint> fieldpoints) {
		if (fieldpoints.isEmpty()) {
			return 0;
		}

		// List for storing the identified clusters. Each cluster is a list of points.
		List<List<FieldPoint>> clusters = new ArrayList<>();

		// Temporary list of points to be processed.
		List<FieldPoint> remainingPoints = new ArrayList<>(fieldpoints);

		// Iterate until all points are assigned to a cluster.
		while (!remainingPoints.isEmpty()) {
			// Start a new cluster with the first remaining point.
			List<FieldPoint> currentCluster = new ArrayList<>();
			FieldPoint firstPoint = remainingPoints.get(0);
			currentCluster.add(firstPoint);

			// Find other points that are close enough to form a cluster.
			// We use an index-based loop to safely remove elements.
			for (int i = 1; i < remainingPoints.size(); i++) {
				FieldPoint otherPoint = remainingPoints.get(i);
				// A simple way to check proximity: distance to the first point of the cluster.
				// For more robustness, one could check the distance to the cluster's average
				// point.
				if (firstPoint.distance(otherPoint) <= tolerance) {
					currentCluster.add(otherPoint);
				}
			}

			// Add the new cluster to our list of clusters.
			clusters.add(currentCluster);

			// Remove the points that have been clustered from the remainingPoints list.
			remainingPoints.removeAll(currentCluster);
		}

		// Find the largest cluster.
		List<FieldPoint> largestCluster = clusters.stream().max(java.util.Comparator.comparingInt(List::size))
				.orElse(new ArrayList<>());

		// If no cluster is found (e.g., all points are outliers), return 0.
		if (largestCluster.isEmpty()) {
			return 0;
		}

		// Calculate the average point of the largest cluster.
		double sumX = 0;
		double sumY = 0;
		for (FieldPoint point : largestCluster) {
			sumX += point.x;
			sumY += point.y;
		}
		double avgX = sumX / largestCluster.size();
		double avgY = sumY / largestCluster.size();

		// Create a FieldPoint for the average position.
		FieldPoint averageTargetPoint = new FieldPoint(avgX, avgY);

		// Calculate the final targeting angle.
		// The angle is from our robot to the average point of the cluster.
		return _mineRobot.getAngleTo(averageTargetPoint);
	}

	@Override
	public GunInformation getFiringInformation() {
		if (this.target == null || target.alive == false) {
			// Αν ο στόχος είναι νεκρός ή δεν έχει ορισθεί ακόμη επιστρέφει χωρίς
			// αποτέλεσμα.
			return null;
		}
		GunInformation gunInfo = new GunInformation();
		gunInfo.bulletPower = bulletPowerCalculator.calculate(_mineRobot, target);
		Situation situation = new Situation();
		situation.distance = _mineRobot.distance(target);
		situation.velocity = target.velocity;
		situation.heading = target.heading;

		List<HitSituation> bestHit = getBestAngles(situation, this.info.getBestAnglesSize());
		// Αφαίρεση όλων των πληροφοριών στόχευσης που βρίσκονται εκτός πεδίου μάχης.
		bestHit.removeIf((hitbox -> isOutsideOfBattlefield(hitbox) == true));

		List<FieldPoint> fieldpoints = bestHit.stream()
				.map(hitSit -> target.project(hitSit.movingDistance, hitSit.movingAngle))
				.filter(point -> isOutsideOfBattlefield(point) == false).collect(Collectors.toList());

		paintPreviousAttackingTarget = fieldpoints;
		double angle = getFinalTargetingAngleByMode(situation, info.getBestAnglesSize(), 0.01, fieldpoints);

		
		paintShootingAngle = angle;
		gunInfo.shootingAngle = angle;
		return gunInfo;
	}

	private boolean isOutsideOfBattlefield(FieldPoint point) {
		if (!battleField.contains(point))
			return true;
		else
			return false;
	}

	private boolean isOutsideOfBattlefield(HitSituation hitbox) {
		FieldPoint tempPoint = target.project(hitbox.movingDistance, hitbox.movingAngle);
		return isOutsideOfBattlefield(tempPoint);

	} // end of isOutsideOfBattleField

	@Override
	public String getName() {
		return "SAGun";
	}

	@Override
	public void onPaint(Graphics2D paint) {
		super.onPaint(paint);
		if (paintPreviousAttackingTarget == null) {
			return;
		}
		paint.setColor(Color.GRAY);
		double distanceToTarget = _mineRobot.distance(target);

		for (FieldPoint tempPoint : paintPreviousAttackingTarget) {

			paint.drawOval((int) tempPoint.x - 10, (int) tempPoint.y - 10, (int) 20, (int) 20);
		}

		// Σχεδιάζει ένα βέλος που δείχνει τη γωνία που επιλέχθηκε για βολή.

		// Σχεδίαση της επιλεγμένης γωνίας στόχευσης με κόκκινο βέλος

		FieldPoint startPoint = _mineRobot.project(distanceToTarget / 4 - 20, paintShootingAngle);
		FieldPoint endPoint = _mineRobot.project(distanceToTarget / 4 + 20, paintShootingAngle);

		paint.setColor(Color.RED);
		paint.setStroke(new java.awt.BasicStroke(2));
		paint.drawLine((int) startPoint.x, (int) startPoint.y, (int) endPoint.x, (int) endPoint.y);

		// Προσθήκη κεφαλίδας βέλους
		drawArrowHead(paint, startPoint.x, startPoint.y, endPoint.x, endPoint.y, 10, 10);

	} // end of onPaint(Graphics2D)

	/**
	 * Σχεδιάζει την κεφαλίδα ενός βέλους.
	 * 
	 * @param paint  Το αντικείμενο Graphics2D.
	 * @param x1     Η x συντεταγμένη της αρχής του βέλους.
	 * @param y1     Η y συντεταγμένη της αρχής του βέλους.
	 * @param x2     Η x συντεταγμένη του τέλους του βέλους.
	 * @param y2     Η y συντεταγμένη του τέλους του βέλους.
	 * @param width  Το πλάτος της κεφαλίδας.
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

	public void setBattleField(java.awt.geom.Rectangle2D.Double _battleField) {
		this.battleField = _battleField;

	}
} // end of class SituationAnalyzerGun
