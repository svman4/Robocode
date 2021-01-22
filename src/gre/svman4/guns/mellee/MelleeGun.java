/**
 * Dec 4, 2016 - 5:22:07 PM
 * 
 */
package gre.svman4.guns.mellee;

import java.awt.Graphics2D;
import java.util.HashMap;
import gre.svman4.enemies.Enemy;
import gre.svman4.guns.Gun;
import gre.svman4.guns.GunInformation;
import gre.svman4.useful.MultipleEnemies;
import gre.svman4.useful.RobotState;
import robocode.ScannedRobotEvent;

/**
 * @author Manos Gerakianakis
 *
 */
public abstract class MelleeGun extends Gun implements MultipleEnemies {
	protected HashMap<String, Enemy> _enemies;
	public MelleeGun(RobotState mineRobot) {
		super(mineRobot);
	} // end of constructor(RobotState)

	public MelleeGun(RobotState mineRobot, HashMap<String, Enemy> enemies ) {
		super(mineRobot);
		setEnemies(enemies);
	} // end of constructor MelleeGun(RobotState, Hashmap<String,Enemy>


	@Override
	public abstract GunInformation getFiringInformation();

	@Override
	public void onStatus() {
		
	}

	@Override
	public void onScannedRobot(ScannedRobotEvent event) {
		
	}

	@Override
	public void onPaint(Graphics2D paint) {
		
	}

	@Override
	public void onRoundEnd() {
		
	}
	/* (non-Javadoc)
	 * @see gre.svman4.guns.mellee.MultipleEnemies#setEnemies(java.util.HashMap)
	 */
	@Override
	public void setEnemies(HashMap<String,Enemy> enemies) {
		_enemies=enemies;
	} 
} // end of class MelleeClass
