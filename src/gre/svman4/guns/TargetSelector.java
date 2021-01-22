/**
 * 2 Ιαν 2021 - 7:03:01 μ.μ.
 * 
 */
package gre.svman4.guns;

import java.util.ArrayList;
import java.util.HashMap;
import gre.svman4.enemies.Enemy;
import gre.svman4.useful.RobotState;
import robocode.ScannedRobotEvent;

/**
 * Επιλέγει το στόχο με τη μικρότερη απόσταση από το robot μας.
 * 
 * @author Manos Gerakianakis
 */
public class TargetSelector {

	HashMap<String, Enemy>	_enemies;
	private RobotState			mineRobot;
	/**
	 * @param event
	 * @param leonidas
	 */
	private Enemy						target	= null;
	/**
	 * @param enemies
	 */
	public TargetSelector(HashMap<String, Enemy> enemies, RobotState me ) {
		this._enemies = enemies;
		mineRobot = me;
	} // end of constructor(HashMap<String,Enemy>)

	public void onScannedRobot(ScannedRobotEvent event) {
		Enemy enemy = _enemies.get(event.getName());
		if (target == null || (target.alive == false)
				|| (enemy.distance(mineRobot) < target.distance(mineRobot))) {
			target = enemy;
			informNewTargetListeners(target);
		}
	} // end of onScannedRobot)
	ArrayList<INewTargetListener> iNewTargetListeners = new ArrayList<>();
	private void informNewTargetListeners(Enemy target) {

		NewTargetEvent newTargetEvent = new NewTargetEvent(target);
		for (INewTargetListener listener : iNewTargetListeners)
			listener.onNewTargetEvent(newTargetEvent);

	}

	public void addNewTargetListener(INewTargetListener listener) {
		iNewTargetListeners.add(listener);
	} // end of addNewTargetListener(INewTargetListener)

	public void removeNewTargetListener(INewTargetListener listener) {
		iNewTargetListeners.remove(listener);
	} // end of removeNewTargetListener(INewTargetListener)

	/**
	 * 
	 */
	public void resetTarget() {
		if (target != null) {
			target.alive = false;
		}
		informNewTargetListeners(target);

	}
} // end of class TargetSelector
