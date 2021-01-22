package gre.svman4.morfeas;

import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.RobotState;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.HashMap;
import java.util.Iterator;
import robocode.AdvancedRobot;

/**
 * Χρησιμοποιεί την τεχνική MinimumRiskMovement, οι ιδέες για τον κώδικα καθώς
 * και τμήματα του κώδικα προέρχονται απο το HawkOnFire.
 * 
 * @date 24 Αυγ 2014
 * @author Manos Gerakianakis
 */
public class MinimumRiskMovement extends MelleeMovementStrategy {
	/**
	 * Η ελάχιστη απόσταση που μπορεί να είναι το επόμενο σημείο στο οποίο θα πάει
	 * το robot.
	 */
	public static double		MIN_DISTANCE		= 80;
	/**
	 * Το σύνολο των σημείων που ελέγχονται κάθε φορά.
	 */
	public static final int	POINTS_COUNTER	= 100;

	/**
	 * Η αξία του κάθε προορισμού. Όσο μικρότερη είναι τόσο καλύτερα.
	 */
	private double					eval[]					= new double[POINTS_COUNTER];
	/**
	 * Η τελευταία θέση που ήταν το robot.
	 */
	Point2D.Double					lastPosition		= new Point2D.Double();
	/**
	 * Τα σημεία τα οποία ελέγχει για τον επόμενο προορισμό.
	 */
	private FieldPoint[]		points					= new FieldPoint[POINTS_COUNTER];

	public MinimumRiskMovement(RobotState me, Rectangle2D.Double movingPlace,
			HashMap<String, EnemyState> enemies ) {
		super(me, movingPlace, enemies);
		for (int i = 0; i < points.length; i++) {
			points[i] = new FieldPoint(0, 0);
		}
		return;
	} // end of constructor(RobotState,Rectangle2D.Double,HashMap)

	/**
	 * Αξιολογεί το σημείο που δίνεται σε σχέση με την θέση και την κατάσταση των
	 * αντιπάλων καθώς και με την προηγούμενη θέση.
	 * 
	 * @param point
	 *          Το σημείο που μας θέλουμε να αξιολογηθεί.
	 * @param addLast
	 *          Ο συντελεστής ενίσχυσης για την αξιόλογηση της προηγούμενης θέσης.
	 * @return Ένα double με την αξία του σημείου αυτού. Όσο μικρότερος είναι ο
	 *         αριθμός τόσο καλύτερα.
	 */
	public double evaluate(FieldPoint point, double addLast) {
		/* Αξιολογεί το σημείο σε σχέση με την προηγούμενη θεση του robot. */
		double ath = addLast * 0.8 / point.distanceSq(lastPosition);
		/* Αξιολογεί το σημειο για καθε αντιπαλο. */
		Iterator<EnemyState> it = enemies.values().iterator();
		while (it.hasNext()) {
			EnemyState en = (EnemyState) it.next();
			if (en.isAlive == true) {
				ath += Math.min(en.energy / _mineRobot.energy, 2)
						* (1 + Math.abs(
								Math.cos(_mineRobot.getAngleTo(point) - en.getAngleTo(point))))
						/ (point.distanceSq(en));
			}
		}
		return ath;
	} // end of evaluate(Point2D.Double)

	public Color getColor() {
		return Color.BLUE;
	}

	// /**
	// * Επιστρέφει ένα χρώμα ανάλογα με την αξία του σημείου. Όσο πιο πρασινό
	// * είναι το χρώμα που επιστρέφει τόσο καλύτερο είναι το σημείο.
	// */
	// public Color getColor(double lower, double higher, double val) {
	// double range = higher - lower;
	// double value = Math.min(range, Math.max(val - lower, 0));
	// double H = (range - value) / (range) * 0.4; // Hue (note 0.4 = Green,
	// // see
	// // huge
	// double S = 0.9; // Saturation
	// double B = 0.9; // Brightness
	// return Color.getHSBColor((float) H, (float) S, (float) B);
	// } // end of getColor(double,double,double)

	/**
	 * Επιστρέφει το όνομα της στρατηγικής κίνησης.
	 */
	public String getName() {
		return "MinimumRiskMovement";
	} // end of getName()

	/**
	 * Υπεύθυνη για την σχεδιάση των γραφικών στο πεδίο μάχης.
	 */
	public void onPaint(Graphics2D g) {
		super.onPaint(g);
		// Δείχνει την επόμενη θέση.
		// g.setColor(Color.GREEN);
		// g.drawOval((int) nextPosition.x - 2, (int) nextPosition.y - 2, 4, 4);
		// Δείχνει την προηγούμενη θέση.
		g.fillOval((int) (lastPosition.x - 1.5), (int) (lastPosition.y - 1.5), 3,
				3);
		double biggestEval = Double.MIN_VALUE;
		double lowerEval = Double.MAX_VALUE;
		for (int i = 0; i < POINTS_COUNTER; i++) {
			if (eval[i] > biggestEval) {
				biggestEval = eval[i];
			} else if (eval[i] < lowerEval) {
				lowerEval = eval[i];
			}
		}
		for (int i = 0; i < POINTS_COUNTER; i++) {
			if (this._movingPlace.contains(points[i])) {
				g.setColor(getColor(lowerEval, eval[i], biggestEval));
				g.fillOval((int) (points[i].x - 2), (int) (points[i].y - 2), 4, 4);
			}
		}
		return;
	} // end of onPaint(Graphics2D)

	/**
	 * Εκτελείται για να ελέγξει την κίνηση του robot.
	 * 
	 * @param robot
	 *          Το robot που ελέγχουμε την κίνηση.
	 */
	public void run(AdvancedRobot robot) {
		// Υπολογίζει νέο σημείο προορισμού.
		int counter = 0;
		double distance = MIN_DISTANCE;
		double angle;
		double betterEval = Double.MAX_VALUE;
		double addLast = 1 - Math.rint(Math.pow(0.3, enemies.size()));
		do {
			angle = (double) counter / POINTS_COUNTER * 2 * Math.PI;
			points[counter].setLocation(_mineRobot.project(distance, angle));
			eval[counter] = evaluate(points[counter], addLast);
			if (_movingPlace.contains(points[counter]) == true
					&& (eval[counter] < betterEval)) {
				_nextPosition.setLocation(points[counter]);
				betterEval = eval[counter];
			}
			counter++;
		} while (counter < POINTS_COUNTER);
		goTo(_nextPosition, robot);
		if (Math.abs(lastPosition.distance(_mineRobot)) > 50) {
			lastPosition.setLocation(_mineRobot);
		}
		return;
	} // end of run(AdvancedRobot)
} // end of class MinumumRiskMovement
