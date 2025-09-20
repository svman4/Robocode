/**
 * Feb 7, 2016 - 11:29:05 PM
 *
 */
package gre.svman4.guns.LearningGuns.guessFactorGun;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.HashMap;

import gre.svman4.attack.Attack;
import gre.svman4.attack.AttackLog;
import gre.svman4.guns.GunInformation;
import gre.svman4.guns.ICalculateBulletPower;
import gre.svman4.guns.NewTargetEvent;
import gre.svman4.guns.LearningGuns.LearningGun;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.MotionState;
import gre.svman4.useful.RobotState;
import robocode.Rules;
import robocode.StatusEvent;
import robocode.util.Utils;

/**
 * <p>
 * Όπλο που κρατάει στοιχεία σχετικά με την κίνηση του αντιπάλου ώστε να έχει
 * καλύτερη πιθανότητα επιτυχής στόχευσης του.
 * </p>
 *
 * <p>
 * Μπορεί να εκπαιδευτεί μέσω της learn(Attack) και να προσαρμόζει την επίθεση
 * του στο συγκεκριμμένο αντίπαλο.
 * </p>
 *
 * <p>
 * Κρατάει όλα τα απαραίτητα στοιχεία που χρειάζεται στην enemies μέσα σε
 * κλάσσεις EnemyInfo.
 * </p>
 *
 * <p>
 * Οταν ζητηθεί νέα γωνία στόχευσης ανακτά τις πληροφορίες στόχευσης για τον
 * συγκεκριμμένο αντίπαλο, υπολογίζει την γωνία στόχευσης και την δύναμη της
 * επίθεσης ανάλογα με τις συνθήκες .
 * </p>
 *
 * <p>
 * Το όπλο χρησιμοποιεί τις τεχνικές:
 * </p>
 *
 * <ul>
 * <li>
 * <p>
 * <strong>bin smoothing</strong><br>
 * <a href="http://robowiki.net/wiki/Bin_Smoothing">Δες σχετικές πληροφορίες στο
 * robowiki.net</a><br>
 * Με την τεχνική αυτή το αποτέλεσμα της εικονικής επίθεσης που ολοκληρώθηκε δεν
 * αποδίδεται μόνο σε μια συγκεκριμμένη γωνία αλλά σε μικρότερο βαθμό και στις
 * γύρω κάνοντας έτσι το πρόγραμμα να συγχωρει (ως ένα βαθμό) τα σφάλματα που
 * έχουν προκύψει απο το radar και απο το κώδικα γενικότερα.
 * </p>
 * </li>
 * <li><strong>Κυλιώμενοι μέσοι (RollingAverage)</strong>
 * <a href="http://robowiki.net/wiki/Rolling_Averages">Δες σχετικές πληροφορίες
 * στο robowiki.net</a><br>
 * Η χρήση των κυλιωμένων μέσων επιτρέπει στο robot μας να έχει προσαρμόζεται
 * ευκόλοτερα στην τακτική του αντιπάλου και περισσότερο στην αλλαγή τακτικής
 * απο τον αντίπαλο.</li>
 * </ul>
 *
 * <h1 style="text-align: center;"><span style=
 * "font-size:36px;">Ιστορικό</span></h1>
 *
 * <ul>
 * <li>06-03-2021 Εισαγωγή βάρους εκπαίδευσης ανάλογα με τον αν η επίθεση ήταν
 * εικονική ή πραγματική
 * <ul>
 * <li>Η στόχευση επηρρεάζεται:</li>
 * <ul>
 * <li>Από την απόσταση του αντιπάλου</li>
 * <li>Από την ταχύτητα</li>
 * <li>Από την σχετική παράλληλη απόσταση του robot προς το δικό μας robot.</li>
 * </ul>
 * 
 * </ul>
 * <li>24-02-2016 Αλλαγή στη δομή κώδικα όπως και στη δομή των package.
 * <ul>
 * <li>Πλέον το GuessFactorGun επεκτείνει την LearnGun (όπλα που μπορούν να
 * προσαρμοστούν στον αντίπαλο)<br>
 * Χρησιμοποιεί την Learn(Attack) για την προσαρμογή.</li>
 * <li>Δημιουργία της EnemyInfo<br>
 * Αποθηκεύει στατιστικά που θα βοηθήσουν στην μετέπειτα επιτυχημένη στόχευση
 * του αντιπάλου.</li>
 * <li>Δημιουργία της&nbsp;enemies (HashMap&lt;String, EnemyInfo&gt; &nbsp;που
 * περιέχει τις πληροφορίες για τον κάθε αντίπαλο.</li>
 * <li>Επανασχεδίαση της getFiringInfo.<br>
 * Ανακτά τα δεδομένα που αφορούν τον αντίπαλο (_target) απο την enemies.</li>
 * <li>Για το segmentation χρησιμοποιεί τα παρακάτω:
 * <ul>
 * <li>Απόσταση μεταξύ επιθέμενου και στόχου</li>
 * <li>Απόσταση στόχου απο τον τοίχο.</li>
 * <li>Ταχύτητα αντιπάλου.</li>
 * </ul>
 * </li>
 * </ul>
 * </li>
 * <li>13-02-2016 Τοποθέτηση τμηματοποίησης (segmentation) για ανάλυση
 * της&nbsp;κίνησης του αντιπάλου ανάλογα με τις συνθήκες που επικρατούν
 * στο&nbsp;πεδίο.</li>
 * <li>09-02-2016 Τοποθέτηση Κυλιώμενων μέσων (Rolling average) για ευκολότερη
 * προσαρμογή στην τακτική του αντιπάλου και bin smoothing.</li>
 * <li>07-02-2016 Αρχική υλοποίηση του όπλου</li>
 * </ul>
 *
 * <p style="text-align: center;">
 * <span style="font-size:36px;">Βελτιώσεις</span>
 * </p>
 *
 * <ul>
 * <li>Βελτιστοποίηση segmentation.
 * <ul>
 * <li>Χρήση μερικών από τα παρακάτω segmentation
 * <ol>
 * <li>Target Lateral Velocity<br>
 * enemy.getVelocity() * Math.sin(enemy.getHeadingRadians() -
 * enemyAbsoluteBearing);<br>
 * latVelIndex=(int)(lateralVelocity / 3);</li>
 * <li>Change On Target Heading</li>
 * <li>Bullet Power</li>
 * <li>Move times<br>
 * Times is counted from last stop time to current time.<br>
 * if(enemyVelocity==0) moveTimes=0; else moveTimes++;<br>
 * moveTimesIndex = Math.min(9, moveTimes/5)</li>
 * <li>Place on battleship
 * <ul>
 * <li>OnCenter</li>
 * <li>NearWall</li>
 * <li>NearCorner</li>
 * </ul>
 * </li>
 * </ol>
 * </li>
 * </ul>
 * </li>
 * </ul>
 *
 *
 *
 * @author svman4
 */
