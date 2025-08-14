package gre.svman4.guns.LearningGuns.DeepQGun;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import gre.svman4.attack.Attack;
import gre.svman4.guns.GunInformation;
import gre.svman4.guns.LearningGuns.LearningGun;
import gre.svman4.guns.LearningGuns.NeuralNetwork;
import gre.svman4.useful.RobotState;
import gre.svman4.useful.SuccessRateBuffer;
import robocode.AdvancedRobot;
import robocode.RobocodeFileOutputStream;
import robocode.RoundEndedEvent;
import robocode.Rules;

public class DeepQLearningGun extends LearningGun {
	private static final int NUM_INPUTS = 4;
	private static final int NUM_ACTIONS = 60; // -15 to +15 degrees converted to radian equivalents
	private static final double MAX_ANGLE = 2 * Math.toRadians(20); // Maximum angle in radians
	private static NeuralNetwork nn = new NeuralNetwork(NUM_INPUTS, 200, NUM_ACTIONS);
	private static double explorationRate = 0.1;
	private SuccessRateBuffer successRateMonitor = new SuccessRateBuffer(50);
	private AdvancedRobot advancedRobot;

	// Variables for onPaint visualization
	private double[] lastQValues;
	private int lastChosenAction;

	public DeepQLearningGun(RobotState robot, AdvancedRobot advancedRobot) {
		super(robot);
		this.advancedRobot = advancedRobot;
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
	public void onNewLearningAttackFound(Attack attack) {
		if (attack == null || attack.targetLog == null || attack.shooterLog == null) {
			return;
		}
		if (attack.hitTargetLog == null) {
			return;
		}
		/**
		 * Η γωνία που θα έπρεπε να έχει επιλέξει το robot.
		 */
		double offsetAngle = attack.getAttackingDiffAngle();
		int currectAction = getActionFromAngle(offsetAngle);
		// Κατασκευή της αρχικής κατάστασης (state) από την επίθεση
		double[] initialState = new double[NUM_INPUTS];
		double distance = attack.shooterLog.robotPoint.distance(attack.targetLog.robotPoint);
		double velocity = attack.targetLog.robotPoint.velocity;
		double heading = attack.targetLog.robotPoint.heading;
		double advancingVelocity = attack.targetLog.advancingVelocity;

		// Το αρχικό state
		initialState = getState(distance, velocity, heading, advancingVelocity);

		int action = selectAction(initialState);
		/**
		 * Η γωνία που υπολογίζει το όπλο πως θα έπρεπε να ρίξει.
		 */
		// double hitAngle = getAngleFromAction(action);
		/**
		 * Το σφάλμα σε μοίρες που έχει το όπλο.
		 */
		// double hitAnglediff = offsetAngle - hitAngle;

		double reward = 0;
		if (action == currectAction) {
			reward = 1;
			this.successRateMonitor.insertRate(true);

		} else {
			this.successRateMonitor.insertRate(false);
			reward = -1;
		}
		System.out.printf("success rate %.3f%%\n",successRateMonitor.getSuccess()*100);
		// Κατασκευή της νέας κατάστασης (nextState) από την επίθεση
		double[] nextState = getState(attack.shooterLog.robotPoint.distance(attack.hitTargetLog.robotPoint),
				attack.hitTargetLog.robotPoint.velocity, attack.hitTargetLog.robotPoint.heading,
				attack.hitTargetLog.advancingVelocity);
		// Υπολογισμός του μέγιστου Q-value για την nextState
		double[] nextQValues = nn.predict(nextState);
		double maxNextQ = Double.NEGATIVE_INFINITY;
		for (double q : nextQValues) {
			if (q > maxNextQ) {
				maxNextQ = q;
			}
		}
		// Υπολογισμός του target Q-value
		double[] targetQ = nn.predict(initialState);

		targetQ[action] = reward + 0.9 * maxNextQ; // Discount factor 0.9

		// Εκπαίδευση του νευρωνικού δικτύου με backpropagation
		nn.backpropagate(initialState, targetQ);

	} // end of onNewLearningAttackFound

	private double[] getState(double distance, double velocity, double heading, double advancingVelocity) {
		double[] nextState = new double[NUM_INPUTS];

		nextState[0] = distance / maxDistance;
		nextState[1] = (velocity + Rules.MAX_VELOCITY) / (2 * Rules.MAX_VELOCITY);
		nextState[2] = heading / (2 * Math.PI);
		nextState[3] = (advancingVelocity + Rules.MAX_VELOCITY) / (2 * Rules.MAX_VELOCITY);
		return nextState;
	} // end of getState

	private int selectAction(double[] state) {

		lastQValues = nn.predict(state);

		if (Math.random() < explorationRate) {
			lastChosenAction = (int) (Math.random() * NUM_ACTIONS);
		} else {
			lastChosenAction = nn.getBestAction(state);
		}
		return lastChosenAction;
	}

	private double[] getCurrentState() {
		if (target == null) {
			return new double[NUM_INPUTS];
		}
		double distance = target.distance(_mineRobot);
		double velocity = target.velocity;

		return getState(distance, velocity, target.heading, target.getAdvancingVelocity(_mineRobot));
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
			if (oos != null)
				try {
					oos.close();
				} catch (IOException e) {
				}
			if (rfos != null)
				try {
					rfos.close();
				} catch (IOException e) {
				}

		}
	} // end of save

