package gre.svman4.moves.LearningMove.waveSurfer;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.HashMap;

import gre.svman4.attack.IEnemyAttack;
import gre.svman4.attack.IEnemyAttackListener;
import gre.svman4.moves.Move;
import gre.svman4.moves.MovingOrder;
import gre.svman4.moves.WallSmoothing;
import gre.svman4.useful.RobotState;
import robocode.RoundEndedEvent;
import robocode.StatusEvent;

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

	private ArrayList<Wave> waveList=new ArrayList<Wave>();

	public WaveSurfer(RobotState mineRobot, IWaveSurferInfo props) {
		super(mineRobot);
		wallMargin = props.getWallMargin();
	} // end of constructor(RobotState)

	@Override
	public String getName() {
		return "Wave surfer";
	} // end of getName()

	@Override
	public MovingOrder getMovingInfo() {
		/* Η επίθεση που θα προσπαθήσει να αποφύγει το robot. */

		Wave wave = findClosestWave();
		MovingOrder order=new MovingOrder();
		if (wave == null) {
			/* Αν δε βρεθεί επίθεση τότε δεν υπάρχει λόγος κίνησης του robot. */
			order.movingAngle=_mineRobot.heading;
			//order.movingAngle = WallSmoothing.run(_movingArea, wallMargin, _mineRobot, _mineRobot.heading,WallSmoothing.ORIENTATION_LEFT);
			order.speed=5;
			return order;
		}
		/* Περιέχει τις πληροφορίες για τον τρόπο στόχευσης του αντιπάλου. */
		WaveSurferEnemyInfo info = null;
		{
			/*
			 * Ανασύρει απο την μνήμη της πληροφορίες στόχευσης για τον συγκέκριμμένο
			 * αντίπαλο.
			 */
			info = enemies.get(wave.getShooterName());
		}
		if (info == null) {
			/*
			 * Αν δε βρεθούν στατιστικά στοιχεία για τον αντίπαλο τότε το robot συνεχίζει
			 * την κίνηση ευθεία.
			 */
			order.speed=8;
			order.movingAngle = WallSmoothing.run(_movingArea, wallMargin, _mineRobot, order.movingAngle,
					WallSmoothing.ORIENTATION_LEFT);
			return order;
		} else {
			// TODO Να βρίσκει τρόπο σύμφωνα με τα στατιστικά του αντιπάλου να την
			// αποφεύγει.
			order = new MovingOrder(_mineRobot.heading, 5);
			order.movingAngle = WallSmoothing.run(_movingArea, wallMargin, _mineRobot, order.movingAngle,
					WallSmoothing.ORIENTATION_LEFT);
		}
		return order;
	} // end of run()

	private Wave findClosestWave() {

		/* Βρίσκει την επίθεση που θα χτυπήσει πρώτη. */

		final double[] minDistance = { Double.MAX_VALUE };
		final Wave[] closestWave = { null };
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
		ArrayList<Wave> waveForDelete = new ArrayList<Wave>();
		this.waveList.forEach(wave -> {
			double distancefromStartPointToMineRobot = wave.getWaveStartPoint().distance(_mineRobot);
			// Αν η απόσταση που έχει διανύσει το κύμα είναι μεγαλύτερη από την απόσταση από
			// την αρχή του κύματος έως το robot μας τότε διαγράφεται.
			if (wave.getDistanceTravelled() > (distancefromStartPointToMineRobot + 50)) {
				waveForDelete.add(wave);
			}
		});
		waveList.removeAll(waveForDelete);
		return;
	} // end of onNewTurnEvent(StatusEvent)

	@Override
	public void onRoundEnded(RoundEndedEvent event) {
		waveList.clear();
	}

	@Override
	public void onNewEnemyAttack(IEnemyAttack newAttack) {
		Wave wave = new Wave(newAttack);
		waveList.add(wave);
		System.out.println("New wave added");

	} // end of onNewEnemyAttack

	@Override
	public void onPaint(Graphics2D paint) {
		super.onPaint(paint);
		System.out.println(waveList.size());
		waveList.forEach(wave->wave.onPaint(paint));
	}
	

} // end of class WaveSurfer
