package gre.svman4.guns.LearningGuns;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.HashMap;
import java.util.Map;

import gre.svman4.attack.Attack;
import gre.svman4.guns.GunInformation;
import gre.svman4.useful.RobotState;
import robocode.AdvancedRobot;
import robocode.RobocodeFileOutputStream;
import robocode.RoundEndedEvent;
import robocode.Rules;

public class DeepQLearningGun extends LearningGun {
    private static final int NUM_INPUTS = 2;
    private static final int NUM_ACTIONS = 31; // -15 to +15 degrees converted to radian equivalents
    private static final double MAX_ANGLE = Math.toRadians(15); // Maximum angle in radians
    private static NeuralNetwork nn = new NeuralNetwork(NUM_INPUTS, 12, NUM_ACTIONS);
    private static double explorationRate = 0.1;
    private static Map<Long, double[]> pendingAttacks = new HashMap<>();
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
    	pendingAttacks.clear();
        save();
    }

    @Override
    public void onNewLearningAttackFound(Attack attack) {
        if (pendingAttacks.containsKey(attack.startTime)) {
            double[] initialState = pendingAttacks.get(attack.startTime);
            double reward = (attack.hasHit()) ? 1.0 : -1.0;

            double[] nextState = getCurrentState();
            double maxNextQ = nn.predict(nextState)[0];
            for (double q : nn.predict(nextState)) {
                if (q > maxNextQ) {
                    maxNextQ = q;
                }
            }

            double[] targetQ = nn.predict(initialState);
            int action = getActionFromAttack(attack);
            targetQ[action] = reward + 0.9 * maxNextQ; // Learning rate and discount factor

            nn.backpropagate(initialState, targetQ);
            pendingAttacks.remove(attack.startTime);
        }
    }

    private int selectAction() {
        double[] state = getCurrentState();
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
        
        return new double[]{distance / MAX_DISTANCE, (velocity + Rules.MAX_VELOCITY) / (2 * Rules.MAX_VELOCITY)}; // Normalize
    }
    
    private double MAX_DISTANCE = 1000;

    private int getActionFromAttack(Attack attack) {
        // This needs to be implemented based on how you log actions
        // For now, returning a placeholder
        return 0;
    }

    private void save() {
        try (RobocodeFileOutputStream rfos = new RobocodeFileOutputStream(advancedRobot.getDataFile("deepq.dat"));
             ObjectOutputStream oos = new ObjectOutputStream(rfos)) {
            oos.writeObject(nn);
        } catch (IOException e) {
            advancedRobot.out.println("Error saving neural network: " + e);
        }
    }

    private void load() {
        try (FileInputStream rfis = new FileInputStream(advancedRobot.getDataFile("deepq.dat"));
             ObjectInputStream ois = new ObjectInputStream(rfis)) {
            nn = (NeuralNetwork) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            // File not found or error, start with a new network
            advancedRobot.out.println("No saved neural network found, starting fresh.");
        }
    }

    @Override
    public void onPaint(Graphics2D g) {
        if ( lastQValues == null) {
            return;
        }

        // Find min and max Q-values for color normalization
        double minQ = Double.MAX_VALUE;
        double maxQ = Double.MIN_VALUE;
        for (double q : lastQValues) {
            if (q < minQ) minQ = q;
            if (q > maxQ) maxQ = q;
        }

        double qRange = maxQ - minQ;
        if (qRange == 0) qRange = 1; // Avoid division by zero

        // Draw a line for each possible action
        for (int i = 0; i < NUM_ACTIONS; i++) {
            // Calculate angle in radians (-MAX_ANGLE to +MAX_ANGLE)
            double angle = ((i - NUM_ACTIONS / 2.0) / (NUM_ACTIONS / 2.0)) * MAX_ANGLE;
            double gunHeading = advancedRobot.getGunHeadingRadians();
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
        double chosenAngle = ((lastChosenAction - NUM_ACTIONS / 2.0) / (NUM_ACTIONS / 2.0)) * MAX_ANGLE;
        double absoluteChosenAngle = advancedRobot.getGunHeadingRadians() + chosenAngle;
        g.setColor(new Color(0, 255, 0, 200));
        g.setStroke(new BasicStroke(2)); // Make it thicker

        double startX = _mineRobot.getX();
        double startY = _mineRobot.getY();
        double endX = startX + Math.sin(absoluteChosenAngle) * 250; // Make it longer
        double endY = startY + Math.cos(absoluteChosenAngle) * 250;
        g.drawLine((int) startX, (int) startY, (int) endX, (int) endY);

        // Reset stroke
        g.setStroke(new BasicStroke(1));
    }

    @Override
    public GunInformation getFiringInformation() {
        if (target == null) {
            return null;
        }
        int action = selectAction();
        // Calculate angle in radians (-MAX_ANGLE to +MAX_ANGLE)
        double angleOffset = ((action - NUM_ACTIONS / 2.0) / (NUM_ACTIONS / 2.0)) * MAX_ANGLE;
        double angle = _mineRobot.getAngleTo(target) - angleOffset;
        return new GunInformation(angle, BULLET_POWER);
    }
    
    private static final double BULLET_POWER = 1;
}