public class GuessFactorGun extends LearningGun {

	/**
	 * Περιέχονται όλες οι πληροφορίες στόχευσης για κάθε αντίπαλο που έχει. για να
	 * υπάρχουν στοιχεία γι αυτόν τον αντίπαλο θα πρέπει το όπλο να έχει εκπαιδευτεί
	 * τουλάχιστον μια φορά.
	 */
	private static final HashMap<String, EnemyInfo> enemies = new HashMap<String, EnemyInfo>();
	/**
	 * Το πεδίο μάχης.
	 */
	private Rectangle2D.Double _battlefield;
	/**
	 * Υπολογίζει τη δύναμη της σφαίρας.
	 */
	private ICalculateBulletPower bulletPowerCalculator;
	private IGuessFactorGunInfo guessFactorInfo;

	public GuessFactorGun(IGuessFactorGunInfo info, RobotState mineRobot, ICalculateBulletPower calculateBulletPower) {
		super(mineRobot);
		guessFactorInfo = info;
		_mineRobot = mineRobot;
		this.bulletPowerCalculator = calculateBulletPower;
	} // end of constructor(Robotstate,CalculateBulletPower)

	/**
	 * Υπολογίζει την απόσταση από το σημείο σύγκρουσης του αντιπάλου στο τοίχο, αν
	 * συνεχίσει την πορεία που έχει.
	 */
	@SuppressWarnings("unused")
	private double calculateTargetDistanceFromWall(MotionState target) {
		if (target.velocity == 0) {
			return 2000;
		}
		FieldPoint temp;
		int i = 0;
		do {
			i++;
			temp = target.project(i * target.velocity, target.heading);
		} while (_battlefield.contains(temp));
		// Θα βγει όταν βρεθεί το σημείο που το target βγαίνει εκτός των ορίων του
		// πεδίου βολής.
		return Math.abs((i - 1) * target.velocity);
	} // end of calculateTargetDistanceFromWall(MotionState)

