package gre.svman4.morfeas;

import gre.svman4.useful.RobotState;
import java.awt.geom.Rectangle2D;
import java.util.HashMap;

/**
 * @date 27 Αυγ 2014
 * @author Manos Gerakianakis
 */
public abstract class MelleeMovementStrategy extends Movement {

	protected HashMap<String, EnemyState> enemies;

	public MelleeMovementStrategy(RobotState me, Rectangle2D movingArea,
			HashMap<String, EnemyState> enemies ) {
		super(me);
		setEnemies(enemies);
		setMovingArea(movingArea);
	} // end of constructor(RobotState,HashMap<String,EnemyState>)

	private void setEnemies(HashMap<String, EnemyState> enemies) {
		this.enemies = enemies;
	} // end of setEnemies(HashMap<String,EnemyState>)
} // end of class MelleeMovementStrategy
