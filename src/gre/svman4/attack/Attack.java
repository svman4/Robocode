package gre.svman4.attack;

import gre.svman4.guns.LearningGuns.IAttack;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.MaxEscapeAngle;
import gre.svman4.useful.MotionState;
import gre.svman4.useful.RobotState;
import java.awt.Color;
import java.awt.Graphics2D;
import robocode.StatusEvent;

/**
 * <center><h1>Αντικείμενο Καταγραφής Επίθεσης</h1></center>
 * 
 * Αυτή η κλάση ενσωματώνει όλες τις πληροφορίες που σχετίζονται με ένα
 * γεγονός βολής, από τη στιγμή της εκτόξευσης μέχρι την πρόσκρουση.
 * <p>
 * Είναι σχεδιασμένη για να είναι ευέλικτη, επιτρέποντας την καταγραφή:
 * <ul>
 *  <li><b>Πραγματικών επιθέσεων</b> του δικού μας ρομπότ.</li>
 *  <li><b>Εικονικών (virtual) επιθέσεων</b> για προγνωστική ανάλυση και εκπαίδευση αλγορίθμων.</li>
 *  <li><b>Επιθέσεων των αντιπάλων</b> για την ανάλυση της δικής τους συμπεριφοράς στόχευσης.</li>
 * </ul>
 * 
 * @date 30 Μαΐ 2015
 * @author Manos Gerakianakis
 */
public class Attack implements IAttack {

	/** 
	 * Σημαία (flag) που καθορίζει αν η επίθεση θα σχεδιαστεί στην οθόνη. 
	 * Χρήσιμο για debugging. 
	 */
	public boolean _isPainted = false;
	
	/** 
	 * Η τρέχουσα απόσταση που έχει διανύσει η σφαίρα από το σημείο εκκίνησης.
	 * Ενημερώνεται συνεχώς με βάση τον χρόνο του παιχνιδιού και την ταχύτητα της σφαίρας.
	 */
	public long coverDistance;
	
	/** 
	 * Το "αποτύπωμα" του στόχου <b>κατά τη στιγμή της πρόσκρουσης</b>.
	 * <p>
	 * Αυτό το πεδίο είναι ο πιο αξιόπιστος δείκτης για μια επιτυχημένη βολή.
	 */
	public AttackLog hitTargetLog;
	
	/** 
	 * Το "αποτύπωμα" του στόχου <b>κατά τη στιγμή της εκτόξευσης</b>.
	 * <p>
	 * Κρίσιμο για αλγόριθμους εκμάθησης, καθώς συνδέει την αρχική κατάσταση με το τελικό αποτέλεσμα.
	 */
	public AttackLog targetLog;
	
	/** 
	 * Αναφορά στην κατάσταση (RobotState) του ρομπότ που αποτελεί τον στόχο.
	 */
	public RobotState targetRobot;
	
	/** 
	 * Το "αποτύπωμα" του ρομπότ που εκτέλεσε τη βολή, <b>κατά τη στιγμή της εκτόξευσης</b>.
	 */
	public AttackLog shooterLog;

	/** 
	 * Αναφορά στην κατάσταση (RobotState) του ρομπότ που εκτέλεσε τη βολή.
	 */
	public RobotState shootingRobot;

	/** 
	 * Ο χρόνος του παιχνιδιού (game time) κατά τον οποίο ξεκίνησε η επίθεση.
	 */
	public long startTime;

	/** 
	 * Η ταχύτητα της σφαίρας, η οποία υπολογίζεται από την ισχύ της βολής (firepower).
	 */
	public double velocity;
	
	/** 
	 * Ο χρόνος του παιχνιδιού (game time) κατά τον οποίο η σφαίρα χτύπησε έναν στόχο.
	 */
	public long _hitTime;
	
	/** 
	 * Σημαία που δείχνει αν η επίθεση αντιστοιχεί σε πραγματική σφαίρα (`true`) 
	 * ή αν είναι εικονική για προσομοίωση (`false`).
	 */
	private boolean isReal;

	/**
	 * Προκαθορισμένος κατασκευαστής.
	 */
	public Attack() {

	} // end of constructor()

	/**
	 * Κύριος κατασκευαστής για τη δημιουργία ενός νέου γεγονότος επίθεσης.
	 * 
	 * @param time Ο τρέχων χρόνος του παιχνιδιού (game time).
	 * @param me Η κατάσταση του ρομπότ που επιτίθεται.
	 * @param target Η κατάσταση του ρομπότ που στοχεύεται.
	 */
	public Attack(long time, RobotState me, RobotState target) {
		this();
		this.startTime = time;
		this.shootingRobot = me;
		this.shooterLog = new AttackLog(me); // Αποθηκεύει τις πληροφορίες που χρειάζεται απο το shootingRobot.
		this.targetRobot = target;
		this.targetLog = new AttackLog(target); // Αποθηκεύει τις πληροφορίες που χρειάζεται απο το targetRobot.
		
		// Υπολογισμός και αποθήκευση σχετικών ταχυτήτων
		this.shooterLog.advancingVelocity = me.getAdvancingVelocity(target);
		this.shooterLog.literalVelocity = me.getLateralVelocity(target);
		this.targetLog.advancingVelocity = target.getAdvancingVelocity(me);
		this.targetLog.literalVelocity = target.getLateralVelocity(me);
	} // end of constructor (long,Enemy)

