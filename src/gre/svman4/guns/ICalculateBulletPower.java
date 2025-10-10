/**
 * 23 Ιαν 2021 - 12:51:05 π.μ.
 * 
 */
package gre.svman4.guns;

import gre.svman4.useful.MotionState;
import gre.svman4.useful.RobotState;

/**
 * @author Manos Gerakianakis
 *
 */
public interface ICalculateBulletPower {
	
	public double calculate(MotionState _mineRobot, RobotState _target);

} // end of Interface
