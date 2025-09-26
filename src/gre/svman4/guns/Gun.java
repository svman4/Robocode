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

import robocode.BattleEndedEvent;
import robocode.ScannedRobotEvent;

/**
 * @author Manos Gerakianakis
 *
 */
public abstract class Gun {

	protected RobotState _mineRobot;
	public void onBattleEnded(BattleEndedEvent event) {
		
	} // end of onBattleEnded
	public Gun(RobotState mineRobot ) {
		_mineRobot = mineRobot;
	}

	/**
	 * Υπολογίζει έναν κινητό μέσο όρο (rolling average).
	 * * @param value       Ο τρέχων μέσος όρος.
	 * @param newValue    Η νέα τιμή που θα προστεθεί στον υπολογισμό.
	 * @param n           Το πλήθος των τιμών που περιλαμβάνονται στον τρέχοντα μέσο όρο.
	 * @param weighting   Το βάρος της νέας τιμής. Ένα μεγαλύτερο βάρος δίνει
	 * μεγαλύτερη σημασία στη νέα τιμή.
	 * @return            Ο νέος κινητός μέσος όρος.



	 */
	public static double rollingAvg(double oldValue, double newValue, double n,
	                                double weighting) {
	    // Ο τύπος υπολογίζει τον νέο μέσο όρο:
	    // (Συνολικό άθροισμα προηγούμενων τιμών + Συνολικό άθροισμα νέας τιμής) / (Συνολικός αριθμός τιμών)
	    // όπου (value * n) είναι το άθροισμα των προηγούμενων τιμών
	    // και (newEntry * weighting) είναι η νέα τιμή με το βάρος της.
	    return (oldValue * n + newValue * weighting) / (n + weighting);
	} // end of rollingAvg

	public static double limit(double min, double value, double max) {
		return Math.max(min, Math.min(value, max));
	} // end of limit(double,double,double)

	/**
	 * Ξ•Ο€ΞΉΟƒΟ„Ο�Ξ­Ο†ΞµΞΉ Ο€Ξ»Ξ·Ο�ΞΏΟ†ΞΏΟ�Ξ―ΞµΟ‚ ΟƒΟ„Ο�Ο‡ΞµΟ…ΟƒΞ·Ο‚.
	 * 
	 * @param enemy
	 *          Ξ� ΞµΟ‡ΞΈΟ�Ο�Ο‚- ΟƒΟ„Ο�Ο‡ΞΏΟ‚. Ξ Ξ±Ξ―Ο�Ξ½ΞµΞΉ Ο€Ξ»Ξ·Ο�ΞΏΟ†ΞΏΟ�Ξ―ΞµΟ‚ ΟƒΟ‡ΞµΟ„ΞΉΞΊΞ­Ο‚ ΞΌΞµ Ο„Ξ·Ξ½ ΞΊΞ―Ξ½Ξ·ΟƒΞ· Ο„ΞΏΟ…
	 *          ΞΊΞ±ΞΉ Ο�Ο„ΞΉ Ξ¬Ξ»Ξ»ΞΏ Ξ±Ο€Ξ±ΞΉΟ„ΞµΞ―Ο„Ξ±ΞΉ Ξ³ΞΉΞ± Ο„Ξ·Ξ½ ΟƒΟ‰ΟƒΟ„Ξ® ΟƒΟ„Ο�Ο‡ΞµΟ…ΟƒΞ·.
	 * @return
	 */
	public abstract GunInformation getFiringInformation();

	/**
	 * Ξ£Ο„ΞΏ Ο„Ξ­Ξ»ΞΏΟ‚ ΞΊΞ¬ΞΈΞµ Ξ³Ο�Ο�ΞΏΟ… Ξ±Ο€ΞΏΞΈΞ·ΞΊΞµΟ�ΞµΞΉ Ο€Ξ»Ξ·Ο�ΞΏΟ†ΞΏΟ�Ξ―ΞµΟ‚ Ξ±Ο€Ξ±Ο�Ξ±Ξ―Ο„Ξ·Ο„ΞµΟ‚ Ξ³ΞΉΞ± Ο„Ξ·Ξ½ ΟƒΟ„Ο�Ο‡ΞµΟ…ΟƒΞ·.
	 * 
	 * @param event
	 * @param me
	 */
	public void onStatus() {
	};

	/**
	 * Ξ‘Ο€ΞΏΞΈΞ·ΞΊΞµΟ�ΞµΞΉ Ο‡Ο�Ξ®ΟƒΞΉΞΌΞµΟ‚ Ο€Ξ»Ξ·Ο�ΞΏΟ†ΞΏΟ�Ξ―ΞµΟ‚ Ο€ΞΏΟ… Ο‡Ο�ΞµΞΉΞ¬Ξ¶ΞµΟ„Ξ±ΞΉ Ξ³ΞΉΞ± Ο„Ξ·Ξ½ ΟƒΟ„Ο�Ο‡ΞµΟ…ΟƒΞ· Ο„ΞΏΟ…, Ο„ΞΏ
	 * Ο�Ο€Ξ»ΞΏ.
	 * 
	 * @param event
	 *          Ξ�ΞΉ Ο€Ξ»Ξ·Ο�ΞΏΟ†ΞΏΟ�Ξ―ΞµΟ‚ Ο€ΞΏΟ… Ξ΄Ξ―Ξ½ΞΏΞ½Ο„Ξ±ΞΉ Ξ±Ο€Ο� Ο„ΞΏ radar Ο„ΞΏΟ… _mineRobot.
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
	 * Ξ•Ο€ΞΉΟƒΟ„Ο�Ξ­Ο†ΞµΞΉ Ο„ΞΏ Ο�Ξ½ΞΏΞΌΞ± Ο„ΞΏΟ… Ο�Ο€Ξ»ΞΏΟ….
	 * 
	 * @return
	 */
	public abstract String getName();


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
	protected double getBulletPower(double bulletSpeed) {
		return  (20 - bulletSpeed) / 3;
	}
	/**
	 * Επιστρέφει ένα χρώμα ανάλογα με την αξία του σημείου. Όσο πιο πρασινό είναι
	 * το χρώμα που επιστρέφει τόσο καλύτερο είναι το σημείο.
	 *
	 * @param lower
	 * @param val
	 * @param higher
	 * @return
	 */
	public Color getColor(double lower, double val, double higher) {
		final double range = higher - lower;
		final double value = Math.min(range, Math.max(val - lower, 0));
		final double H = (range - value) / range * 0.4; // Hue (note 0.4 = Green,
		// see
		// huge
		final double S = 0.9; // Saturation
		final double B = 0.9; // Brightness
		return Color.getHSBColor((float) H, (float) S, (float) B);
	} // end of getColor(double,double,double)
} // end of Gun