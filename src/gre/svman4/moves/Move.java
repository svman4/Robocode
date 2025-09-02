package gre.svman4.moves;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.IBattleStatusListener;
import gre.svman4.useful.RobotState;
import robocode.BattleEndedEvent;
import robocode.RoundEndedEvent;
import robocode.Rules;
import robocode.StatusEvent;

public abstract class Move implements IBattleStatusListener{
	/**
	 * Το πεδίο μάχης μέσα στον οποίο μπορεί να κινηθεί το robot.
	 */
	protected static Rectangle2D	_movingArea;

		@Override
	public void onNewTurnEvent(StatusEvent event) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void onRoundEnded(RoundEndedEvent event) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void onBattleEnded(BattleEndedEvent event) {
		// TODO Auto-generated method stub
		
	}

		public Move(RobotState mineRobot ) {
		this._mineRobot = mineRobot;
	} // end of constructor(RobotState,HashMap<String,Enemy>)

	/**
	 * Πληροφορίες σχετικές με το robot μας.
	 */
	protected RobotState	_mineRobot;

	protected FieldPoint	nextPoint	= new FieldPoint();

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

	public MovingOrder getMovingOrder(FieldPoint point) {
		final MovingOrder order = new MovingOrder();
		order.movingAngle = _mineRobot.getAngleTo(point);
		order.distance = (_mineRobot.distance(point));
		order.speed = (Rules.MAX_VELOCITY);
		return order;
	} // end getMovingOrder(FieldPoint)

	public abstract String getName();

	/**
	 * Επιστρέφει την επιθυμητή γωνία κίνησης, και όχι την γωνία περιστροφής του
	 * robot.
	 *
	 * @param newPoint
	 *          Το σημείο που θέλουμε να κατευθυνθεί το robot.
	 * @return
	 */
	protected MovingOrder goTo(FieldPoint newPoint) {
		double _directionAngle;
		_directionAngle = newPoint.getAngleTo(_mineRobot);
		final MovingOrder order = new MovingOrder(_directionAngle, 8);
		order.distance = (_mineRobot.distance(newPoint));
		return order;
	} // end of goTo(FieldPoint)

	public void onPaint(Graphics2D paint) {
		// Σχεδιάζει το πεδίο κίνησης.
		paint.draw(_movingArea);
	} // end of onPaint(Graphics2D)

	/**
	 * Κάθε κλάσση κίνησης παρακάμπτει αυτήν την συνάρτηση για να λειτουργήσει
	 * σύμφωνα με το δικό της κώδικα.
	 *
	 * @return
	 */
	public abstract MovingOrder getMovingInfo();
	
	public void setMovingArea(Rectangle2D movingArea,double offset) {
		Move._movingArea = new Rectangle2D.Double(offset, offset,
				movingArea.getWidth() - 2 * offset,
				movingArea.getHeight() - 2 * offset);
	} // end of setMovingArea(Rectangle2D)

	public static double rollingAvg(double value, double newEntry, double n,
																	double weighting) {
		return (value * n + newEntry * weighting) / (n + weighting);
	}

	public static double limit(double min, double value, double max) {
		return Math.max(min, Math.min(value, max));
	} // end of limit(double,double,double)
} // end of class Move
