package gre.svman4.morfeas;

import gre.svman4.useful.MotionState;
import gre.svman4.useful.RobotState;
import java.awt.Color;
import java.awt.Graphics2D;
import robocode.AdvancedRobot;

/**
 * @date 27 Αυγ 2014
 * @author Manos Gerakianakis
 */
public class RamMovement extends Movement {
	private MotionState target;

	/**
	 * @param me
	 * @param movingPlace
	 * @param enemies
	 */
	public RamMovement(RobotState me, MotionState target ) {
		super(me);
		setTarget(target);
	}

	/* (non-Javadoc)
	 * @see grc.svman4.Movement#getColor() */
	@Override
	public Color getColor() {
		return Color.BLACK;
	}

	public String getName() {
		return "Ram";
	} // end of getName()

	public void onPaint(Graphics2D g) {
		g.setColor(Color.RED);
		g.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) _nextPosition.x,
				(int) _nextPosition.y);
	} // end of onPaint(Graphics2D)

	public void run(AdvancedRobot robot) {
		_nextPosition.setLocation(target);
		goTo(_nextPosition, robot);
		return;
	} // end of run(AdvancedRobot)

	public void setTarget(MotionState tar) {
		target = tar;
	} // end of setTarget(EnemyState)
} // end of class RamMovement()
