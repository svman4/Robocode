package gre.svman4.tools.moves.MeleeMove;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import gre.svman4.enemies.Enemy;
import gre.svman4.guns.NewTargetEvent;
import gre.svman4.leonidas.IPositionHolderInfo;
import gre.svman4.moves.MeleeMove.AttrackToCenter;
import gre.svman4.moves.MeleeMove.EnemyForce;
import gre.svman4.moves.MeleeMove.KeepDistanceFromTarget;
import gre.svman4.moves.MeleeMove.LastPointForce;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.Force;
import gre.svman4.useful.LastPositionHolder;
import gre.svman4.useful.MotionState;
import gre.svman4.useful.RobotState;
import gre.svman4.useful.WallForce;

/**
 * A test class to visualize the forces calculated by AntigravityMovement. It
 * generates an image representing the battlefield where each pixel's color
 * corresponds to the force vector (angle and magnitude) at that point. This
 * version includes a GUI with sliders to dynamically adjust force parameters.
 */
public class AntigravityVisualizer extends JFrame {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3865463154410207616L;
	private final int battlefieldWidth = 800;
	private final int battlefieldHeight = 800;
	int grid_Step = 10;
	private BufferedImage image;
	private final ImagePanel imagePanel;

	private final JSlider wallForceSlider;
	private final JSlider enemyForceSlider;
	private final JSlider dampingFactorSlider;

	private final JLabel wallForceLabel;
	private final JLabel enemyForceLabel;
	private final JLabel dampingFactorLabel;

	private double wallForceMultiplier = 3;// IAntigravityMovementInfo.WALL_FORCE_MULTIPLIER;
	private double enemyForceMultiplier = 0;// IAntigravityMovementInfo.ENEMY_FORCE_MULTIPLIER;
	private double lastPointForceDampingFactor = 5;// IAntigravityMovementInfo.LAST_POINT_FORCE_DAMPING_FACTOR;
	private double keepDistanceMultiplier = 0.5;// IAntigravityMovementInfo.KEEP_DISTANCE_MULTIPLIER;
	private double attrackToCenterMultiplier = 0.007;
	int wallMargin = 0;
	private final RobotState myRobot;
	private final HashMap<String, Enemy> enemies;
	private final LastPositionHolder lastPositionHolder;
	private JSlider keepDistanceSlider;
	private JLabel keepDistanceLabel;
	private JSlider attrackToCenterSlider;
	private JLabel attrackToCenterLabel;
	private Enemy target;
	private java.awt.geom.Rectangle2D.Double battleField;

