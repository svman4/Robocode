/**
 * 24 Δεκ 2020 - 8:05:34 μ.μ.
 * 
 */
package gre.svman4.guns;

import gre.svman4.useful.MotionState;
import gre.svman4.useful.RobotState;

/**
 * Υπολογίζει την δύναμη της σφαίρας που θα εξαπολυθεί, λαμβάνοντας υπόψιν την
 * ενέργεια που έχει ο στόχος.
 * 
 * @author Manos Gerakianakis
 * @version 1.0.0 24/12/2020 - Δημιουργία
 */
public class CalculateBulletPower implements ICalculateBulletPower {
	private static final int DISTANCE_PARAMETER_FOR_BULLET_POWER = 400;
	private int distanceForCalculatePower=DISTANCE_PARAMETER_FOR_BULLET_POWER;
	public CalculateBulletPower(ICalculateBulletPowerInfo info ) { 
		distanceForCalculatePower=info.getPreferredDistance();
	}
	public CalculateBulletPower(int preferredDistance ) { 
		distanceForCalculatePower=preferredDistance;
	}
	/**
	 * @param _mineRobot
	 * @param _target
	 * @return
	 */
	public double calculate(MotionState _mineRobot, RobotState _target) {
		double distance = _target.distance(_mineRobot);
		double answer = 0;
		answer = Math.min(2 * (distanceForCalculatePower / distance),
				_target.energy / 3);
		return answer;
	} // end of calculate(RobotState,Robotstate)
} // end of class CalculateBulletPower
