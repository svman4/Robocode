/**
 * 25 Δεκ 2020 - 8:34:36 μ.μ.
 * 
 */
package gre.svman4.useful;

import robocode.AdvancedRobot;
import robocode.Rules;

/**
 * Υπολογίζει και περιορίζει ή όχι την ταχύτητα του robot.
 * 
 * @author Manos Gerakianakis
 */
public class SpeedLimitCalculator {

	public static double calculate(ISpeedLimitInfo robotProps, AdvancedRobot robot) {
		/**
		 * Η γωνία (σε rads) που πρέπει να στρίψει το robot.
		 */
		double minAngletoLowSpeed=robotProps.getMinangleToLowSpeed();
		double remainingRadians = Math.abs(robot.getTurnRemainingRadians());
		if (remainingRadians > minAngletoLowSpeed) {
			return robotProps.getSpeedOnRobotTurn();
		}
		return Rules.MAX_VELOCITY;
	} // end of calculate(AdvancedRobot)
} // end of class SpeedLimitCalculator
