package gre.svman4.morfeas;

import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.MotionState;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;

class IterativeLinearTargetingGun extends Gun {
	public Color getColor() {
		return Color.orange;
	} // end of getColor

	public double getFiringAngle(	MotionState shooter, EnemyState target,
																double bulletPower) {
		double deltaTime = 0;
		double battleFieldHeight = 800;// getBattleFieldHeight(),
		double battleFieldWidth = 600;// getBattleFieldWidth();
		FieldPoint predictedPoint = new FieldPoint(target.x, target.y);

		while ((++deltaTime) * (20.0 - 3.0 * bulletPower) < Point2D.Double.distance(
				shooter.getX(), shooter.getY(), predictedPoint.getX(),
				predictedPoint.getY())) {
			predictedPoint.x += Math.sin(target.heading) * target.velocity;
			predictedPoint.y += Math.cos(target.heading) * target.velocity;
			if (predictedPoint.x < 18.0 || predictedPoint.y < 18.0
					|| predictedPoint.x > battleFieldWidth - 18.0
					|| predictedPoint.y > battleFieldHeight - 18.0) {
				predictedPoint.x = Math.min(Math.max(18.0, predictedPoint.x),
						battleFieldWidth - 18.0);
				predictedPoint.y = Math.min(Math.max(18.0, predictedPoint.y),
						battleFieldHeight - 18.0);
				break;
			}
		}
		return shooter.getAngleTo(predictedPoint);
	} // end of getFiringAngle(RobotState,EnemyState,double)

	public String getName() {
		return "IterativeLinearTargetingGun";
	} // end of getName

	public void onPaint(Graphics2D g) {
		return;
	} // end of onPaint(Graphics2D)
} // end of class LinearTargetingGun