/**
 * Jan 7, 2016 - 12:38:51 AM
 * 
 */
package gre.svman4.radars;

import java.util.HashMap;
import gre.svman4.enemies.Enemy;
import robocode.AdvancedRobot;
import robocode.ScannedRobotEvent;

/**
 * @author manos
 *
 */
public class MeleeRadar extends Radar {

	protected HashMap<String, Enemy> _enemies;

	/**
	 * @param robot
	 *          To robot στο οποίο βρίσκεται το radar.
	 */
	public MeleeRadar(AdvancedRobot robot ) {
		super(robot);
		return;
	} // end of MeleeRadar(AdvancedRobot,Strategy()

	public void setEnemies(HashMap<String, Enemy> enemies) {
		_enemies = enemies;
		return;
	} // end of setEnemies(ArrayList<Enemy>)

	public void onScannedRobot(ScannedRobotEvent event) {
		_robot.setTurnRadarRightRadians(Double.MAX_VALUE);
		return;
	} // end of onScannedRobot(ScannedRobotEvent)

	/* (non-Javadoc)
	 * @see gre.svman4.radars.Radar#getName() */
	@Override
	public String getName() {
		return "Melee Radar";
	} // end of getName()

} // end of class MeleeRadar
