/**
 * Jan 10, 2016 - 11:47:48 AM
 * 
 */
package gre.svman4.moves.oneVsOneMove;

import java.awt.Color;
import java.awt.Graphics2D;
import gre.svman4.moves.MovingOrder;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.RobotState;
import robocode.RoundEndedEvent;

/**
 * Δίνει εντολές στο robot να κατευθυνθεί απευθείας προς το αντίπαλο robot.
 * 
 * Κατά την υλοποίηση της θα πρέπει να ενημερώνεται για τον αντίπαλο μέσω του
 * <i>INewTargetListener</i>
 * 
 * @author manos Gerakianakis
 *
 */
public class RamMove extends OneVsOneMove {

	public RamMove(RobotState _mineRobot ) {
		super(_mineRobot);
	} // end of constructor(RobotState)

	/* (non-Javadoc)
	 * @see gre.svman4.Moves.Move#getName() */
	@Override
	public String getName() {
		return "RamMove";
	} // end of getName()

	/* (non-Javadoc)
	 * @see gre.svman4.Moves.Move#onPaint(java.awt.Graphics2D) */
	@Override
	public void onPaint(Graphics2D paint) {
		{
			// Εμφανίζει την απόσταση απο τον εχθρό στην οθόνη.
			paint.setColor(Color.GREEN);
			final FieldPoint tempPoint = new FieldPoint();
			double temp;
			temp = _mineRobot.distance(_target);
			paint.setColor(getColor(-100, -temp + 100, 100));
			paint.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) _target.x,
					(int) _target.y);
			tempPoint.setLocation(_mineRobot.getMeanPoint(_target));
			paint.drawString(String.format("%.0fpx", temp), (int) tempPoint.x,
					(int) tempPoint.y);
		}
		return;
	} // end of onPaint(Graphics2D)

	/* (non-Javadoc)
	 * @see gre.svman4.Moves.Move#run(gre.svman4.useful.RobotState) */
	@Override
	public MovingOrder getMovingInfo() {
		if (_target == null) {
			return null;
		}
		MovingOrder order = new MovingOrder();
		order.speed = (8);
		order.distance = (_mineRobot.distance(_target));
		order.movingAngle = (_mineRobot.getAngleTo(_target));
		return order;
	} // end of run(RobotState)

	@Override
	public void onRoundEnded(RoundEndedEvent event) {
		// TODO Auto-generated method stub
		
	}
} // end of class RamMove
