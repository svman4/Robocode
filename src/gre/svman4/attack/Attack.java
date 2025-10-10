package gre.svman4.attack;

import gre.svman4.guns.LearningGuns.IAttack;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.MaxEscapeAngle;
import gre.svman4.useful.MotionState;
import gre.svman4.useful.RobotState;
import java.awt.Color;
import java.awt.Graphics2D;

import robocode.Rules;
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
		
		this.targetLog.advancingVelocity = target.getAdvancingVelocity(me);
		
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
		
		FieldPoint startPoint=getShooterMotionStateWhenShooting();
		/* Σχεδιάζει το κύμα επίθεσης. */
		paint.drawOval((int) (startPoint.x - coverDistance), (int) (startPoint.y - coverDistance),
				(int) (2 * coverDistance), (int) (2 * coverDistance));

		/* Σχεδιάζει το σημείο απ' όπου ξεκίνησε η επίθεση. */
		paint.fillOval((int) (startPoint.x - 2), (int) (startPoint.y - 2), 4, 4);
		// Σχεδιάζει το στόχο που έχει αυτή η επίθεση.
		paint.fillOval((int) (targetRobot.x - 2), (int) (targetRobot.y - 2), 4, 4);
		
		
		// σχδιάζει μια ευθεία από το σημείο έναρξης της επίθεσης προς το σημείο που ήταν ο αντίπαλος.

		FieldPoint endPoint=startPoint.project(coverDistance, this.getDirectAngleToTargetWhenShooting());
		paint.drawLine((int) (startPoint.x ), (int) (startPoint.y ),(int) (endPoint.x ), (int) (endPoint.y ));

	} // end of onPaint(Graphics2D)

	private double getDirectAngleToTargetWhenShooting() {
		double angle=getShooterMotionStateWhenShooting().getAngleTo(getTargetRobotStateWhenShooting());
		return angle;
	}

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


	/**
     * Επιστρέφει τη μέγιστη γωνία διαφυγής που μπορεί να έχει ο στόχος,
     * υπολογίζοντας τη μέγιστη μέση ταχύτητα που μπορεί να επιτύχει ο στόχος
     * επιταχύνοντας μέχρι την πρόσκρουση της σφαίρας.
     * * @return Η μέγιστη γωνία διαφυγής σε ακτίνια (radians).
     */
	@Override 
	public double getTargetMaxEscapeAngleWhenShooting() {
		
        // [1] Δεδομένα Στόχου & Σφαίρας
		double currentTargetVelocity = Math.abs(targetLog.robotPoint.velocity);
        double distance = this.getDistanceWhenHitting(); // Απόσταση σε pixels
		double bulletSpeed = this.velocity; // Ταχύτητα της σφαίρας
        
        final double MAX_TARGET_VELOCITY = Rules.MAX_VELOCITY; // 8.0
        final double MAX_ACCELERATION = Rules.ACCELERATION;//  1.0; // 1.0/tick για επιτάχυνση


        // Αποτροπή διαίρεσης με το μηδέν ή άχρηστου υπολογισμού
        if (bulletSpeed <= Rules.getBulletSpeed(Rules.MIN_BULLET_POWER)) {
            return Math.PI / 2.0; // 90 μοίρες: Σφαίρα ακίνητη ή πολύ αργή
        }

        double timeToHit = distance / bulletSpeed; // Χρόνος πτήσης σφαίρας σε ticks
        
        // --- Ειδική περίπτωση: Ήδη στη μέγιστη ταχύτητα ---
        if (currentTargetVelocity == MAX_TARGET_VELOCITY) {
            // Αν ο στόχος κινείται ήδη με 8.0, δεν μπορεί να επιταχύνει άλλο.
            return MaxEscapeAngle.getMaxEscapeAngle(MAX_TARGET_VELOCITY, bulletSpeed);
        }
		
        // --- Υπολογισμός Μέγιστης Απόστασης με Επιτάχυνση ---
        
        // Χρόνος που απαιτείται για να φτάσει ο στόχος από την V_current στη V_max (8.0)
        // t_accel = (V_max - V_current) / a
        double timeToMaxVelocity = (MAX_TARGET_VELOCITY - currentTargetVelocity) / MAX_ACCELERATION;
        
        double maxDistanceTraveled;

        if (timeToMaxVelocity >= timeToHit) {
            // Περίπτωση Α: Ο στόχος δεν φτάνει τη μέγιστη ταχύτητα πριν την πρόσκρουση.
            // D = V_initial * t + 0.5 * a * t^2
            maxDistanceTraveled = currentTargetVelocity * timeToHit + 
                                  0.5 * MAX_ACCELERATION * timeToHit * timeToHit;
        } else {
            // Περίπτωση Β: Ο στόχος φτάνει τη μέγιστη ταχύτητα και συνεχίζει με 8.0.
            
            // 1. Απόσταση κατά την επιτάχυνση (μέχρι να φτάσει 8.0)
            double distAccel = currentTargetVelocity * timeToMaxVelocity + 
                               0.5 * MAX_ACCELERATION * timeToMaxVelocity * timeToMaxVelocity;
            
            // 2. Χρόνος που απομένει με μέγιστη ταχύτητα
            double timeAtMaxVelocity = timeToHit - timeToMaxVelocity;
            
            // 3. Απόσταση με μέγιστη ταχύτητα
            double distMaxSpeed = MAX_TARGET_VELOCITY * timeAtMaxVelocity;
            
            maxDistanceTraveled = distAccel + distMaxSpeed;
        }
        
        // [2] Υπολογισμός Μέγιστης Μέσης Ταχύτητας
        // V_avg = D_max / t_hit. Αυτή είναι η "ταχύτητα" που θα περάσουμε στη συνάρτηση MEA.
        double maxAverageVelocity = maxDistanceTraveled / timeToHit;
        
        // [3] Επιστροφή MEA
        return MaxEscapeAngle.getMaxEscapeAngle(maxAverageVelocity, bulletSpeed);
	}


	/**
     * Επιστρέφει την απόσταση από τον στόχο τη στιγμή της βολής.
     * @return Η απόσταση σε pixels.
     */
	@Override
	public double getDistanceWhenShooting() {
		return shooterLog.robotPoint.distance(targetLog.robotPoint);
	}

	/**
     * Επιστρέφει την πλευρική ταχύτητα του στόχου τη στιγμή της βολής.
     * Η πλευρική ταχύτητα είναι η ταχύτητα που είναι κάθετη στη γραμμή μεταξύ του ρομπότ μας και του στόχου.
     * Είναι κρίσιμη για τη στόχευση GuessFactor.
     * @return Η πλευρική ταχύτητα (θετική για δεξιά, αρνητική για αριστερά).
     */
	@Override
	public double getTargetLateralVelocityWhenShooting() {
		double velocity=getShooterMotionStateWhenShooting().getLateralVelocity(getTargetRobotStateWhenShooting());
		return velocity;
	}

	/**
     * Επιστρέφει τη συνολική ταχύτητα του στόχου τη στιγμή της βολής.
     * @return Η ταχύτητα σε pixels/tick.
     */
	@Override
	public double getTargetVelocityWhenShooting() {
		return targetLog.robotPoint.velocity;
	}

	/**
     * Επιστρέφει την κατεύθυνση της πλευρικής κίνησης του στόχου (1 για δεξιά, -1 για αριστερά, 0 για καμία) τη στιγμή της βολής.
     * @return 1, -1, ή 0.
     */
	@Override
	public int getTargetLateralDirectionWhenShooting() {
		
		return shooterLog.robotPoint.getLateralDirection(targetLog.robotPoint);
	}

	/**
     * Επιστρέφει το όνομα του στοχευμένου ρομπότ.
     * @return Το όνομα του αντιπάλου.
     */
	@Override
	public String getTargetName() {
		return this.targetRobot.name;
	}

	/**
     * Επιστρέφει την κατεύθυνση (heading) του στόχου σε μοίρες τη στιγμή της βολής.
     * @return Η κατεύθυνση του στόχου σε μοίρες.
     */
	public double getTargetHeadingWhenShooting() {
		return targetLog.robotPoint.heading;
	}

	/**
     * Επιστρέφει την ταχύτητα προσέγγισης του στόχου.
     * Θετική τιμή σημαίνει ότι ο στόχος πλησιάζει, αρνητική ότι απομακρύνεται.
     * @return Η ταχύτητα προσέγγισης.
     */
	@Override
	public double getTargetAdvancingVelocityWhenShooting() {
		return targetLog.advancingVelocity;
	}

	/**
     * Επιστρέφει την ταχύτητα της σφαίρας που εκτοξεύτηκε.
     * @return Η ταχύτητα της σφαίρας.
     */
	@Override
	public double getAttackVelocity() {
		return velocity;
	}

	/**
     * Επιστρέφει την προβλεπόμενη απόσταση από τον στόχο τη στιγμή της πρόσκρουσης.
     * @return Η προβλεπόμενη απόσταση.
     */
	@Override
	public double getDistanceWhenHitting() {
		return coverDistance;
	}

	/**
     * Επιστρέφει την προβλεπόμενη ταχύτητα του στόχου τη στιγμή της πρόσκρουσης.
     * @return Η προβλεπόμενη ταχύτητα.
     */
	@Override
	public double getTargetVelocityWhenHitting() {
		return hitTargetLog.robotPoint.velocity;
	}

	/**
     * Επιστρέφει την προβλεπόμενη κατεύθυνση του στόχου τη στιγμή της πρόσκρουσης.
     * @return Η προβλεπόμενη κατεύθυνση σε μοίρες.
     */
	@Override
	public double getTargetHeadingWhenHitting() {
		return hitTargetLog.robotPoint.heading;
	}

	/**
     * Επιστρέφει την προβλεπόμενη ταχύτητα προσέγγισης του στόχου τη στιγμή της πρόσκρουσης.
     * @return Η προβλεπόμενη ταχύτητα προσέγγισης.
     */
	@Override
	public double getTargetAdvancingVelocityWhenHitting() {
		return hitTargetLog.advancingVelocity;
	}

	/**
     * Επιστρέφει την κατάσταση (θέση, ταχύτητα, κλπ.) του στόχου τη στιγμή της βολής.
     * @return Ένα αντικείμενο RobotState που περιγράφει τον στόχο.
     */
	@Override
	public RobotState getTargetRobotStateWhenShooting() {

		return (targetLog.robotPoint) ;
	}
	/**
     * Επιστρέφει την κατάσταση (θέση, ταχύτητα, κλπ.) του στόχου τη στιγμή της βολής.
     * @return Ένα αντικείμενο RobotState που περιγράφει τον στόχο.
     */
	
	public FieldPoint getTargetPointWhenShooting() {
		return  targetLog.robotPoint;
	}
	/**
     * Επιστρέφει την κατάσταση κίνησης του δικού μας ρομπότ τη στιγμή της βολής.
     * @return Ένα αντικείμενο MotionState που περιγράφει το ρομπότ μας.
     */
	@Override
	public MotionState getShooterMotionStateWhenShooting() {
		return (MotionState) this.shooterLog.robotPoint.clone();
	}

	/**
     * Επιστρέφει την ενέργεια του στόχου τη στιγμή της βολής.
     * @return Η ενέργεια του στόχου.
     */
	@Override
	public double getTargetEnergyWhenShooting() {
		return targetLog.robotPoint.energy ;
	}

	

	/**
     * Επιστρέφει την αλλαγή στην ταχύτητα του στόχου από την προηγούμενη κατάσταση, τη στιγμή της βολής.
     * @return Η αλλαγή ταχύτητας.
     */
	@Override
	public double getTargetDeltaVelocityWhenShooting() {
		
		return targetLog.robotPoint.deltaVelocity;
	}

	/**
     * Επιστρέφει το προβλεπόμενο σημείο (συντεταγμένες) πρόσκρουσης της σφαίρας στον στόχο.
     * @return Ένα αντικείμενο FieldPoint με τις συντεταγμένες πρόσκρουσης.
     */
	@Override
	public FieldPoint getTargetPointWhenHitting() {
		return (FieldPoint) hitTargetLog.robotPoint.clone();
	}

	@Override
	public double getTargetTurningRatioWhenShooting() {
		return targetLog.robotPoint.deltaHeading;
	}

	@Override
	public long getTargetMovingTimeWhenShooting() {
		return targetLog.robotPoint.movingTime;
	}
	
} // end of class Attack