	/**
	 * Ελέγχει αν το "κύμα" της επίθεσης έχει φτάσει στη θέση του στόχου.
	 * <p>
	 * Δεν επιβεβαιώνει την πρόσκρουση, αλλά υποδεικνύει ότι η απόσταση που έχει
	 * διανύσει η σφαίρα είναι μεγαλύτερη ή ίση από την απόσταση του στόχου.
	 * 
	 * @return true - Αν το κύμα έχει καλύψει την απόσταση μέχρι τον στόχο.<br>
	 *         false - Αν δεν την έχει καλύψει ακόμα.
	 */
	public boolean goesToTarget() {
		final double distanceToEnemy = shooterLog.robotPoint.distance(targetRobot);
		return distanceToEnemy < (coverDistance - ERROR_DISTANCE_FOR_COVERDISTANCE);
	} // end of hitOnTarget(RobotState,long)

	/** Σταθερά για την ανοχή σφάλματος στον υπολογισμό της απόστασης. */
	private static final int ERROR_DISTANCE_FOR_COVERDISTANCE = 18;

	/**
	 * Καταγράφει τις πληροφορίες του στόχου τη στιγμή της πρόσκρουσης.
	 *  
	 * @param time Ο χρόνος του παιχνιδιού (game time) κατά τον οποίο έγινε η πρόσκρουση.
	 */
	public void saveTargetInfo(long time) {
		this.hitTargetLog = new AttackLog(targetRobot);
		this._hitTime = time;
	} // end of saveTargetInfo

	/**
	 * Σχεδιάζει την οπτική αναπαράσταση της επίθεσης στην αρένα.
	 * <p>
	 * Συνήθως σχεδιάζει έναν επεκτεινόμενο κύκλο από το σημείο εκκίνησης της βολής.
	 * 
	 * @param paint Το αντικείμενο Graphics2D που χρησιμοποιείται για τη ζωγραφική.
	 */
	public void onPaint(Graphics2D paint) {
		if (!_isPainted) {
			return;
		}

		paint.setColor(Color.gray);
		/* Σχεδιάζει το κύμα επίθεσης. */
		paint.drawOval((int) (shooterLog.robotPoint.x - coverDistance), (int) (shooterLog.robotPoint.y - coverDistance),
				(int) (2 * coverDistance), (int) (2 * coverDistance));

		/* Σχεδιάζει το σημείο απ' όπου ξεκίνησε η επίθεση. */
		paint.fillOval((int) (shooterLog.robotPoint.x - 2), (int) (shooterLog.robotPoint.y - 2), 4, 4);
		// Σχεδιάζει το στόχο που έχει αυτή η επίθεση.
		paint.fillOval((int) (targetRobot.x - 2), (int) (targetRobot.y - 2), 4, 4);

	} // end of onPaint(Graphics2D)

	/**
	 * Εκτελείται σε κάθε tick του παιχνιδιού για να ενημερώσει την κατάσταση της επίθεσης.
	 * <p>
	 * Κυρίως, ενημερώνει την απόσταση που έχει διανύσει η σφαίρα ({@link #coverDistance}).
	 * 
	 * @param event Το τρέχον γεγονός κατάστασης του Robocode.
	 */
	public void onStatus(StatusEvent event) {
		coverDistance = (long) ((event.getTime() - startTime) * velocity);
	} // end of onStatus(StatusEvent)

	/**
	 * Δημιουργεί μια συμβολοσειρά που αναπαριστά τα δεδομένα της επίθεσης,
	 * συνήθως για αποθήκευση σε αρχείο ή για logging.
	 */
	@Override
	public String toString() {
		StringBuilder text = new StringBuilder(100);
		text.append(startTime).append(",");
		text.append(_hitTime).append(",");
		text.append(shootingRobot.name).append(",");
		text.append(shooterLog.toString()).append(",");
		text.append(targetRobot.name).append(",");
		text.append(targetLog.toString()).append(",");
		text.append(hitTargetLog.toString()).append(",");
		text.append("\n");
		return text.toString();
	}

	/**
	 * Επιστρέφει true αν η επίθεση είναι πραγματική (δηλαδή, έχει εκτοξευθεί σφαίρα).
	 * 
	 * @return true - Αν η επίθεση είναι αληθινή.<br>
	 *         false - Αν είναι εικονική.
	 */
	public boolean isReal() {
		return isReal;
	} // end of isReal()

	/**
	 * Ορίζει αν η επίθεση είναι πραγματική ή εικονική.
	 * @param real Η τιμή για τον ορισμό της σημαίας isReal.
	 */
	public void isReal(boolean real) {
		this.isReal = real;
	} // end of isReal(boolean)

