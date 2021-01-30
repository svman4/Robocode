/**
 * Dec 4, 2016 - 5:17:26 PM
 * 
 */
package gre.svman4.guns;

import gre.svman4.useful.RobotState;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;
import robocode.ScannedRobotEvent;

/**
 * @author Manos Gerakianakis
 *
 */
public abstract class Gun {

	protected RobotState _mineRobot;

	public Gun(RobotState mineRobot ) {
		_mineRobot = mineRobot;
	}

	/**
	 * 
	 * @param value
	 *          Η τρέχον τιμή
	 * @param newEntry
	 *          Η νέα τιμή που θα εισαχθεί
	 * @param n
	 *          το πλήθος των τιμών που υπάρχουν
	 * @param weighting
	 *          Το βάρος κάθε νέας τιμής.
	 * @return
	 */
	public static double rollingAvg(double value, double newEntry, double n,
																	double weighting) {
		return (value * n + newEntry * weighting) / (n + weighting);
	}

	public static double limit(double min, double value, double max) {
		return Math.max(min, Math.min(value, max));
	} // end of limit(double,double,double)

	/**
	 * Επιστρέφει πληροφορίες στόχευσης.
	 * 
	 * @param enemy
	 *          Ο εχθρός- στόχος. Παίρνει πληροφορίες σχετικές με την κίνηση του
	 *          και ότι άλλο απαιτείται για την σωστή στόχευση.
	 * @return
	 */
	public abstract GunInformation getFiringInformation();

	/**
	 * Στο τέλος κάθε γύρου αποθηκεύει πληροφορίες απαραίτητες για την στόχευση.
	 * 
	 * @param event
	 * @param me
	 */
	public void onStatus() {
	};

	/**
	 * Αποθηκεύει χρήσιμες πληροφορίες που χρειάζεται για την στόχευση του, το
	 * όπλο.
	 * 
	 * @param event
	 *          Οι πληροφορίες που δίνονται από το radar του _mineRobot.
	 * 
	 */
	public void onScannedRobot(ScannedRobotEvent event) {
	};

	public void onPaint(Graphics2D paint) {
		return;
	};

	public void onRoundEnd() {
	}

	/**
	 * Επιστρέφει το όνομα του όπλου.
	 * 
	 * @return
	 */
	public abstract String getName();

	protected Color getColor(double lower, double val, double higher) {
		final double range = higher - lower;
		final double value = Math.min(range, Math.max(val - lower, 0));
		final double H = (value) / (range) * 0.4; // Hue (note 0.4 = Green, see
		// huge
		final double S = 0.9; // Saturation
		final double B = 0.9; // Brightness
		return Color.getHSBColor((float) H, (float) S, (float) B);
	} // end of getColor(double,double,double)

	protected Stroke getStroke(double min, double d, double max) {
		final double range = max - min;
		final double val = d - min;
		return new BasicStroke((float) ((val) / range) * 5);
	} // end of getStroke(double,double,double)

	public void onBattleEnd() {
		// doNothing()
	}

	/**
	 * @param bulletSpeed
	 * @return
	 */
	protected double geBulletPower(double bulletSpeed) {
		return  (20 - bulletSpeed) / 3;
	}
} // end of Gun