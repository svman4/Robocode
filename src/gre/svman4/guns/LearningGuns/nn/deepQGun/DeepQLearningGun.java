package gre.svman4.guns.LearningGuns.nn.deepQGun;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import gre.svman4.guns.CalculateBulletPower;
import gre.svman4.guns.GunInformation;
import gre.svman4.guns.ICalculateBulletPower;
import gre.svman4.guns.LearningGuns.IAttack;
import gre.svman4.guns.LearningGuns.LearningGun;
import gre.svman4.guns.LearningGuns.nn.NeuralNetwork;
import gre.svman4.useful.IBattleStatusListener;
import gre.svman4.useful.RobotState;
import gre.svman4.useful.SuccessRateBuffer;
import robocode.AdvancedRobot;
import robocode.RobocodeFileOutputStream;
import robocode.RoundEndedEvent;
import robocode.Rules;
import robocode.StatusEvent;

public class DeepQLearningGun extends LearningGun implements IBattleStatusListener {
	private static final int NUM_INPUTS = 5;
	private static final int NUM_ACTIONS = 40; // -15 to +15 degrees converted to radian equivalents
	private static final double MAX_ANGLE = 2 * Math.toRadians(20); // Maximum angle in radians
	private static NeuralNetwork nn = new NeuralNetwork(NUM_INPUTS, 60, NUM_ACTIONS);

	private static double explorationRate = 0.00;
	private SuccessRateBuffer successRateMonitor = new SuccessRateBuffer(100);
	private AdvancedRobot advancedRobot;

	// Variables for onPaint visualization
	private double[] lastQValues;
	private int lastChosenAction;
	private ICalculateBulletPower bulletPowerCalculator;

	public DeepQLearningGun(RobotState robot, AdvancedRobot advancedRobot, CalculateBulletPower calculateBulletPower) {
		super(robot);
		this.advancedRobot = advancedRobot;
		bulletPowerCalculator = calculateBulletPower;

		load();
	}

	@Override
	public String getName() {
		return "DeepQ";
	}

	@Override
	public void onRoundEnded(RoundEndedEvent event) {

		save();
	}

	@Override
	public void onNewLearningAttackFound(IAttack att) {
		if (att == null || !(att instanceof IDeepQLearningGunAttack) ){
			return;
		}
		IDeepQLearningGunAttack attack=(IDeepQLearningGunAttack) att;

		/**
		 * Η γωνία που θα έπρεπε να έχει επιλέξει το robot.
		 */
		double offsetAngle = attack.getAttackingDiffAngle();
		int currectAction = getActionFromAngle(offsetAngle);
		// Κατασκευή της αρχικής κατάστασης (state) από την επίθεση
		double[] initialState = new double[NUM_INPUTS];
		double distanceWhenShooting = attack.getDistanceWhenShooting();
		double velocityWhenShooting = attack.getTargetVelocityWhenShooting();
		double headingWhenShooting = attack.getTargetHeadingWhenShooting();
		double advancingVelocityWhenShooting = attack.getTargetAdvancingVelocityWhenShooting();
		double bulletPower = this.getBulletPower(attack.getAttackVelocity());
		// Το αρχικό state
		initialState = getState(distanceWhenShooting, velocityWhenShooting, headingWhenShooting, advancingVelocityWhenShooting, bulletPower);

		int action = selectAction(initialState, true);
		/**
		 * Η γωνία που υπολογίζει το όπλο πως θα έπρεπε να ρίξει.
		 */
		// double hitAngle = getAngleFromAction(action);
		/**
		 * Το σφάλμα σε μοίρες που έχει το όπλο.
		 */
		// double hitAnglediff = offsetAngle - hitAngle;
		boolean isHit = action == currectAction;
		double reward = getRewards(attack.isReal(), isHit);

		successRateMonitor.insertRate(isHit);
		double distanceWhenHitting = attack.getDistanceWhenHitting();
		double velocityWhenHitting = attack.getTargetVelocityWhenHitting();
		double headingWhenSHitting = attack.getTargetHeadingWhenHitting();
		double advancingVelocityWhenHitting = attack.getTargetAdvancingVelocityWhenHitting();
		// Κατασκευή της νέας κατάστασης (nextState) από την επίθεση
		double[] nextState = getState(distanceWhenHitting,
				velocityWhenHitting, headingWhenSHitting,
				advancingVelocityWhenHitting, bulletPower);
		// Υπολογισμός του μέγιστου Q-value για την nextState
		double[] nextQValues = nn.predict(nextState);
		double maxNextQ = Double.NEGATIVE_INFINITY;
		for (double q : nextQValues) {
			if (q > maxNextQ) {
				maxNextQ = q;
			}
		}
//		// Υπολογισμός του target Q-value
		// Get current Q values
	    double[] targetQ = nn.predict(initialState);
	    
	    // Spread reward to neighboring actions with Gaussian distribution
	    double sigma = NUM_ACTIONS / 8.0; // Controls how far the reward spreads
	    for (int offsetAction = 0; offsetAction < targetQ.length; offsetAction++) {
	        double distanceToCorrect = Math.abs(offsetAction - action);
	        double weight = Math.exp(-(distanceToCorrect * distanceToCorrect) / (2 * sigma * sigma));
	        double adjustedReward = weight * reward;
	        
	        // Update target Q value for this action
	        targetQ[offsetAction] = adjustedReward + 0.9 * maxNextQ; // Discount factor 0.9
	    }
	    
	    // Train the neural network
	    nn.backpropagate(initialState, targetQ);

	} // end of onNewLearningAttackFound

