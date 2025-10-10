package gre.svman4.guns.LearningGuns.nn.nnGun;

import java.awt.Color;
import java.awt.Graphics2D;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import gre.svman4.guns.GunInformation;
import gre.svman4.guns.ICalculateBulletPower;
import gre.svman4.guns.LearningGuns.IAttack;
import gre.svman4.guns.LearningGuns.LearningGun;
import gre.svman4.guns.LearningGuns.nn.NeuralNetwork;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.IBattleStatusListener;
import gre.svman4.useful.RobotState;
import robocode.AdvancedRobot;
import robocode.RobocodeFileOutputStream;
import robocode.RoundEndedEvent;
import robocode.Rules;
import robocode.StatusEvent;
import robocode.util.Utils;

public class NNGun extends LearningGun implements IBattleStatusListener {

	private static final String NN_FILENAME = "NNGun.dat";
	private static final int NUM_INPUTS = 5;
	private static final int NUM_ACTIONS = 30;
	private static NeuralNetwork nn ;

	private ICalculateBulletPower bulletPowerCalculator;
	// for paint method
	private double[] paintNNGuess;
	private double paintShootingAngle;
	private double paintQValue;
	private double paintBulletPower;
	private AdvancedRobot advancedRobot;

	public NNGun(RobotState mineRobot, ICalculateBulletPower calculateBulletPower,AdvancedRobot advancedRobot) {
		super(mineRobot);
		bulletPowerCalculator = calculateBulletPower;
		this.advancedRobot=advancedRobot;
		nn= new NeuralNetwork(NUM_INPUTS,NUM_ACTIONS, 90,30);
		load();

	}
	private void load() {
		try (FileInputStream rfis = new FileInputStream(advancedRobot.getDataFile(NN_FILENAME));
				ObjectInputStream ois = new ObjectInputStream(rfis)) {

			NeuralNetwork loadNN = (NeuralNetwork) ois.readObject();
			if (loadNN.equals(nn)) {
				// Διαβάζει το αρχείο μόνο αν τα δύο νευρωνικά είναι τα ίδια(input,hidden,output
				// number)
				nn = loadNN;
				System.out.println("Read nn");
			} else {
				System.out.println("no identical nn. Ignore loaded nn");
			}

		} catch (IOException | ClassNotFoundException e) {
			// File not found or error, start with a new network
			advancedRobot.out.println("No saved neural network found, starting fresh.");
		}
	}
	@Override
	public void onNewLearningAttackFound(IAttack attack) {
		double bulletPower = bulletPowerCalculator.calculate(attack.getShooterMotionStateWhenShooting(),attack.getTargetRobotStateWhenShooting());
		double heading = attack.getTargetHeadingWhenShooting();
		double lateralVelocity = attack.getTargetLateralVelocityWhenShooting();
		double advancedVelocity = attack.getTargetAdvancingVelocityWhenShooting();
		double enemyEnergy = attack.getTargetEnergyWhenShooting();
		double state[] = getNormalizedState(bulletPower, heading, lateralVelocity, advancedVelocity, enemyEnergy);
		int lateralDirection=attack.getTargetLateralDirectionWhenShooting();
		double nnGuess[] = nn.predict(state);
		/**
		 * Σε αυτό το bins έπρεπε να έχει επιλέξει το nn.
		 */
		int factorIndex;

		final double offsetAngle = attack.getAttackingDiffAngle();

		double factor = (Utils.normalRelativeAngle(offsetAngle)
				/ attack.getTargetMaxEscapeAngleWhenShooting());
		factor*=lateralDirection;
		
		factorIndex = (int) limit(0, factor * ((NUM_ACTIONS - 1) / 2) + ((NUM_ACTIONS - 1) / 2),
				NUM_ACTIONS - 1);
		
		double training[]=new double[nnGuess.length];
		for (int i =0 ; i<training.length; i++ ) {
			training[i]=1/(Math.pow(i-factorIndex,2)+1);
		}
		nn.backpropagate(state, training);
	} // end of onNewLearningAttackFound

	@Override
	public void onNewTurnEvent(StatusEvent event) {
		return;

	} // end of onNewTurnEvent

	@Override
	public GunInformation getFiringInformation() {
		if (this.target == null || target.alive == false) {
			// Αν ο στόχος είναι νεκρός ή δεν έχει ορισθεί ακόμη επιστρέφει χωρίς
			// αποτέλεσμα.
			return null;
		}
		// Υπολογίζει την δύναμη της σφαίρας
		double bulletPower = bulletPowerCalculator.calculate(_mineRobot, target);
		double heading = target.heading;
		double lateralVelocity = target.getLateralVelocity(_mineRobot);
		double advancedVelocity = target.getAdvancingVelocity(_mineRobot);
		double enemyEnergy = target.energy;
		double state[] = getNormalizedState(bulletPower, heading, lateralVelocity, advancedVelocity, enemyEnergy);
		double nnGuess[] = nn.predict(state);
		

		// Βρίσκει τη προτεινόμενη γωνία στόχευσης σύμφωνα με το ΝΝ.
		double qValue = Double.MIN_VALUE;
		int bestValueBin = NUM_ACTIONS / 2;
		for (int i = 0; i < NUM_ACTIONS; i++) {
			if (qValue < nnGuess[i]) {
				qValue = nnGuess[i];
				bestValueBin = i;
			}
		}
		paintQValue = qValue;
		paintNNGuess = nnGuess;
		paintBulletPower=bulletPower;
		
		double shootingAngle = getShootingAngle(bestValueBin, bulletPower);
		paintShootingAngle = shootingAngle;
		return new GunInformation(shootingAngle, bulletPower);
	} // end of getFiringInformation

