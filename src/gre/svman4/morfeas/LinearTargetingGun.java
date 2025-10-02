package gre.svman4.morfeas;

import java.awt.Color;
import java.awt.Graphics2D;
import gre.svman4.useful.MotionState;
import robocode.Rules;

public class LinearTargetingGun extends Gun {
	public Color getColor() {
		return Color.RED;
	} // end of getColor

	public double getFiringAngle(	MotionState shooter, EnemyState target,
																double bulletPower) {
		double directAngle = shooter.getAngleTo(target);
		return directAngle
				- target.velocity * Math.sin(directAngle - target.heading)
						/ Rules.getBulletSpeed(bulletPower);
	} // end of getFiringAngle(RobotState,EnemyState,double)

	public String getName() {
		return "LinearTargetingGun";
	} // end of getName

	public void onPaint(Graphics2D g) {
		return;
	} // end of onPaint(Graphics2D)
} // end of class LinearTargetingGun