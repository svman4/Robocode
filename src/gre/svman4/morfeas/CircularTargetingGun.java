package gre.svman4.morfeas;

import gre.svman4.Morfeas;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.MotionState;
import java.awt.Color;
import java.awt.Graphics2D;
import robocode.Rules;
import robocode.util.Utils;

class CircularTargetingGun extends Gun {
	@Override
	public Color getColor() {
		return Color.orange;
	} // end of getColor()

	public double getFiringAngle(	MotionState shooter, EnemyState target,
																double bulletPower) {
		double deltaTime = 0;
		double enemyHeading = target.heading;
		FieldPoint predictedPoint = new FieldPoint(target.x, target.y);
		if (target.velocity != 0) {
			do {
				deltaTime++;
				predictedPoint.x += Math.sin(enemyHeading) * target.velocity;
				predictedPoint.y += Math.cos(enemyHeading) * target.velocity;
				enemyHeading += target.deltaHeading;
				if (Morfeas._battleField.contains(predictedPoint) == false) {
					break;
				}
			} while ((deltaTime * Rules.getBulletSpeed(bulletPower) < shooter
					.distance(predictedPoint)) == true);
		}
		double theta = Utils
				.normalAbsoluteAngle(shooter.getAngleTo(predictedPoint));
		// double theta= Math.atan2(predictedPoint.x - shooter.x, predictedPoint.y -
		// shooter.y));
		return theta;
	} // end of getFiringAngle(RobotState,EnemyState,double)

	@Override
	public String getName() {
		return "Circular Targeting";
	} // end of getName()

	public void onPaint(Graphics2D g) {
		return;
	} // end of onPaint(Graphics2D)

} // end of class CircularTargetingGun