	@Override
	public GunInformation getFiringInformation() {
		if (this.target == null || target.alive == false) {
			// Αν ο στόχος είναι νεκρός ή δεν έχει ορισθεί ακόμη επιστρέφει χωρίς
			// αποτέλεσμα.
			return null;
		}
		// Επιστρέφει τις πληροφορίες που υπάρχουν για το στόχο.
		EnemyInfo info = enemies.get(target.name);

		if (info == null) {
			// Αν δεν υπάρχει ο αντίπαλος, τότε τον εισάγει και επιστρέφει τις
			// πληροφορίες.
			// Προστασία σε περίπτωση που δεν έχει εισαχθεί ο στόχος με την
			// insertEnemy
			insertEnemy(target);
			info = enemies.get(target.name);

		}
		GunInformation shootingInfo = new GunInformation();
		// Υπολογίζει την δύναμη της σφαίρας
		shootingInfo.bulletPower = bulletPowerCalculator.calculate(_mineRobot, target);
		// shootingInfo.bulletPower = CalculateBulletPower.calculate(_mineRobot,
		// _target);

		// Απο τις πληροφορίες που έχουμε, επιστρέφει ένα πίνακα με τις τιμές για
		// την τρέχον κατάσταση.
		double[] factors = getFactors(target, info);
		// Θεωρούμε το μεσαίο πιο σημαντικό, μέχρι να βρεθεί το σημαντικότερο.
		// Σημαντικότερο είναι αυτό με την μεγαλύτερη αξία, μιας και σε αυτή τη
		// γωνία έχει εμφανιστεί περισσότερες φορές ο στόχος.
		int mostVisitedBin = ((IEnemyInfo.BINS - 1) / 2);

		double bestValue = factors[mostVisitedBin];
		double sumFactorsValue=0;
		for (int i = 0; i < IEnemyInfo.BINS; i++) {

			if (factors[i] > bestValue) {
				bestValue = factors[i];
				mostVisitedBin = i;
			}
			sumFactorsValue+=factors[i];
		}
		if (sumFactorsValue==0) {
			sumFactorsValue=1;
		}
		paintConfidenceValue=factors[mostVisitedBin]/sumFactorsValue;

		shootingInfo.shootingAngle = getShootingAngle(mostVisitedBin, shootingInfo.bulletPower);
		paintShootingAngle = shootingInfo.shootingAngle;
		return shootingInfo;
	} // end of getFiringInformation

	double paintShootingAngle = 0;
	double paintConfidenceValue=0;
	
	/**
	 * Επιστρέφει τη γωνία στόχευσης.
	 * 
	 * @param mostVisitedBin
	 * @return Η γωνία στόχευσης σε rad.
	 */
	private double getShootingAngle(int mostVisitedBin, double bulletPower) {
		double directAngle = _mineRobot.getAngleTo(target);

		double binWidth = target.getMaxEscapeAngle(Rules.getBulletSpeed(bulletPower)) / (double) ((IEnemyInfo.BINS - 1) / 2);

		double angle = _mineRobot.getLateralDirection(target) * binWidth
				* (mostVisitedBin - ((IEnemyInfo.BINS - 1) / 2));

		double shootingAngle = directAngle + angle;
		return shootingAngle;
	}

