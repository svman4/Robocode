package gre.svman4.morfeas;

import java.awt.Color;
import java.awt.Graphics2D;
import gre.svman4.useful.MotionState;

public class NeuralNetworkGun extends Gun {
	public Color getColor() {
		return Color.CYAN;
	} // end of getColor()

	public double getFiringAngle(	MotionState shooter, EnemyState target,
																double bulletPower) {
		
		return shooter.getAngleTo(target);
	} // end of getFiringAngle(RobotState,EnemyState,double)

	public String getName() {
		return "NeuralNetworkGun";
	} // end of getName()

	public void onPaint(Graphics2D g) {
		return;
	} // end of onPaint(Graphics2D)
} // end of class NeuralNetworkGun