	private void load() {
		try (FileInputStream rfis = new FileInputStream(advancedRobot.getDataFile("deepq.dat"));
				ObjectInputStream ois = new ObjectInputStream(rfis)) {

			NeuralNetwork loadNN = (NeuralNetwork) ois.readObject();
			if (loadNN.equals(nn) == true) {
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
		double minQ = Double.MAX_VALUE;
		double maxQ = Double.MIN_VALUE;
		for (double q : lastQValues) {
			if (q < minQ)
				minQ = q;
			if (q > maxQ)
				maxQ = q;
		}

		double qRange = maxQ - minQ;
		if (qRange == 0)
			qRange = 1; // Avoid division by zero

		// Draw a line for each possible action
		for (int i = 0; i < NUM_ACTIONS; i++) {
			// Calculate angle in radians (-MAX_ANGLE to +MAX_ANGLE)
			double angle = ((i - NUM_ACTIONS / 2.0) / (NUM_ACTIONS / 2.0)) * MAX_ANGLE;
			double gunHeading = _mineRobot.getAngleTo(target);
			double absoluteAngle = gunHeading + angle;

			// Normalize Q-value to a 0-1 range for color
			double normalizedQ = (lastQValues[i] - minQ) / qRange;

			// Set color based on Q-value (red -> yellow/orange)
			int r = 255;
			int green = (int) (255 * normalizedQ);
			int b = 0;
			int alpha = 50 + (int) (150 * normalizedQ); // More confident predictions are more opaque
			g.setColor(new Color(r, green, b, alpha));

			// Draw the line
			double startX = _mineRobot.getX();
			double startY = _mineRobot.getY();
			double endX = startX + Math.sin(absoluteAngle) * 200; // Line length 200
			double endY = startY + Math.cos(absoluteAngle) * 200;
			g.drawLine((int) startX, (int) startY, (int) endX, (int) endY);
		}

		// Draw the chosen action in bright green
		double chosenAngle = getAngleFromAction(lastChosenAction);// ((lastChosenAction - NUM_ACTIONS / 2.0) /
																	// (NUM_ACTIONS / 2.0)) * MAX_ANGLE;
		double absoluteChosenAngle = _mineRobot.getAngleTo(target) + chosenAngle;
		g.setColor(new Color(0, 255, 0, 200));
		g.setStroke(new BasicStroke(2)); // Make it thicker

		double startX = _mineRobot.getX();
		double startY = _mineRobot.getY();
		double endX = startX + Math.sin(absoluteChosenAngle) * 250; // Make it longer
		double endY = startY + Math.cos(absoluteChosenAngle) * 250;
		g.drawLine((int) startX, (int) startY, (int) endX, (int) endY);

		// Reset stroke
		g.setStroke(new BasicStroke(1));

		// Display success rate
		g.setColor(Color.WHITE);
		String successText = String.format("Success Rate: %.1f%%", successRateMonitor.getSuccess() * 100);
		g.drawString(successText, 10, 15);
	}

	@Override
	public GunInformation getFiringInformation() {
		if (target == null) {
			return null;
		}
		nn.predict(getCurrentState());
		int action = selectAction(getCurrentState());

		// Calculate angle in radians (-MAX_ANGLE to +MAX_ANGLE)
		double angleOffset = getAngleFromAction(action);
		double angle = _mineRobot.getAngleTo(target) + angleOffset;
		return new GunInformation(angle, BULLET_POWER);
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

	private static final double BULLET_POWER = 1;

	public void setbattleField(java.awt.geom.Rectangle2D.Double _battleField) {
		maxDistance = Math.sqrt(Math.pow(_battleField.width, 2) + Math.pow(_battleField.height, 2));
	} // end of setbattleField
} // end of class
