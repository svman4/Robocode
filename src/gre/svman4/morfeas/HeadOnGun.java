package gre.svman4.morfeas;

import java.awt.Color;
import java.awt.Graphics2D;
import gre.svman4.useful.MotionState;

/**
 * Σημαδεύει απευθείας στον αντίπαλο.
 * 
 * @date 27 Ιουλ 2014
 * @author Manos Gerakianakis
 */
public class HeadOnGun extends Gun {
	@Override
	public Color getColor() {
		return Color.YELLOW;
	} // end of getColor() @Override

	@Override
	public double getFiringAngle(	MotionState shooter, EnemyState target,
																double bulletPower) {
		return shooter.getAngleTo(target);
	} // end of getFiringAngle(RobotState,EnemyState,double);

	/**
	 * Επιστρέφει το όνομα του όπλου.
	 */
	public String getName() {
		return "headOn";
	} // end of getName()

	public void onPaint(Graphics2D g) {
		return;
	} // end of onPaint(Graphics2D)
} // end of class HeadOnGun