	private double getRewards(boolean isReal, boolean isHit) {
		if (isReal && isHit == true) {
			// Η επίθεση ήταν αληθινή και το robot βρήκε το στόχο.
			return 1;

		} else if (isReal == true && isHit == false) {
			// Η επίθεση ήταν αληθινή και το robot αστόχησε
			return -0.8;
		} else if (isReal == false && isHit == true) {
			// η επίθεση ήταν εικονική, το robot βρήκε το στόχο.
			return 0.6;
		} else if (isReal == false && isHit == false) {
			// Η επίθεση ήταν εικονική το robot αστόχησε.
			return -0.1;
		}
		return 0;
	} // end of getRewards

	private double[] getState(double distance, double velocity, double heading, double advancingVelocity,
			double bulletPower) {
		double[] nextState = new double[NUM_INPUTS];

		nextState[0] = distance / maxDistance;
		nextState[1] = (velocity + Rules.MAX_VELOCITY) / (2 * Rules.MAX_VELOCITY);
		nextState[2] = heading / (2 * Math.PI);
		nextState[3] = (advancingVelocity + Rules.MAX_VELOCITY) / (2 * Rules.MAX_VELOCITY);
		nextState[4] = bulletPower / Rules.MAX_BULLET_POWER;
		return nextState;
	} // end of getState

	private int selectAction(double[] state, boolean isTraining) {

		lastQValues = nn.predict(state);

		if (Math.random() < explorationRate) {
			lastChosenAction = (int) (Math.random() * NUM_ACTIONS);
		} else {
			lastChosenAction = nn.getBestAction(state);
		}
		return lastChosenAction;
	}

	private double[] getCurrentState(double bulletPower) {
		if (target == null) {
			return new double[NUM_INPUTS];
		}
		double distance = target.distance(_mineRobot);
		double velocity = target.velocity;

		return getState(distance, velocity, target.heading, target.getAdvancingVelocity(_mineRobot), bulletPower);

	}

	private double MAX_DISTANCE = 1000;
	private double maxDistance = MAX_DISTANCE;

