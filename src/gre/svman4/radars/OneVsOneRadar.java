/**
 * Jan 7, 2016 - 12:45:27 AM
 * 
 */
package gre.svman4.radars;

import gre.svman4.guns.INewTargetListener;
import gre.svman4.guns.NewTargetEvent;
import gre.svman4.useful.RobotState;
import robocode.AdvancedRobot;
import robocode.Rules;
import robocode.ScannedRobotEvent;
import robocode.util.Utils;

/**
 * @author Manos Gerakianakis
 *
 */
public class OneVsOneRadar extends Radar implements INewTargetListener {

	public OneVsOneRadar(AdvancedRobot robot ) {
		super(robot);
		return;
	} // end of constructor(AdvancedRobot)

	public void onScannedRobot(ScannedRobotEvent event) {
		/* Υπάρχει ένας αντίπαλος ή το robot μας είναι έτοιμο για την επόμενη
		 * επίθεση και το radar κλειδώνει πάνω στο στόχο. */
		final double angleToEnemy = _robot.getHeadingRadians()
				+ event.getBearingRadians();
		double moduleTurn = Utils
				.normalRelativeAngle(angleToEnemy - _robot.getRadarHeadingRadians());
		final double extraTurn = Math.min(
				Math.atan(RADAR_CROSSING_AREA / event.getDistance()),
				Rules.RADAR_TURN_RATE_RADIANS);
		moduleTurn += moduleTurn < 0 ? -extraTurn : extraTurn;
		_robot.setTurnRadarRightRadians(moduleTurn);
		return;
	} // end of onScannedRobot(ScannedRobotEvent)

	/* (non-Javadoc)
	 * @see gre.svman4.radars.Radar#getName() */
	@Override
	public String getName() {
		return "OneVsOne radar";
	} // end of getName()
	protected RobotState _target;

	@Override
	public void onNewTargetEvent(NewTargetEvent newTargetEvent) {
		_target = newTargetEvent.getTarget();
	}
} // end of class OneVsOneRadar
