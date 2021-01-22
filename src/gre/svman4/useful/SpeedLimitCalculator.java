/**
 * 25 Δεκ 2020 - 8:34:36 μ.μ.
 * 
 */
package gre.svman4.useful;

import gre.svman4.LeonidasInfo;
import robocode.AdvancedRobot;
import robocode.Rules;

/**
 * Υπολογίζει και περιορίζει ή όχι την ταχύτητα του robot.
 * 
 * @author Manos Gerakianakis
 */
public class SpeedLimitCalculator {

	public static double calculate(AdvancedRobot robot) {
		/**
		 * Η γωνία (σε rads) που πρέπει να στρίψει το robot.
		 */
		double remainingRadians = Math.abs(robot.getTurnRemainingRadians());
		if (remainingRadians > LeonidasInfo.MIN_ANGLE_TO_LOW_SPEED) {
			return LeonidasInfo.SPEED_ON_ROBOT_TURN;
		}
		return Rules.MAX_VELOCITY;
	} // end of calculate(AdvancedRobot)
} // end of class SpeedLimitCalculator