	public AntigravityVisualizer() {
		setTitle("Antigravity Force Visualizer");
		setSize(battlefieldWidth, battlefieldHeight + 150); // Extra space for controls
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLayout(new BorderLayout());

		// 1. Setup mock robot and enemy positions
		myRobot = new RobotState();
		myRobot.x = 450;
		myRobot.y = 500;
		myRobot.energy = 100;

		enemies = new HashMap<String, Enemy>();
		Enemy enemy1 = new Enemy("enemy", new MotionState(300, 300));

		enemies.put(enemy1.name, enemy1);
		target = enemy1;
		wallMargin = (int) 18;
		battleField = new Rectangle2D.Double(0, 0, battlefieldWidth, battlefieldHeight);
		new Rectangle2D.Double(wallMargin, wallMargin, battlefieldWidth - 2 * wallMargin,
				battlefieldHeight - 2 * wallMargin);

		IPositionHolderInfo tempInterface = new IPositionHolderInfo() {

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
		controlPanel.setLayout(new GridLayout(5, 3, 10, 5));

		// Wall Force Slider
		wallForceSlider = new JSlider(0, 1000, (int) wallForceMultiplier);
		wallForceLabel = new JLabel("Wall Force: " + wallForceMultiplier, SwingConstants.CENTER);
		controlPanel.add(new JLabel("Wall Multiplier:", SwingConstants.RIGHT));
		controlPanel.add(wallForceSlider);
		controlPanel.add(wallForceLabel);

		// Enemy Force Slider
		enemyForceSlider = new JSlider(0, 1000, (int)enemyForceMultiplier);
		enemyForceLabel = new JLabel("Enemy Force: " + enemyForceMultiplier, SwingConstants.CENTER);
		controlPanel.add(new JLabel("Enemy Multiplier:", SwingConstants.RIGHT));
		controlPanel.add(enemyForceSlider);
		controlPanel.add(enemyForceLabel);

		// Damping Factor Slider (using integers for slider, converting to double)
		dampingFactorSlider = new JSlider(0, 100000, (int)lastPointForceDampingFactor);
		dampingFactorLabel = new JLabel("Damping Factor: " + lastPointForceDampingFactor, SwingConstants.CENTER);
		controlPanel.add(new JLabel("Damping Factor:", SwingConstants.RIGHT));
		controlPanel.add(dampingFactorSlider);
		controlPanel.add(dampingFactorLabel);

		keepDistanceSlider = new JSlider(0, 100000, (int) keepDistanceMultiplier);
		keepDistanceLabel = new JLabel("Keep distance: " + keepDistanceMultiplier, SwingConstants.CENTER);
		controlPanel.add(new JLabel("KeepDistance : ", SwingConstants.RIGHT));
		controlPanel.add(keepDistanceSlider);
		controlPanel.add(keepDistanceLabel);

		attrackToCenterSlider = new JSlider(0, 100000, (int) attrackToCenterMultiplier);
		attrackToCenterLabel = new JLabel("attrackToCnenter: " + attrackToCenterMultiplier, SwingConstants.CENTER);
		controlPanel.add(new JLabel("attrackToCenter : ", SwingConstants.RIGHT));
		controlPanel.add(attrackToCenterSlider);
		controlPanel.add(attrackToCenterLabel);

		add(controlPanel, BorderLayout.SOUTH);

		// 4. Add listeners to update visualization on slider change
		SliderListener listener = new SliderListener();
		wallForceSlider.addChangeListener(listener);
		enemyForceSlider.addChangeListener(listener);
		dampingFactorSlider.addChangeListener(listener);
		keepDistanceSlider.addChangeListener(listener);
		attrackToCenterSlider.addChangeListener(listener);

		// 5. Initial visualization
		updateVisualization();
	}

	EnemyForce enemyForce;
	LastPointForce lastPointForce;
	WallForce wallForce;
	KeepDistanceFromTarget keepDistance;
	AttrackToCenter attrackToCenter;

	private void updateVisualization() {
		slidersEnabled(false);
		// Create a new buffered image for drawing
		image = new BufferedImage(battlefieldWidth, battlefieldHeight, BufferedImage.TYPE_INT_RGB);
		Graphics2D bg = image.createGraphics();
		bg.setColor(Color.BLACK);
		bg.fillRect(0, 0, battlefieldWidth, battlefieldHeight);

		wallForce = new WallForce(wallForceMultiplier);
		enemyForce = new EnemyForce(enemyForceMultiplier);
		lastPointForce = new LastPointForce(lastPointForceDampingFactor);
		keepDistance = new KeepDistanceFromTarget(keepDistanceMultiplier, 300.0);
		NewTargetEvent event = new NewTargetEvent(target);
		attrackToCenter = new AttrackToCenter(attrackToCenterMultiplier);
		keepDistance.onNewTargetEvent(event);

		double maxForceMagnitude = 0;
		double minForceMAgnitude = 0;
		// First pass: find the maximum force magnitude for normalization
		for (int y = wallMargin; y < battlefieldHeight - wallMargin; y += grid_Step) {
			for (int x = wallMargin; x < battlefieldWidth - wallMargin; x += grid_Step) {
				FieldPoint currentPoint = new FieldPoint(x, y);
				// Force force = wallForce.calculateForce(currentPoint, battleField,
				// WallForce.SAVE_INFO);
				Force force = calculateForce(currentPoint, battleField, WallForce.SAVE_INFO);

				if (force == null || force.getX() != Double.MAX_VALUE || !Double.isNaN(force.getX())) {
					double magnitude = force.distance();

					if (magnitude > maxForceMagnitude) {
						maxForceMagnitude = magnitude;
					} else if (magnitude < minForceMAgnitude) {
						minForceMAgnitude = magnitude;
					}
				}
			}
		}
		System.out.println("Max force is " + maxForceMagnitude + ". Min force is " + minForceMAgnitude);
		if (maxForceMagnitude == 0)
			maxForceMagnitude = 1; // Avoid division by zero

		// Second pass: draw the force field
		for (int y = wallMargin; y < battlefieldHeight - wallMargin; y += grid_Step) {
			for (int x = wallMargin; x < battlefieldWidth - wallMargin; x += grid_Step) {
				FieldPoint currentPoint = new FieldPoint(x, y);
				Force force = calculateForce(currentPoint, battleField, WallForce.SAVE_INFO);
				if (force == null || force.getX() == Double.MAX_VALUE) {
					image.setRGB(x, y, Color.BLACK.getRGB());
					continue;
				}

				double magnitude = force.distance();
				double normalized = (magnitude + minForceMAgnitude) / (maxForceMagnitude + minForceMAgnitude);

				bg.setColor(getHeatmapColor(normalized));
				bg.fillRect(x - grid_Step / 2, y - grid_Step / 2, grid_Step, grid_Step);
				// Προαιρετικά: ζωγράφισε βέλος για κατεύθυνση
				if (grid_Step >= 10) {
					int endX = x + (int) (force.getX() / magnitude * grid_Step / 2);
					int endY = y + (int) (force.getY() / magnitude * grid_Step / 2);
//
					bg.setColor(Color.WHITE);
					bg.drawLine(x, y, endX, endY);
				}

			}
		}

		// Draw contextual info on the image
		Graphics2D g = image.createGraphics();
		g.setColor(Color.GREEN);
		g.fillOval((int) myRobot.x - 9, (int) myRobot.y - 9, 18, 18);
		g.setColor(Color.RED);
		for (Enemy enemy : enemies.values()) {
			g.fillOval((int) enemy.x - 9, (int) enemy.y - 9, 18, 18);
		}
		g.setColor(Color.ORANGE);
		for (FieldPoint p : lastPositionHolder.getLastPositions()) {
			if (p != null) {
				g.drawOval((int) p.x - 5, (int) p.y - 5, 10, 10);
			}
		}
		g.dispose();

		// Repaint the panel with the new image
		imagePanel.repaint();
		slidersEnabled(true);
	}

	private Force calculateForce(FieldPoint currentPoint, java.awt.geom.Rectangle2D.Double battleField2, int saveInfo) {
		Force force = new Force(0, 0, 1);
		force.add(wallForce.calculateForce(currentPoint, battleField, WallForce.SAVE_INFO));
		force.add(enemyForce.calculateForce(enemies, currentPoint, Force.SAVE_INFO));
		force.add(lastPointForce.calculateForce(currentPoint, lastPositionHolder.getLastPositions(), saveInfo));
		force.add(keepDistance.calculateForce(currentPoint));
		force.add(attrackToCenter.calculateForce(currentPoint, battleField, saveInfo));
		return force;
	}

	private Color getHeatmapColor(double value) {
		// Clamp value to [0, 1]
		value = Math.max(0, Math.min(1, value));
		// Simple blue -> green -> red heatmap
		float hue = (float) (0.66f * (1 - value)); // 0.66 is blue, 0 is red
		return Color.getHSBColor(hue, 0.9f, 0.9f);
	}

	private void slidersEnabled(boolean b) {
		dampingFactorSlider.setEnabled(b);
		enemyForceSlider.setEnabled(b);
		keepDistanceSlider.setEnabled(b);
		wallForceSlider.setEnabled(b);

	}

	// Panel to display the buffered image
	private class ImagePanel extends JPanel {
		/**
		 * 
		 */
		private static final long serialVersionUID = 4974381406423095806L;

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
			wallForceMultiplier = ((double) wallForceSlider.getValue()) ;
			enemyForceMultiplier = enemyForceSlider.getValue() ;
			lastPointForceDampingFactor = dampingFactorSlider.getValue() ;
			keepDistanceMultiplier = keepDistanceSlider.getValue() ;
			attrackToCenterMultiplier = attrackToCenterSlider.getValue();

			wallForceLabel.setText("Wall Force: " + String.format("%.8f", wallForceMultiplier));
			enemyForceLabel.setText("Enemy Force: " + String.format("%.8f", enemyForceMultiplier));
			dampingFactorLabel.setText("Damping Factor: " + String.format("%.8f", lastPointForceDampingFactor));
			keepDistanceLabel.setText("Keep distance : " + String.format("%.8f", keepDistanceMultiplier));
			attrackToCenterLabel.setText("attrackToCenter : " + String.format("%.8f", attrackToCenterMultiplier));

			updateVisualization();
		}
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			AntigravityVisualizer visualizer = new AntigravityVisualizer();
			visualizer.setVisible(true);
		});
	}
}
