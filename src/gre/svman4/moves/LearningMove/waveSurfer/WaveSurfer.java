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

		double speed=Rules.MAX_VELOCITY;
		double heading=WallSmoothing.run(_movingArea, wallMargin, _mineRobot, _mineRobot.heading,
				WallSmoothing.ORIENTATION_LEFT);
		order = new MovingOrder(heading, speed);
		
		return order;
	} // end of run()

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
