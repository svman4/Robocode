/**
 * Dec 18, 2016 - 10:12:45 PM
 * 
 */
package gre.svman4.guns;

import gre.svman4.useful.RobotState;

/**
 * @author Manos Gerakianakis
 *
 */
public class NoGun extends Gun {
	
	public NoGun(RobotState mineRobot) {
		super(mineRobot);
	}
	@Override
	public GunInformation getFiringInformation() {
		return null;
	} // end of getFiringInformation()

	/* (non-Javadoc)
	 * @see gre.svman4.guns.Gun#getName()
	 */
	@Override
	public String getName() {
		return "NoGun";
	} // end of getName()
}