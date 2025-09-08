package gre.svman4.moves;

import java.awt.Color;
import java.awt.Graphics2D;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.RobotState;
import robocode.RoundEndedEvent;

/**
 * Οδηγεί το robot σε ευθεία γραμμή.
 * 
 * @since 13 - 02-2016
 * 
 * @author Manos Gerakianakis
 *
 */
public class StraightMove extends Move{

	private double wallMargin=0;
	public StraightMove(RobotState mineRobot ,IStraightMoveInfo props) {
		super(mineRobot);
		wallMargin=props.getWallMargin();
		return;
	} // end of StraightMove(RobotState)

	@Override
	public String getName() {
		return "Straight Move";
	} // end of getName()
	private double	_directionAngle;

	private double	_directionSpeed;
	@Override
	public void onPaint(Graphics2D paint) {
		paint.setColor(Color.GREEN);
		final FieldPoint temp = new FieldPoint(
				_mineRobot.project(_directionSpeed + 5, _directionAngle));
		paint.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) temp.x,
				(int) temp.y);
		return;
	} // end of onPaint(Graphics2D)

	@Override
	public MovingOrder getMovingInfo() {
		final FieldPoint newPoint = _mineRobot.project(50, _mineRobot.heading);
		MovingOrder order=goTo(newPoint);
		order.movingAngle=WallSmoothing.run(_movingArea,wallMargin,_mineRobot, order.movingAngle,WallSmoothing.ORIENTATION_LEFT);
		return order;
	} // end of run();

	@Override
	public void onRoundEnded(RoundEndedEvent event) {
		// TODO Auto-generated method stub
		
	}
} // end of class StraightMove
