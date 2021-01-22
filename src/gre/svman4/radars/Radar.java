package gre.svman4.radars;

import java.awt.Graphics2D;
import robocode.AdvancedRobot;
import robocode.ScannedRobotEvent;

/**
 * @date 23 Απρ 2015
 * @author Manos Gerakianakis
 */
public abstract class Radar {
	private static final double		GUN_COOLING_RATE				= 0.1;
	/**
	 * Το όριο κάτω απο το οποίο το radar Κλειδώνει στον αντίπαλο-στόχο. Αν
	 * υπάρχει μόνο ένας αντίπαλος τότε το radar είναι συνέχεια κλειδωμένο πάνω
	 * του.
	 */
	protected static final double	GUN_HEAT_FOR_RADAR_LOCK	= 8 * GUN_COOLING_RATE;

	protected static final double	RADAR_CROSSING_AREA			= 45.0;
	protected AdvancedRobot				_robot;

	/**
	 * @param robot
	 * @param me
	 */
	public Radar(AdvancedRobot robot ) {
		_robot = robot;
		return;
	} // end of constructor(AdvancedRobot)

	public abstract void onScannedRobot(ScannedRobotEvent event);

	public void run() {
		if (_robot.getRadarTurnRemaining() == 0.0) {
			_robot.setTurnRadarRightRadians(Double.POSITIVE_INFINITY);
		}
	} // end of run();

	public void onPaint(Graphics2D paint) {
		return;
	} // end of onPaint(Graphics2D)

	public void setRobot(AdvancedRobot robot) {
		_robot = robot;
		return;
	} // end of setRobot(AdvancedRobot)

	/**
	 * @return
	 */
	public abstract String getName();

} // end of class Radar
