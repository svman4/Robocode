package gre.svman4.moves;

import gre.svman4.enemies.Enemy;
import gre.svman4.moves.MeleeMove.MinimumRiskMovement;
import gre.svman4.useful.RobotState;
import java.awt.geom.Rectangle2D;
import java.util.HashMap;
import java.util.Iterator;

/**
 * @date 23 Απρ 2015
 * @author Manos Gerakianakis
 */
@Deprecated
public class MoveManager {
	/**
	 * Το μέγεθος του πεδίου μάχης
	 */
	private Rectangle2D.Double			battleSize;
	/**
	 * Όλοι οι αντίπαλοι που υπάρχουν στο πεδίο μάχης και έχει εντοπίσει το robot.
	 */
	private HashMap<String, Enemy>	enemies;

	private MinimumRiskMovement			minimumRiskMovement;

	/**
	 * @param enemies
	 *          Οι αντίπαλοι που υπάρχουν στο πεδίο
	 * @param me
	 *          Πληροφορίες σχετικές με το robot.
	 */
	public MoveManager(RobotState me,HashMap<String, Enemy> enemies ) {
		this.enemies = enemies;
		minimumRiskMovement = new MinimumRiskMovement(me);
		return;
	} // end of constructor(HashMap<String,Enemy),RobotState)

	public Rectangle2D.Double getBattleSize() {
		return battleSize;
	}

	/** Μετράει πόσοι αντίπαλοι είναι εν ζωή */
	@SuppressWarnings("unused")
	private int getNumberOfAliveEnemy() {
		Iterator<Enemy> enemyIt = enemies.values().iterator();
		int answ = 00;
		while (enemyIt.hasNext()) {
			if (enemyIt.next().alive == true)
				answ++;
		}
		return answ;
	} // end of getNumberOfAliveEnemy()

	public void run() {

		return;
	} // end of run()

	public void setBattleSize(Rectangle2D.Double battleSize) {
		this.battleSize = battleSize;
		minimumRiskMovement.setMovingArea(battleSize);
		return;
	}

} // end of class MoveManager
