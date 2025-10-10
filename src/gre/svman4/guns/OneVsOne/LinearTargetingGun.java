/**
 * Jan 7, 2016 - 11:38:08 PM
 * 
 */
package gre.svman4.guns.OneVsOne;

import gre.svman4.guns.CalculateBulletPower;
import gre.svman4.guns.GunInformation;
import gre.svman4.guns.ICalculateBulletPower;
import gre.svman4.guns.ICalculateBulletPowerInfo;
import gre.svman4.guns.NewTargetEvent;
import gre.svman4.useful.RobotState;
import robocode.Rules;

/**
 * @author manos
 *
 */
public class LinearTargetingGun extends OneVsOneGun {
	private ICalculateBulletPower bulletPowerCalculator;
	/**
	 * @param me
	 */
	public LinearTargetingGun(RobotState me ) {
		super(me);
		bulletPowerCalculator = new CalculateBulletPower(ICalculateBulletPowerInfo.DISTANCE_PARAMETER_FOR_BULLET_POWER);
	}

	public LinearTargetingGun(RobotState me,
			ICalculateBulletPower bulletPowerCalc ) {
		super(me);
		bulletPowerCalculator = bulletPowerCalc;
	}

	@Override
	public GunInformation getFiringInformation() {
		GunInformation info = new GunInformation();
		if (_target == null || _target.alive == false) {
			return null;
		}
		double bulletPower = bulletPowerCalculator.calculate(_mineRobot, _target);
		double directAngle = _mineRobot.getAngleTo(_target);
		info.bulletPower = bulletPower;
		info.shootingAngle = directAngle
				- _target.velocity * Math.sin(directAngle - _target.heading)
						/ Rules.getBulletSpeed(bulletPower);
		return info;
	} // end of getFiringInformation(RobotState,Enemy)

	/**
	 * Υπολογίζει την δύναμη της επίθεσης. <br>
	 * 
	 * @deprecated
	 */
	public double calculateBulletPower() {
		double distance = 0;
		double answer = 0;
		distance = _target.distance(_mineRobot);
		answer = Math.min(2 * (300 / distance), _target.energy / 3);
		return answer;
	} // end of calculateBulletPower()

	@Override
	public String getName() {
		return "LinearTargetingGun";
	} // end of getName();

	@Override
	public void onNewTargetEvent(NewTargetEvent newTargetEvent) {
		_target = newTargetEvent.getTarget();
	} // end of onNewTargetEvent(NewTargetEvent)
} // end of class LinearTargetingGun
