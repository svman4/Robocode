/**
 * 24 Δεκ 2020 - 3:22:42 μ.μ.
 * 
 */
package gre.svman4.moves.MeleeMove;

import java.awt.Color;
import java.util.HashMap;
import java.util.Iterator;
import gre.svman4.enemies.Enemy;
import gre.svman4.useful.Force;
import gre.svman4.useful.RobotState;

/**
 * @author Manos Gerakianakis * Υπολογίζει την δύναμη που δέχεται το robot από
 *         τους αντιπάλους. Αν ένας αντίπαλος είναι ανενεργός τότε δεν τον
 *         υπολογίζει.
 */
public class EnemyForce extends Force {
	private HashMap<String, Enemy> enemies;

	public double[] calculate( RobotState mineRobot, int saveInfo) {
		double xForce = 0, yForce = 0;
		double angleToEnemy;
		double distanceSq;
		double enemyEnergy;
		int aliveEnemiesCount = 0;
		assert enemies!=null;
		Iterator<Enemy> it = enemies.values().iterator();
		while (it.hasNext()) {
			Enemy enemy = it.next();
			if (enemy.alive == false) {
				continue;
			}
			aliveEnemiesCount++;
			enemyEnergy = enemy.energy;
			angleToEnemy = mineRobot.getAngleTo(enemy);
			distanceSq = mineRobot.distanceSq(enemy);

			xForce -= enemyEnergy * Math.sin(angleToEnemy) / (distanceSq + 1);
			yForce -= enemyEnergy * Math.cos(angleToEnemy) / (distanceSq + 1);
		}

		if (aliveEnemiesCount == 0) {
			xForce = 0;
			yForce = 0;
		} else {
			xForce = xForce / aliveEnemiesCount;
			yForce = yForce / aliveEnemiesCount;
		}
		if (saveInfo == Force.SAVE_INFO) {
			setX(xForce);
			setY(yForce);
		}
		return new double[] { xForce, yForce };
	} // end of calculateForceFromEnemies;

	@Override
	public Color getColor() {
		return Color.PINK;
	} // end of getColor()

	@Override
	protected String getName() {
		return "EnemyForce";
	}

	public EnemyForce(HashMap<String, Enemy> enemies) {
		this.enemies=enemies;
	} // end of enemyForce
} // end of class
