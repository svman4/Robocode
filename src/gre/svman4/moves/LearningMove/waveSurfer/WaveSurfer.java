package gre.svman4.moves.LearningMove.waveSurfer;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.HashMap;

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

public class WaveSurfer extends Move implements IEnemyAttackListener {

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

	public WaveSurfer(RobotState mineRobot, IWaveSurferInfo props) {
		super(mineRobot);
		wallMargin = props.getWallMargin();
		waveSurferProps = props;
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
			// order.movingAngle = WallSmoothing.run(_movingArea, wallMargin, _mineRobot,
			// _mineRobot.heading,WallSmoothing.ORIENTATION_LEFT);
			order.speed = 5;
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
			order.speed = 8;
			order.movingAngle = WallSmoothing.run(_movingArea, wallMargin, _mineRobot, order.movingAngle,
					WallSmoothing.ORIENTATION_LEFT);
			return order;
		}

		double dinstanceShooterToTarget = wave.getShooter().distance(wave.getMineRobotPointAtShooting());

		double targetVelocity = wave.getMineRobotPointAtShooting().velocity;
		double[] factors = getFactors(info, dinstanceShooterToTarget, targetVelocity);

		
		double minDanger = Double.MAX_VALUE;
	    double bestMovingAngle = wave.getWaveStartPoint().getAngleTo(_mineRobot); // Αρχική τιμή

	    // Επαναληπτική διαδικασία σε όλα τα bins/guessFactors
	    // Υποθέτοντας ότι τα bins είναι 41 (GFIndex 0 έως 40)
	    for (int gfIndex = 0; gfIndex < factors.length	; gfIndex++) {
	        
	        // 1. Υπολογισμός του κινδύνου για το τρέχον bin
	        double currentDanger = factors[gfIndex];

	        // 2. Εάν ο κίνδυνος είναι μικρότερος από τον ελάχιστο μέχρι στιγμής...
	        if (currentDanger < minDanger) {
	            // Μετατρέψτε το GFIndex σε GuessFactor (-1.0 έως 1.0)
	            double guessFactor = (gfIndex - 20) / 20.0; // Υπόθεση 41 bins (0-40, κέντρο το 20)

	            // 3. Προσομοίωση της θέσης για αυτό το GuessFactor
	            // Αυτή η νέα μέθοδος αντικαθιστά την παλιά predictPosition
	            FieldPoint predictedPos = predictPositionForBin(wave, guessFactor); 
	            
	            // 4. Υπολογισμός της γωνίας κίνησης προς αυτή τη θέση
	            // Στόχος: η γωνία που οδηγεί το robot να επιτύχει τη θέση predictedPos
	            double targetAngle = wave.getWaveStartPoint().getAngleTo(predictedPos);

	            // 5. Ενημέρωση του καλύτερου αποτελέσματος
	            minDanger = currentDanger;
	            bestMovingAngle = targetAngle; // ή η γωνία που βγήκε από την προσομοίωση
	        }
	    }

	    
	    
	
		double speed=Rules.MAX_VELOCITY;
		double heading=WallSmoothing.run(_movingArea, wallMargin, _mineRobot, bestMovingAngle,
				WallSmoothing.ORIENTATION_LEFT);
		order = new MovingOrder(heading, speed);
		
