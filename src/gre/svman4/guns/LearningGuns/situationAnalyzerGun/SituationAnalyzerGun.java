package gre.svman4.guns.LearningGuns.situationAnalyzerGun;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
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
	private static final TreeMap<Double, Double> situationMap = new TreeMap<>();
	private List<Double> paintBestAngles;
private double paintOffsetAngle=0;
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
		return situation.distance * distanceWeight + situation.velocity * velocityWeight
				+ situation.heading * headingWeight;
	} // end of calculateKey(Situation
	/**
     * Επιστρέφει τις κοντινότερες γωνίες βολής με βάση την τρέχουσα κατάσταση.
     *
     * @param currentSituation Η τρέχουσα κατάσταση.
     * @param count Ο αριθμός των γωνιών που θέλουμε να επιστρέψει (π.χ., 50).
     * @return Μια λίστα με τις πιο κοντινές γωνίες βολής.
     */
    public List<Double> getBestAngles(Situation currentSituation, int count) {
        List<Double> bestAngles = new ArrayList<>();
        double currentKey = calculateKey(currentSituation);

        // Βρίσκουμε το πιο κοντινό κλειδί
        Double floorKey = situationMap.floorKey(currentKey);
        Double ceilingKey = situationMap.ceilingKey(currentKey);

        // Συλλέγουμε τους "κοντινούς" γείτονες, ξεκινώντας από τα πλησιέστερα κλειδιά.
        if (floorKey != null) {
            bestAngles.add(situationMap.get(floorKey));
        }
        if (ceilingKey != null && (floorKey == null || Math.abs(ceilingKey - currentKey) < Math.abs(currentKey - floorKey))) {
            if (bestAngles.isEmpty() || !bestAngles.get(0).equals(situationMap.get(ceilingKey))) {
                bestAngles.add(situationMap.get(ceilingKey));
            }
        }

        // Επεκτείνουμε την αναζήτηση για να βρούμε τον επιθυμητό αριθμό γωνιών
        if (bestAngles.size() < count) {
            SortedMap<Double, Double> tail = situationMap.tailMap(currentKey);
            SortedMap<Double, Double> head = situationMap.headMap(currentKey, true);
            
            // Προσθέτουμε γωνίες από το "κεφάλι" (προηγούμενα κλειδιά)
            head.values().stream().collect(Collectors.toCollection(() -> bestAngles));

            // Προσθέτουμε γωνίες από την "ουρά" (επόμενα κλειδιά)
            tail.values().stream().collect(Collectors.toCollection(() -> bestAngles));
        }
        
        // Επιστρέφουμε τα πρώτα 'count' στοιχεία
        return bestAngles.stream().distinct().limit(count).collect(Collectors.toList());
    }
	public void addSituation(Situation situation, double bestGunAngle) {
		// 1. Δημιουργία κλειδιού για την τρέχουσα κατάσταση
		double key = calculateKey(situation);

		// 2. Προσθήκη της κατάστασης στην ουρά
		history.addLast(situation);
		// 3. Προσθήκη του κλειδιού και της γωνίας στο TreeMap
		situationMap.put(key, bestGunAngle);

		// 4. Έλεγχος μεγέθους και αφαίρεση παλαιότερης
		if (history.size() > info.getHistorySize()) {
			Situation oldSituation = history.removeFirst();
			double oldKey = calculateKey(oldSituation);
			situationMap.remove(oldKey);
		}
	} // end of addSituation(Situation,double)

	@Override
	public void onNewLearningAttackFound(Attack attack) {
		Situation situation=new Situation();
		situation.distance=attack.shooterLog.robotPoint.distance(attack.targetLog.robotPoint);
		situation.heading=attack.targetRobot.heading;
		situation.velocity=attack.targetRobot.velocity;
		
		double shootingAngleOffset=attack.shooterLog.robotPoint.getAngleTo(attack.hitTargetLog.robotPoint)-
				attack.shooterLog.robotPoint.getAngleTo(attack.targetLog.robotPoint);
		addSituation(situation, shootingAngleOffset);
	} // end of onNewLearningAttackFound

	@Override
	public void onNewTurnEvent(StatusEvent event) {
		return;
	}
	/**
     * Υπολογίζει την τελική γωνία βολής χρησιμοποιώντας τον αλγόριθμο της "clustering mode".
     * Εντοπίζει την ομάδα γωνιών που εμφανίζεται πιο συχνά και επιστρέφει τον μέσο όρο τους.
     *
     * @param currentSituation Η τρέχουσα κατάσταση.
     * @param count Ο αριθμός των γωνιών που θα χρησιμοποιηθούν (π.χ., 50).
     * @param tolerance Η ανοχή για την ομαδοποίηση των γωνιών (π.χ., 0.01 radians).
     * @return Η τελική γωνία βολής με βάση την πιο συχνή ομάδα.
     */
    public double getFinalTargetingAngleByMode(Situation currentSituation, int count, double tolerance,List<Double> angles) {
        
        
        if (angles.isEmpty()) {
            return 0;
        }
        
        Collections.sort(angles);
        
        List<List<Double>> clusters = new ArrayList<>();
        
        if (!angles.isEmpty()) {
            List<Double> currentCluster = new ArrayList<>();
            currentCluster.add(angles.get(0));
            clusters.add(currentCluster);

            for (int i = 1; i < angles.size(); i++) {
                if (Math.abs(angles.get(i) - angles.get(i-1)) < tolerance) {
                    currentCluster.add(angles.get(i));
                } else {
                    currentCluster = new ArrayList<>();
                    currentCluster.add(angles.get(i));
                    clusters.add(currentCluster);
                }
            }
        }
        
        // Βρίσκουμε την ομάδα με το μεγαλύτερο μέγεθος
        List<Double> largestCluster = new ArrayList<>();
        for (List<Double> cluster : clusters) {
            if (cluster.size() > largestCluster.size()) {
                largestCluster = cluster;
            }
        }
        
        // Υπολογίζουμε τον μέσο όρο της μεγαλύτερης ομάδας
        if (!largestCluster.isEmpty()) {
            double sum = 0;
            for (double angle : largestCluster) {
                sum += angle;
            }
            return sum / largestCluster.size();
        }
        
        // Αν δεν βρεθεί καμία ομάδα, επιστρέφουμε τον μέσο όρο όλων των γωνιών ως fallback
        return angles.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }
	@Override
	public GunInformation getFiringInformation() {
		if (this.target == null || target.alive == false) {
			// Αν ο στόχος είναι νεκρός ή δεν έχει ορισθεί ακόμη επιστρέφει χωρίς
			// αποτέλεσμα.
			return null;
		}
		GunInformation info = new GunInformation();
		info.bulletPower = bulletPowerCalculator.calculate(_mineRobot, target);
		Situation situation=new Situation();
		situation.distance=_mineRobot.distance(target);
		situation.velocity=target.velocity;
		situation.heading=target.heading;
		
		List<Double> bestAngles = getBestAngles(situation,this.info.getBestAnglesSize());
		paintBestAngles=bestAngles;
		double finalOffsetAngle=getFinalTargetingAngleByMode(situation,this.info.getBestAnglesSize(),0.01,bestAngles);
		paintOffsetAngle=finalOffsetAngle;
		
		
		double angle = _mineRobot.getAngleTo(target)+finalOffsetAngle;
		info.shootingAngle = angle;
		return info;
	}

	@Override
	public String getName() {
		return "SAGun";
	}

	@Override
	public void onPaint(Graphics2D paint) {
		super.onPaint(paint);
		if(paintBestAngles==null ) { 
			return;
		}
		paint.setColor(Color.GRAY);
		double distanceToTarget=_mineRobot.distance(target);
		double angleToTarget=_mineRobot.getAngleTo(target);
		for (double angleOffset : paintBestAngles) {
			
			FieldPoint tempPoint = _mineRobot.project(distanceToTarget/2, angleToTarget+angleOffset);
			paint.drawLine((int) _mineRobot.x,(int)_mineRobot.y , (int)tempPoint.x,(int)tempPoint.y);
		}
		
		// Σχεδιάζει ένα βέλος που δείχνει τη γωνία που επιλέχθηκε για βολή.

	    // Σχεδίαση της επιλεγμένης γωνίας στόχευσης με κόκκινο βέλος
		double shootingAngle=angleToTarget+paintOffsetAngle;
		
	    FieldPoint startPoint = _mineRobot.project(distanceToTarget/4 - 20, shootingAngle);
	    FieldPoint endPoint = _mineRobot.project(distanceToTarget/4 + 20, shootingAngle);
	    
	    paint.setColor(Color.RED);
	    paint.setStroke(new java.awt.BasicStroke(2));
	    paint.drawLine((int) startPoint.x, (int) startPoint.y, (int) endPoint.x, (int) endPoint.y);
	    
	    // Προσθήκη κεφαλίδας βέλους
	    drawArrowHead(paint, startPoint.x, startPoint.y, endPoint.x, endPoint.y, 10, 10);

	} // end of onPaint(Graphics2D)
	/**
	 * Σχεδιάζει την κεφαλίδα ενός βέλους.
	 * 
	 * @param paint      Το αντικείμενο Graphics2D.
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
} // end of class SituationAnalyzerGun
