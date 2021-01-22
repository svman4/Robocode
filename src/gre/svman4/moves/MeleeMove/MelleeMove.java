package gre.svman4.moves.MeleeMove;

import java.util.HashMap;
import gre.svman4.enemies.Enemy;
import gre.svman4.moves.Move;
import gre.svman4.useful.MultipleEnemies;
import gre.svman4.useful.RobotState;

public abstract class MelleeMove extends Move implements MultipleEnemies {

	/**
	 * Περιέχονται όλοι οι αντιπάλοι που έχει βρει το robot.
	 */
	protected HashMap<String, Enemy> _enemies;

	public MelleeMove(RobotState mineRobot ) {
		super(mineRobot);
	} // end of constructor(RobotState)

	@Override
	public void setEnemies(HashMap<String, Enemy> enemies) {
		_enemies = enemies;
	} // end of setEnemies(HashMap<String,Enemy>
} // end of class MelleeMove