	/**
	 * Επιστρέφει τις πληροφορίες στόχευσης που έχουμε σύμφωνα με την κατάσταση του
	 * στόχου.
	 */
	private double[] getFactors(RobotState _target, EnemyInfo info) {

		final int lateralVelocityIndex = getIndex(_mineRobot.getLateralVelocity(_target), 8,
				IEnemyInfo.LATERAL_VELOCITY_BINS);

		final int distanceIndex = getIndex(_mineRobot.distance(_target), IEnemyInfo.MAX_DISTANCE,
				IEnemyInfo.DINSTANCE_BINS);

		final int velocityIndex = getIndex(_target.velocity, 8, IEnemyInfo.VELOCITY_BINS);
		assert info.factors != null;
		return info.factors[velocityIndex][lateralVelocityIndex][distanceIndex];
	} // end of getFactors(Robotstate,EnemyInfo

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

	/*
	 * (non-Javadoc)
	 * 
	 * @see gre.svman4.guns.Gun#getName()
	 */
	@Override
	public String getName() {
		return "GuessFactorGun";
	} // end of getName()

	private void insertEnemy(RobotState enemy) {
		EnemyInfo info = new EnemyInfo(guessFactorInfo);

		enemies.put(enemy.name, info);
	} // end of insertEnemy(AdvancedRobot,RobotState)

	@Override
	public void onNewLearningAttackFound(Attack attack) {
		AttackLog shooterLog = attack.shooterLog;
		AttackLog targetLog = attack.targetLog;

		int factorIndex;

		final double offsetAngle = attack.getAttackingDiffAngle();

		final double factor = Utils.normalRelativeAngle(offsetAngle)
				/ shooterLog.robotPoint.getMaxEscapeAngle(attack.velocity)
				* shooterLog.robotPoint.getLateralDirection(targetLog.robotPoint);

		factorIndex = (int) limit(0, factor * ((IEnemyInfo.BINS - 1) / 2) + ((IEnemyInfo.BINS - 1) / 2),
				IEnemyInfo.BINS - 1);

		// Υπολογίζει το distanceSegment
		int distanceIndex = getIndex(shooterLog.robotPoint.distance(targetLog.robotPoint), IEnemyInfo.MAX_DISTANCE,
				IEnemyInfo.DINSTANCE_BINS);

		// Υπολογίζει το wallDistance segment
		int lateralIndex = getIndex(attack.shooterLog.literalVelocity, 8, IEnemyInfo.LATERAL_VELOCITY_BINS);

		// Υπολογιζεί το velocitySegment
		int velocityIndex = (getIndex(Math.abs(targetLog.robotPoint.velocity), 8, IEnemyInfo.VELOCITY_BINS));

		EnemyInfo info = enemies.get(attack.targetRobot.name);

		if (info == null) {
			// Αν δεν υπάρχει λίστα με στοιχεία γι αυτόν τον αντίπαλο δημιουργεί
			// καινούργια.
			info = new EnemyInfo(this.guessFactorInfo);
			enemies.put(attack.targetRobot.name, info);
		}
		double attackLearningWeight;
		if (attack.isReal()) {
			attackLearningWeight = Math.min(info.rollingAverageCounter, IEnemyInfo.REAL_ATTACK_LEARNING_HEIGHT_LIMIT);
		} else {
			attackLearningWeight = Math.min(info.rollingAverageCounter, IEnemyInfo.ROLLING_AVERAGE_COUNTER_LIMIT);
		}

		for (int velocityCount = 0; velocityCount < IEnemyInfo.VELOCITY_BINS; velocityCount++) {
			double velocityField = (Math.pow(velocityIndex - velocityCount, 2));
			for (int lateralVelocityCount = 0; lateralVelocityCount < IEnemyInfo.LATERAL_VELOCITY_BINS; lateralVelocityCount++) {
				double lateralField = (Math.pow(lateralIndex - lateralVelocityCount, 2));
				for (int distanceCount = 0; distanceCount < IEnemyInfo.DINSTANCE_BINS; distanceCount++) {
					double distanceField = (Math.pow(distanceIndex - distanceCount, 2));
					for (int offsetCount = 0; offsetCount < IEnemyInfo.BINS; offsetCount++) {
						double value = rollingAvg(
								info.factors[velocityCount][lateralVelocityCount][distanceCount][offsetCount],
								1 / ((Math.pow(factorIndex - offsetCount, 2) + distanceField + velocityField
										+ lateralField) + 1),
								attackLearningWeight, 1);
						info.factors[velocityCount][lateralVelocityCount][distanceCount][offsetCount] = value;
					}
				}
			}
		}

		info.rollingAverageCounter++;
	} // end of onNewLearningAttackFound(Attack)

