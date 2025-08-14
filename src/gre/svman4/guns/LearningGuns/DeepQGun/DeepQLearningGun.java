package gre.svman4.guns.LearningGuns.DeepQGun;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import gre.svman4.attack.Attack;
import gre.svman4.guns.CalculateBulletPower;
import gre.svman4.guns.GunInformation;
import gre.svman4.guns.ICalculateBulletPower;
import gre.svman4.guns.LearningGuns.LearningGun;
import gre.svman4.guns.LearningGuns.NeuralNetwork;
import gre.svman4.useful.RobotState;
import gre.svman4.useful.SuccessRateBuffer;
import robocode.AdvancedRobot;
import robocode.RobocodeFileOutputStream;
import robocode.RoundEndedEvent;
import robocode.Rules;

public class DeepQLearningGun extends LearningGun {
	private static final int NUM_INPUTS = 5;
	private static final int NUM_ACTIONS = 60; // -15 to +15 degrees converted to radian equivalents
	private static final double MAX_ANGLE = 2 * Math.toRadians(20); // Maximum angle in radians
	private static NeuralNetwork nn = new NeuralNetwork(NUM_INPUTS, 80, NUM_ACTIONS);
	private static double explorationRate = 0.01;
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
		nn.setLearningRate(0.1);
	}

	@Override
	public String getName() {
		return "DeepQ";
	}

	@Override
	public void onRoundEnded(RoundEndedEvent event) {

		save();
	}

	/**
	 * Μετατροπή ταχύτητας σφαίρας (speed) σε ισχύ (power)
	 *
	 * @param speed Η ταχύτητα της σφαίρας (π.χ., 11.0, 17.0)
	 * @return Η ισχύς της σφαίρας (power)
	 */
	public double bulletSpeedToPower(double speed) {
		return (20 - speed) / 3.0;
	}

	@Override
	public void onNewLearningAttackFound(Attack attack) {
		if (attack == null || attack.targetLog == null || attack.shooterLog == null || (attack.hitTargetLog == null)) {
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
		double bulletPower = bulletSpeedToPower(attack.velocity);
		// Το αρχικό state
		initialState = getState(distance, velocity, heading, advancingVelocity, bulletPower);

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
		// Κατασκευή της νέας κατάστασης (nextState) από την επίθεση
		double[] nextState = getState(attack.shooterLog.robotPoint.distance(attack.hitTargetLog.robotPoint),
				attack.hitTargetLog.robotPoint.velocity, attack.hitTargetLog.robotPoint.heading,
				attack.hitTargetLog.advancingVelocity, bulletPower);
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

	private int selectAction(double[] state) {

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
		double minQ = Double.MAX_VALUE;
		double maxQ =-60;
		for (double q : lastQValues) {
			if (q < minQ) {
				minQ = q;
			}
			if (q >= maxQ) {
				maxQ = q;
			}
		}

		double qRange = maxQ - minQ;
		if (qRange == 0)
		 {
			qRange = 1; // Avoid division by zero
		}

		// Draw a line for each possible action
		for (int i = 0; i < NUM_ACTIONS; i++) {
			// Calculate angle in radians (-MAX_ANGLE to +MAX_ANGLE)
			double angle = ((i - NUM_ACTIONS / 2.0) / (NUM_ACTIONS / 2.0)) * MAX_ANGLE;
			double gunHeading = _mineRobot.getAngleTo(target);
			double absoluteAngle = gunHeading + angle;

			// 1. Κανονικοποίηση Q-value στο [0, 1]
			double normalizedQ = (lastQValues[i] - minQ) / qRange;

			// 2. Θερμοχρωματική κλίμακα (blue -> green -> red)
			int r, green, b;
			if (normalizedQ < 0.5) {
			    // Μπλε -> Πράσινο (για normalizedQ 0 έως 0.5)
			    r = 0;
			    green = (int) (255 * (normalizedQ * 2));  // 0 → 255
			    b = (int) (255 * (1 - normalizedQ * 2));  // 255 → 0
			} else {
			    // Πράσινο -> Κόκκινο (για normalizedQ 0.5 έως 1)
			    r = (int) (255 * ((normalizedQ - 0.5) * 2));  // 0 → 255
			    green = (int) (255 * (1 - (normalizedQ - 0.5) * 2));  // 255 → 0
			    b = 0;
			}

			// 3. Δυναμική διαφάνεια και πάχος γραμμής
			int alpha = 100 + (int) (155 * normalizedQ);  // Από ημιδιάφανη (100) → πιο συμπαγής (255)
			float lineWidth = 1 + 3 * (float) normalizedQ;  // Από λεπτό (1px) → παχύ (4px)

			// 4. Ορισμός χρώματος και πάχους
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

		  // 4. Πληροφορίες επιδόσεων (με σκίαση για αναγνωσιμότητα)
	    String successText = String.format("Success: %.1f%%", successRateMonitor.getSuccess() * 100);
	    String exploreText = String.format("Explore: %.1f%%", explorationRate * 100);
	    String confidenceText = String.format("Confidence: %.1f%%", 
	                                         ((lastQValues[lastChosenAction] - minQ) / qRange) * 100);
	    
	    drawTextWithShadow(g, successText, 10, 15);
	    drawTextWithShadow(g, exploreText, 10, 35);
	    drawTextWithShadow(g, confidenceText, 10, 55);
	}
	// Βοηθητική μέθοδος για κείμενο με σκίαση
	private void drawTextWithShadow(Graphics2D g, String text, int x, int y) {
	    g.setColor(Color.BLACK);
	    g.drawString(text, x + 1, y + 1);
	    g.setColor(Color.WHITE);
	    g.drawString(text, x, y);
	}
	@Override
	public GunInformation getFiringInformation() {
		if (target == null) {
			return null;
		}

		double bulletPower = bulletPowerCalculator.calculate(_mineRobot, target);
		int action = selectAction(getCurrentState(bulletPower));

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
} // end of class
