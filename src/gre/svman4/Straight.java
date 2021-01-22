package gre.svman4;

import gre.svman4.morfeas.EnemyState;
import gre.svman4.morfeas.OneVsOneMovementStrategy;
import gre.svman4.useful.RobotState;
import java.awt.Color;
import java.awt.geom.Rectangle2D;
import robocode.AdvancedRobot;

/**
 * @date 8 Οκτ 2014
 * @author Manos Gerakianakis
 */
public class Straight extends OneVsOneMovementStrategy {
	public Straight(RobotState me, Rectangle2D movingArea, EnemyState target ) {
		super(me, movingArea, target);
	} // end of constructor(RobotSTate,Rectangle2D,EnemyState)

	public Color getColor() {
		return Color.MAGENTA;
	} // end of getColor()

	/* (non-Javadoc)
	 * @see grc.svman4.Movement#getName() */
	@Override
	public String getName() {
		return "Straight";
	} // end of getName()

	public void run(AdvancedRobot robot) {
		_movingAngle = 0;
		if (_mineRobot.distance(_target) < 22) {
			_movingAngle = Math.PI;
		} else if (_mineRobot.distance(_target) < 50) {
			_movingAngle = _mineRobot.getAngleTo(_target) - (Math.PI / 2);
		} else {
			_movingAngle = robot.getHeadingRadians();
		}

		_movingAngle = wallSmoothing(_mineRobot, _movingAngle, 1);
		goTo(_movingAngle, 100, robot);
	}// end of run(robot)
} // end of class Straight