		return order;
	} // end of run()
	/**
     * Προσομοιώνει τη μελλοντική θέση του robot ενώ προσπαθεί να κινηθεί 
     * στην πορεία που αντιστοιχεί σε ένα συγκεκριμένο GuessFactor.
     * * @param surfWave Το κύμα σφαίρας (bullet wave) που αποφεύγεται.
     * @param guessFactor Η τιμή GuessFactor (-1.0 έως 1.0) του bin προς εξέταση.
     * @param direction Η επιθυμητή κατεύθυνση κίνησης (-1 ή 1) για το wall smoothing.
     * @return Το σημείο (FieldPoint) όπου το robot προβλέπεται ότι θα αναχαιτιστεί.
     */
    private FieldPoint predictPositionForBin(IWave surfWave, double guessFactor) {
        
        // 1. Αρχικοποίηση Κατάστασης
        FieldPoint predictedPosition = (FieldPoint) _mineRobot.clone();
        double predictedVelocity = _mineRobot.velocity;
        double predictedHeading = _mineRobot.heading;
        int direction=guessFactor<0?1:-1;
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
            moveAngle =WallSmoothing.run(_movingArea,waveSurferProps.getWallMargin(),_mineRobot, targetAngle, direction)-predictedHeading; 
            		
                    
            
            // --- Λογική Στροφής και Ταχύτητας (Ίδια με την αρχική predictPosition) ---
            
            moveDir = 1;

            if (Math.cos(moveAngle) < 0) {
                moveAngle += Math.PI;
                moveDir = -1;
            }
            moveAngle = Utils.normalRelativeAngle(moveAngle);
            
            // Περιορισμός στροφής
            maxTurning = Math.PI / 720d * (40d - 3d * Math.abs(predictedVelocity));
            predictedHeading = Utils.normalRelativeAngle(predictedHeading
                + limit(-maxTurning, moveAngle, maxTurning));
            
            // Προσαρμογή ταχύτητας
            predictedVelocity += (predictedVelocity * moveDir < 0 ? 2 * moveDir : moveDir);
            predictedVelocity = limit(-8, predictedVelocity, 8);
            
            // Υπολογισμός Νέας Θέσης
            predictedPosition = predictedPosition.project(predictedVelocity, predictedHeading);
            
            counter++;
            
            // --- 4. Επανα-υπολογισμός Target Angle (Προαιρετικό αλλά Συνιστώμενο) ---
            // Κάθε φορά που το ρομπότ κινείται, αλλάζει η γωνία του προς την πηγή βολής,
            // οπότε η Target Angle πρέπει να ενημερωθεί για να προσπαθεί το ρομπότ να φτάσει το GF.
            targetAngle = surfWave.getWaveStartPoint().getAngleTo(predictedPosition)
                        + (guessFactor * maxEscapeAngle);
            
            // Έλεγχος Αναχαίτισης (Ίδιος με την αρχική μέθοδο)
            if (predictedPosition
                .distance(surfWave.getWaveStartPoint()) < surfWave.getDistanceTravelled()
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

		/* Βρίσκει την επίθεση που θα χτυπήσει πρώτη. */

		final double[] minDistance = { Double.MAX_VALUE };
		final IWave[] closestWave = { null };
		waveList.forEach(tempWave -> {
			double distance = tempWave.getWaveStartPoint().distance(_mineRobot) - tempWave.getDistanceTravelled();

			if (distance > tempWave.getWaveSpeed() && distance < minDistance[0]) {
				closestWave[0] = tempWave;
				minDistance[0] = distance;
			}

		});
		return closestWave[0];
	} // end of findClosestWave

	@Override
	public void onNewTurnEvent(StatusEvent event) {

		waveList.forEach(wave -> wave.onNewTurn());

		// Αφαιρεί τα κύματα επιθέσεων που έχουν περάσει το robot μας.
		ArrayList<IWave> waveForDelete = new ArrayList<IWave>();
		this.waveList.forEach(wave -> {
			double distancefromStartPointToMineRobot = wave.getWaveStartPoint().distance(_mineRobot);
			// Αν η απόσταση που έχει διανύσει το κύμα είναι μεγαλύτερη από την απόσταση από
			// την αρχή του κύματος έως το robot μας τότε διαγράφεται.
			if (wave.getDistanceTravelled() > (distancefromStartPointToMineRobot + 20)) {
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
		factor *= wave.getMineRobotPointAtShooting().getLateralDirection(wave.getShooter());
		if (isHitFromBullet) {

		} else {

		}
		WaveSurferEnemyInfo info = enemies.get(wave.getShooterName());
		if (info == null) {
			// Αν δεν υπάρχει ο αντίπαλος, τότε τον εισάγει και επιστρέφει τις
			// πληροφορίες.
			// Προστασία σε περίπτωση που δεν έχει εισαχθεί ο στόχος με την
			// insertEnemy
			insertEnemy(wave.getShooterName());
			info = enemies.get(wave.getShooterName());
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
		IWave wave = new Wave(newAttack);
		waveList.add(wave);

	} // end of onNewEnemyAttack

	@Override
	public void onPaint(Graphics2D paint) {
		super.onPaint(paint);
		waveList.forEach(wave -> wave.onPaint(paint));
	}

} // end of class WaveSurfer