	/**
	 * Επιστρέφει τη γωνία στόχευσης.
	 * 
	 * @param mostVisitedBin
	 * @return Η γωνία στόχευσης σε rad.
	 */
	private double getShootingAngle(int mostVisitedBin, double bulletPower) {
		double directAngle = _mineRobot.getAngleTo(target);

		double binWidth = target.getMaxEscapeAngle(Rules.getBulletSpeed(bulletPower))
				/ (double) ((NUM_ACTIONS - 1) / 2);
		int lateralDirection=_mineRobot.getLateralDirection(target);
		double angle = lateralDirection*binWidth * (mostVisitedBin - ((NUM_ACTIONS - 1) / 2));

		double shootingAngle = directAngle + angle;
		return shootingAngle;
	}

	private double[] getNormalizedState(double bulletPower, double heading, double lateralVelocity,
			double advancedVelocity, double enemyEnergy) {
		double[] state = new double[5];
		state[0] = bulletPower / Rules.MAX_BULLET_POWER;
		state[1] = heading / (2 * Math.PI);
		state[2] = (lateralVelocity + Rules.MAX_VELOCITY) / (2 * Rules.MAX_VELOCITY);
		state[3] = (advancedVelocity + Rules.MAX_VELOCITY) / (2 * Rules.MAX_VELOCITY);
		if (enemyEnergy > 100) {
			state[4] = 100;
		} else {
			state[4] = enemyEnergy;
		}

		return state;
	} // end of getNormalizedState

	@Override
	public void onPaint(Graphics2D paint) {
		if (target == null || !target.alive) {
			return;
		}
		if (paintNNGuess==null) {
			return ;
		}
		// Υπολογισμός ελάχιστης και μέγιστης τιμής για κανονικοποίηση χρωμάτων

		double maxValueBins = paintNNGuess[0];
		double minValueBins = paintNNGuess[0];
		for (int j = 1; j < paintNNGuess.length; j++) {
			if (paintNNGuess[j] < minValueBins) {
				minValueBins = paintNNGuess[j];
			} else if (paintNNGuess[j] > maxValueBins) {
				maxValueBins = paintNNGuess[j];
			}
		}
		double distanceToTarget = 200;
		// Σχεδίαση των bins ως κύκλους με βαθμωτό χρώμα και μέγεθος
		FieldPoint temp1 = new FieldPoint();
		for (int j = 0; j < paintNNGuess.length; j++) {
			double angle = getShootingAngle(j, paintBulletPower);
			temp1.setLocation(_mineRobot.project(distanceToTarget, angle));
			
			// Χρώμα από πράσινο (υψηλή πιθανότητα) έως κόκκινο (χαμηλή πιθανότητα)
			float hue = (float) ((paintNNGuess[j] - minValueBins) / (maxValueBins - minValueBins) * 0.4f);
			Color color=(Color.getHSBColor(hue, 1.0f, 1.0f));
			drawPoint(paint,temp1,color);
			
		}

		// Σχεδίαση της επιλεγμένης γωνίας στόχευσης με κόκκινο βέλος
		FieldPoint startPoint = _mineRobot.project(distanceToTarget + 30, paintShootingAngle);
		FieldPoint endPoint = _mineRobot.project(distanceToTarget - 20, paintShootingAngle);

		paint.setColor(Color.RED);
		paint.setStroke(new java.awt.BasicStroke(2));
		paint.drawLine((int) startPoint.x, (int) startPoint.y, (int) endPoint.x, (int) endPoint.y);

		// 
		paint.setColor(Color.white);
		String confidenceText = String.format("Confidence : %.2f%%", paintQValue*100);
		paint.drawString(confidenceText, 30, 30);
	} // end of onPaint(Graphics2D)

	private void drawPoint(Graphics2D paint, FieldPoint temp1, Color color) {
		paint.setColor(color);
		paint.drawOval((int)temp1.x-4, (int)temp1.y-4, 8, 8);
		
	}
	@Override
	public void onRoundEnded(RoundEndedEvent event) {

		save();
	}
	private void save() {

		RobocodeFileOutputStream rfos = null;
		ObjectOutputStream oos = null;
		try {
			rfos = new RobocodeFileOutputStream(advancedRobot.getDataFile(NN_FILENAME));
			oos = new ObjectOutputStream(rfos);
			oos.writeObject(nn);
			System.out.println("saving nn");
		} catch (IOException e) {
			advancedRobot.out.println("Error saving neural network: " + e);
		} finally {
			if (oos != null) {
				try {
					oos.close();
				} catch (IOException e) {
				}
			}
			if (rfos != null) {
				try {
					rfos.close();
				} catch (IOException e) {
				}
			}

		}
	} // end of save
	@Override
	public String getName() {
		return "NNGun";
	}

	public void setbattleField(java.awt.geom.Rectangle2D.Double _battleField) {
		return;		
	}
	
	
} // end of class NNGun