	/**
	 * Επιστρέφει τον χρόνο εκκίνησης της επίθεσης.
	 * @return Ο χρόνος του παιχνιδιού (game time) κατά τον οποίο ξεκίνησε η επίθεση.
	 */
	public long getStartTime() {
		return startTime;
	}
	/**
	 * Υπολογίζει τη διαφορά γωνίας μεταξύ της αρχικής κατεύθυνσης στόχευσης και της πραγματικής κατεύθυνσης πρόσκρουσης.
	 * <p>
	 * Αυτή η μέθοδος είναι κρίσιμη για την αξιολόγηση της ακρίβειας ενός πυροβολισμού και την εκπαίδευση αλγορίθμων στόχευσης.
	 * Μια τιμή κοντά στο 0 υποδηλώνει ακριβή βολή.
	 *
	 * @return Η διαφορά γωνίας σε ακτίνια (radians) μεταξύ της αρχικής γωνίας και της γωνίας πρόσκρουσης.
	 *         Θετική τιμή υποδηλώνει απόκλιση προς τη μία πλευρά, αρνητική προς την άλλη.
	 *         Επιστρέφει 0.0 αν το {@code hitTargetLog} είναι null (δηλαδή, αν η βολή δεν χτύπησε ποτέ).
	 */
	public double getAttackingDiffAngle() {
		// Εάν η βολή δεν χτύπησε ποτέ, δεν υπάρχει διαφορά γωνίας πρόσκρουσης.
		if (hitTargetLog == null) {
			return 0.0;
		}

		/**
		 * Η γωνία από το ρομπότ που πυροβόλησε προς τη θέση του στόχου
		 * τη στιγμή που ξεκίνησε η επίθεση (εκτόξευση σφαίρας).
		 * Αυτή είναι η γωνία που στόχευσε το ρομπότ.
		 */
		double startAngle = shooterLog.robotPoint.getAngleTo(this.targetLog.robotPoint);

		/**
		 * Η γωνία από το ρομπότ που πυροβόλησε προς τη θέση του στόχου
		 * τη στιγμή που η σφαίρα έφτασε (ή θα έφτανε) στον στόχο.
		 * Αυτή είναι η πραγματική γωνία πρόσκρουσης.
		 */
		double onEndAngle = shooterLog.robotPoint.getAngleTo(this.hitTargetLog.robotPoint);

		// Υπολογισμός της διαφοράς γωνίας.
		return onEndAngle - startAngle;
	} // end of getAttackingDiffAngle


	@Override
	public double getTargetMaxEscapeAngleWhenShooting() {
		return MaxEscapeAngle.getMaxEscapeAngle(targetLog.literalVelocity,this.velocity);
	}

	@Override
	public double getDistanceWhenShooting() {
		
		return shooterLog.robotPoint.distance(targetLog.robotPoint);
	}

	@Override
	public double getTargetLateralVelocityWhenShooting() {
		return targetLog.literalVelocity;
	}

	@Override
	public double getTargetVelocityWhenShooting() {
		return targetLog.robotPoint.velocity;
	}

	@Override
	public int getTargetLateralDirectionWhenShooting() {
		
		return shooterLog.robotPoint.getLateralDirection(hitTargetLog.robotPoint);
	}

	@Override
	public String getTargetName() {
		return this.targetRobot.name;
	}

	@Override
	public double getTargetHeadingWhenShooting() {
		return targetLog.robotPoint.heading;
	}

	@Override
	public double getTargetAdvancingVelocityWhenShooting() {
		return targetLog.advancingVelocity;
	}

	@Override
	public double getAttackVelocity() {
		return velocity;
	}

	@Override
	public double getDistanceWhenHitting() {
		return coverDistance;
	}

	@Override
	public double getTargetVelocityWhenHitting() {
		return hitTargetLog.robotPoint.velocity;
	}

	@Override
	public double getTargetHeadingWhenHitting() {
		return hitTargetLog.robotPoint.heading;
	}

	@Override
	public double getTargetAdvancingVelocityWhenHitting() {
		return hitTargetLog.advancingVelocity;
	}

	@Override
	public RobotState getTargetPointWhenShooting() {
		return (RobotState) targetLog.robotPoint;
	}

	@Override
	public MotionState getShooterMotionStateWhenShooting() {
		return (MotionState) shootingRobot.clone();
	}

	@Override
	public double getTargetEnergyWhenShooting() {
		return targetLog.robotEnergy;
	}

	@Override
	public double getTargetDeltaHeadingWhenShooting() {
		return targetLog.robotPoint.deltaHeading;
	}

	@Override
	public double getTargetDeltaVelocityWhenShooting() {
		
		return targetLog.robotPoint.deltaVelocity;
	}

	@Override
	public FieldPoint getTargetPointWhenHitting() {
		return (FieldPoint) hitTargetLog.robotPoint.clone();
	}
} // end of class Attack
