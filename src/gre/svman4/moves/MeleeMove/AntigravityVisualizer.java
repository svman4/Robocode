package gre.svman4.moves.MeleeMove;

import gre.svman4.enemies.Enemy;
import gre.svman4.leonidas.IPositionHolderInfo;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.LastPositionHolder;
import gre.svman4.useful.RobotState;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * A test class to visualize the forces calculated by AntigravityMovement.
 * It generates an image representing the battlefield where each pixel's color
 * corresponds to the force vector (angle and magnitude) at that point.
 * This version includes a GUI with sliders to dynamically adjust force parameters.
 */
public class AntigravityVisualizer extends JFrame {

    private final int battlefieldWidth = 800;
    private final int battlefieldHeight = 600;

    private BufferedImage image;
    private final ImagePanel imagePanel;

    private final JSlider wallForceSlider;
    private final JSlider enemyForceSlider;
    private final JSlider dampingFactorSlider;

    private final JLabel wallForceLabel;
    private final JLabel enemyForceLabel;
    private final JLabel dampingFactorLabel;

    private double wallForceMultiplier = 200;
    private double enemyForceMultiplier = 1000;
    private double lastPointForceDampingFactor = 1.5;

    private final RobotState myRobot;
    private final HashMap<String, Enemy> enemies;
    private final LastPositionHolder lastPositionHolder;

    public AntigravityVisualizer() {
        setTitle("Antigravity Force Visualizer");
        setSize(battlefieldWidth, battlefieldHeight + 150); // Extra space for controls
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 1. Setup mock robot and enemy positions
        myRobot = new RobotState();
        myRobot.x = 400;
        myRobot.y = 300;
        myRobot.energy = 100;

        enemies = HashMap<>();
        RobotState enemy1 = new RobotState();
        enemy1.x = 100;
        enemy1.y = 100;
        enemies.add(enemy1);


        IPositionHolderInfo tempInterface=new IPositionHolderInfo() {
			
			@Override
			public double getMaxTimeForSaveNewLastPosition() {
				return 50;
			}
			
			@Override
			public double getMaxDistanceForSaveNewLastPosition() {
				return 50;
			}
		};
		lastPositionHolder = new LastPositionHolder(tempInterface, new RobotState(100, 100));
        lastPositionHolder.refresh(new RobotState(200, 200));
        lastPositionHolder.refresh(new RobotState(350, 250));

        // 2. Create the image panel
        imagePanel = new ImagePanel();
        add(imagePanel, BorderLayout.CENTER);

        // 3. Create control panel with sliders
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new GridLayout(3, 3, 10, 5));

        // Wall Force Slider
        wallForceSlider = new JSlider(0, 1000, (int) wallForceMultiplier);
        wallForceLabel = new JLabel("Wall Force: " + wallForceMultiplier, SwingConstants.CENTER);
        controlPanel.add(new JLabel("Wall Multiplier:", SwingConstants.RIGHT));
        controlPanel.add(wallForceSlider);
        controlPanel.add(wallForceLabel);

        // Enemy Force Slider
        enemyForceSlider = new JSlider(0, 5000, (int) enemyForceMultiplier);
        enemyForceLabel = new JLabel("Enemy Force: " + enemyForceMultiplier, SwingConstants.CENTER);
        controlPanel.add(new JLabel("Enemy Multiplier:", SwingConstants.RIGHT));
        controlPanel.add(enemyForceSlider);
        controlPanel.add(enemyForceLabel);

        // Damping Factor Slider (using integers for slider, converting to double)
        dampingFactorSlider = new JSlider(100, 300, (int) (lastPointForceDampingFactor * 100));
        dampingFactorLabel = new JLabel("Damping Factor: " + lastPointForceDampingFactor, SwingConstants.CENTER);
        controlPanel.add(new JLabel("Damping Factor:", SwingConstants.RIGHT));
        controlPanel.add(dampingFactorSlider);
        controlPanel.add(dampingFactorLabel);

        add(controlPanel, BorderLayout.SOUTH);

        // 4. Add listeners to update visualization on slider change
        SliderListener listener = new SliderListener();
        wallForceSlider.addChangeListener(listener);
        enemyForceSlider.addChangeListener(listener);
        dampingFactorSlider.addChangeListener(listener);

