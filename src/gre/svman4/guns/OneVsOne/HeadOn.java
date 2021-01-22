/**
 * Dec 5, 2016 - 1:21:40 AM
 * 
 */
package gre.svman4.guns.OneVsOne;

import java.awt.Graphics2D;
import gre.svman4.guns.GunInformation;
import gre.svman4.guns.NewTargetEvent;
import gre.svman4.useful.RobotState;
import robocode.Rules;

/**
 * @author Manos Gerakianakis
 *
 */
public class HeadOn extends OneVsOneGun {

	@Override
	public void onPaint(Graphics2D paint) {
		super.onPaint(paint);
		return;
	} // end of onPaint(Graphics2D)

	public HeadOn(RobotState me) {
		super(me);
		return;
	} // end of constructor (RobotState)

	/* (non-Javadoc)
	 * @see gre.svman4.guns.Gun#getFiringInformation() */
	@Override
	public GunInformation getFiringInformation() {
		GunInformation info = new GunInformation();
		if (_mineRobot.energy < 2 || _target.alive == false) {
			return null;
		}
		info.bulletPower = 2 * Rules.MAX_BULLET_POWER / 3;
		info.shootingAngle = this._mineRobot.getAngleTo(_target);
		return info;
	} // end of getFiringInformation;

	/* (non-Javadoc)
	 * @see gre.svman4.guns.Gun#getName()
	 */
	@Override
	public String getName() {
		return "HeadOn";
	} // end of getName()

	@Override
	public void onNewTargetEvent(NewTargetEvent newTargetEvent) {
		_target=newTargetEvent.getTarget();
	}

} // end of class HeadOn()