	@Override
	public void onNewTargetEvent(NewTargetEvent newTargetEvent) {
		target = newTargetEvent.getTarget();
		if (target == null) {
			return;
		}
		EnemyInfo test = enemies.get(target.name);
		if (test == null) {
			insertEnemy(target);
		}
	} // end of onNewTargetEvent(NewTargetEvent)

	@Override
	public void onPaint(Graphics2D paint) {
	    if (target == null || !target.alive) {
	        return;
	    }

	    // Αποθήκευση αρχικών ρυθμίσεων για επαναφορά
	    java.awt.Stroke originalStroke = paint.getStroke();
	    java.awt.Color originalColor = paint.getColor();

	    double distanceToTarget = _mineRobot.distance(target) - 20;
	    EnemyInfo info = enemies.get(target.name);
	    double[] bins = getFactors(target, info);
	    assert bins != null && bins.length > 0;

	    // Υπολογισμός ελάχιστης και μέγιστης τιμής για κανονικοποίηση χρωμάτων
	    double maxValueBins = bins[0];
	    double minValueBins = bins[0];
	    for (int j = 1; j < bins.length; j++) {
	        if (bins[j] < minValueBins) {
	            minValueBins = bins[j];
	        } else if (bins[j] > maxValueBins) {
	            maxValueBins = bins[j];
	        }
	    }

	    // Σχεδίαση των bins ως κύκλους με βαθμωτό χρώμα και μέγεθος
	    FieldPoint temp1 = new FieldPoint();
	    for (int j = 0; j < bins.length; j++) {
	        double angle = getShootingAngle(j, 3);
	        temp1.setLocation(_mineRobot.project(distanceToTarget/4, angle));

	        // Χρώμα από πράσινο (υψηλή πιθανότητα) έως κόκκινο (χαμηλή πιθανότητα)
	        float hue = (float) ((bins[j] - minValueBins) / (maxValueBins - minValueBins) * 0.4f);
	    
	        drawPoint(paint,temp1,Color.getHSBColor(hue, 1.0f, 1.0f));
	    }

	    // Σχεδίαση της επιλεγμένης γωνίας στόχευσης με κόκκινο βέλος
	    FieldPoint startPoint = _mineRobot.project(distanceToTarget/4 + 20, paintShootingAngle);
	    FieldPoint endPoint = _mineRobot.project(distanceToTarget/4 - 20, paintShootingAngle);
	    
	    paint.setColor(Color.RED);
	    paint.setStroke(new java.awt.BasicStroke(2));
	    paint.drawLine((int) startPoint.x, (int) startPoint.y, (int) endPoint.x, (int) endPoint.y);
	    
	    // Προσθήκη κεφαλίδας βέλους
	    drawArrowHead(paint, startPoint.x, startPoint.y, endPoint.x, endPoint.y, 10, 10);
	    paint.setStroke(originalStroke);
	    paint.setColor(originalColor);
	    
	    paint.setColor(Color.white);
		String confidenceText = String.format("Confidence : %.2f%%", paintConfidenceValue*100);
		paint.drawString(confidenceText, 30, 30);
	} // end of onPaint(Graphics2D)
	
	private void drawPoint(Graphics2D paint, FieldPoint point, Color color) {
	    paint.setColor(color);
	    paint.drawOval((int)point.x-3,(int)point.y-3, (int)6,(int) 6);
	}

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

	/**
	 * Ενημερώνει το όπλο για τις διαστάσεις του πεδίου μάχης.
	 *
	 * @param _battleField
	 */
	public void setBattleField(Rectangle2D.Double _battleField) {
		this._battlefield = _battleField;
	} // end of setBattleField(Rectangle2D.Double)

	@Override
	public void onNewTurnEvent(StatusEvent event) {
		return;
	}

} // end of class (GuessFactorGun
