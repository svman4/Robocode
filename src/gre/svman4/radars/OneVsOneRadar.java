/**
 * Jan 7, 2016 - 12:45:27 AM
 * 
 */
package gre.svman4.radars;

import robocode.AdvancedRobot;
import robocode.Rules;
import robocode.ScannedRobotEvent;
import robocode.util.Utils;

/**
 * @author Manos Gerakianakis
 *
 */
public class OneVsOneRadar extends Radar  {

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

	@Override
	public String getName() {
		return "OneVsOne radar";
	} // end of getName()

	
} // end of class OneVsOneRadar