        // 5. Initial visualization
        updateVisualization();
    }

    private void updateVisualization() {
        // Create a new buffered image for drawing
        image = new BufferedImage(battlefieldWidth, battlefieldHeight, BufferedImage.TYPE_INT_RGB);

        // Mock IAntigravityMovementInfo to provide parameters from sliders
        IAntigravityMovementInfo props = new IAntigravityMovementInfo() {
            @Override
            public double getAntigravityWallForceMultiplier() { return wallForceMultiplier; }
            @Override
            public double getAntigravityEnemyForceMultiplier() { return enemyForceMultiplier; }
            @Override
            public double getKeepDistanceFromTargetMultiplier() { return 0; }
            @Override
            public double getPreferredDistanceFromTarget() { return 400; }
            @Override
            public double getLastPointForceDampingFactor() { return lastPointForceDampingFactor; }
            @Override
            public double getWallMargin() { return 18; }
        };

        AntigravityMovement antigravityMovement = new AntigravityMovement(myRobot, props);
        antigravityMovement.setEnemies(enemies);
        antigravityMovement.setMovingArea(new Rectangle2D.Double(0, 0, battlefieldWidth, battlefieldHeight),30);
        antigravityMovement.setLastPositionHolder(lastPositionHolder);

        double maxForceMagnitude = 0;
        // First pass: find the maximum force magnitude for normalization
        for (int y = 0; y < battlefieldHeight; y++) {
            for (int x = 0; x < battlefieldWidth; x++) {
                FieldPoint currentPoint = new FieldPoint(x, y);
                double[] force = antigravityMovement.calculateForceAtPoint(currentPoint);
                if (force[0] != Double.MAX_VALUE) {
                    double magnitude = Math.sqrt(force[0] * force[0] + force[1] * force[1]);
                    if (magnitude > maxForceMagnitude) {
                        maxForceMagnitude = magnitude;
                    }
                }
            }
        }
        if (maxForceMagnitude == 0) maxForceMagnitude = 1; // Avoid division by zero

        // Second pass: draw the force field
        for (int y = 0; y < battlefieldHeight; y++) {
            for (int x = 0; x < battlefieldWidth; x++) {
                FieldPoint currentPoint = new FieldPoint(x, y);
                double[] force = antigravityMovement.calculateForceAtPoint(currentPoint);

                if (force[0] == Double.MAX_VALUE) {
                    image.setRGB(x, y, Color.BLACK.getRGB());
                    continue;
                }

                double magnitude = Math.sqrt(force[0] * force[0] + force[1] * force[1]);
                double angle = Math.atan2(force[1], force[0]);

                float hue = (float) ((angle + Math.PI) / (2 * Math.PI));
                float saturation = 1.0f;
                float brightness = (float) (magnitude / maxForceMagnitude);

                image.setRGB(x, y, Color.getHSBColor(hue, saturation, Math.min(1.0f, brightness)).getRGB());
            }
        }

        // Draw contextual info on the image
        Graphics2D g = image.createGraphics();
        g.setColor(Color.GREEN);
        g.fillOval((int) myRobot.x - 9, (int) myRobot.y - 9, 18, 18);
        g.setColor(Color.RED);
        for (RobotState enemy : enemies) {
            g.fillOval((int) enemy.x - 9, (int) enemy.y - 9, 18, 18);
        }
        g.setColor(Color.ORANGE);
        for(FieldPoint p : lastPositionHolder.getLastPositions()){
            if(p != null){
                 g.drawOval((int) p.x - 5, (int) p.y - 5, 10, 10);
            }
        }
        g.dispose();

        // Repaint the panel with the new image
        imagePanel.repaint();
    }

    // Panel to display the buffered image
    private class ImagePanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (image != null) {
                g.drawImage(image, 0, 0, this);
            }
        }
    }

    // Listener for slider changes
    private class SliderListener implements ChangeListener {
        @Override
        public void stateChanged(ChangeEvent e) {
            wallForceMultiplier = wallForceSlider.getValue();
            enemyForceMultiplier = enemyForceSlider.getValue();
            lastPointForceDampingFactor = dampingFactorSlider.getValue() / 100.0;

            wallForceLabel.setText("Wall Force: " + String.format("%.1f", wallForceMultiplier));
            enemyForceLabel.setText("Enemy Force: " + String.format("%.1f", enemyForceMultiplier));
            dampingFactorLabel.setText("Damping Factor: " + String.format("%.2f", lastPointForceDampingFactor));

            // Not updating visualization while dragging for performance
            if (!wallForceSlider.getValueIsAdjusting() &&
                !enemyForceSlider.getValueIsAdjusting() &&
                !dampingFactorSlider.getValueIsAdjusting()) {
                updateVisualization();
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AntigravityVisualizer visualizer = new AntigravityVisualizer();
            visualizer.setVisible(true);
        });
    }
}