	private void save() {

		RobocodeFileOutputStream rfos = null;
		ObjectOutputStream oos = null;
		try {
			rfos = new RobocodeFileOutputStream(advancedRobot.getDataFile("deepq.dat"));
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

	private void load() {
		try (FileInputStream rfis = new FileInputStream(advancedRobot.getDataFile("deepq.dat"));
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
	public void onPaint(Graphics2D g) {
		if (lastQValues == null) {
			return;
		}
		// Find min and max Q-values for color normalization
		double minQ = 60;
		double maxQ = -60;
		for (double q : lastQValues) {
			if (q < minQ) {
				minQ = q;
			}
			if (q >= maxQ) {
				maxQ = q;
			}
		}

		double qRange = maxQ - minQ;
		if (qRange == 0) {
			qRange = 1; // Avoid division by zero
		}
		double gunHeading = _mineRobot.getAngleTo(target);
		double distance = 200;
		// Draw a line for each possible action
		for (int i = 0; i < NUM_ACTIONS; i++) {
			// Calculate angle in radians (-MAX_ANGLE to +MAX_ANGLE)
			double angle = ((i - NUM_ACTIONS / 2.0) / (NUM_ACTIONS / 2.0)) * MAX_ANGLE;

			double absoluteAngle = gunHeading + angle;
			double Q = lastQValues[i];

			// 4. Ορισμός χρώματος και πάχους
			// g.setColor(new Color(r, green, b, alpha));
			if (lastChosenAction == i) {
				g.setColor(new Color(0, 255, 0, 200));
				distance = 250;
			} else {
				g.setColor(getColor(minQ, Q, maxQ));
				distance = 200;
			}
			// Draw the line
			double startX = _mineRobot.getX();
			double startY = _mineRobot.getY();
			double endX = startX + Math.sin(absoluteAngle) * distance; // Line length 200
			double endY = startY + Math.cos(absoluteAngle) * distance;
			g.drawLine((int) startX, (int) startY, (int) endX, (int) endY);
		}


		// Reset stroke
		g.setStroke(new BasicStroke(1));

//		// 4. Πληροφορίες επιδόσεων (με σκίαση για αναγνωσιμότητα)
//		String successText = String.format("Success: %.1f%%", successRateMonitor.getSuccess() * 100);
//		String exploreText = String.format("Explore: %.1f%%", explorationRate * 100);
//		String confidenceText = String.format("Confidence: %.1f%%",
//				((lastQValues[lastChosenAction] - minQ) / qRange) * 100);
//		g.setColor(Color.WHITE);
//		g.drawString(successText, 10, 15);
		//g.drawString(confidenceText, 10, 35);
//		drawTextWithShadow(g, successText, 10, 15);

//		drawTextWithShadow(g, confidenceText, 10, 55); 

		// Εμφανίζει τα QValues στην οθόνη
//		StringBuffer builder=new StringBuffer();
//		for (double q : lastQValues ) {
//			String info=String.format("%.2f ", q);
//			builder.append(info);
//		}
//		drawTextWithShadow(g, builder.toString(), 10, 75);
	}

	@Override
	public GunInformation getFiringInformation() {
		if (target == null) {
			return null;
		}

		double bulletPower = bulletPowerCalculator.calculate(_mineRobot, target);
		int action = selectAction(getCurrentState(bulletPower), false);

		// Calculate angle in radians (-MAX_ANGLE to +MAX_ANGLE)
		double angleOffset = getAngleFromAction(action);
		double angle = _mineRobot.getAngleTo(target) + angleOffset;
		return new GunInformation(angle, bulletPower);
	} // end of getFiringInformation

	private int getActionFromAngle(double angle) {
		int action = (int) ((NUM_ACTIONS / 2) * ((angle / MAX_ANGLE) + 1));
		return action;
	}

	private double getAngleFromAction(int action) {
		// Calculate angle in radians (-MAX_ANGLE to +MAX_ANGLE)
		double angleOffset = ((action - (NUM_ACTIONS / 2.0)) / (NUM_ACTIONS / 2)) * MAX_ANGLE;
		return angleOffset;
	}

	public void setbattleField(java.awt.geom.Rectangle2D.Double _battleField) {
		maxDistance = Math.sqrt(Math.pow(_battleField.width, 2) + Math.pow(_battleField.height, 2));
	} // end of setbattleField

	@Override
	public void onNewTurnEvent(StatusEvent event) {
		return;
	}
	
} // end of class
