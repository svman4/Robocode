package gre.svman4.moves.segmentMovement;

import java.awt.Color;
import java.awt.Graphics2D;

import gre.svman4.moves.Move;
import gre.svman4.moves.MovingOrder;
import gre.svman4.moves.LearningMove.waveSurfer.WaveSurfer;
import gre.svman4.moves.MeleeMove.AntigravityMovement;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.RobotState;

public class SegmentedMovement extends Move {

	private static final int ΜΙΝ_DISTANCE_FROM_TARGET_POINT_TO_CHANGE_POINT = 5;
	private WaveSurfer surfer;
	private AntigravityMovement antigravity;
	/**
	 * Το στρατηγικό σημείο που θέλει να φτάσει το robot μας.
	 */
	private FieldPoint targetPoint;
	private ISegmentedMovementInfo props;
	private double paintAngle;

	public SegmentedMovement(ISegmentedMovementInfo info, RobotState mineRobot, WaveSurfer surfer,
			AntigravityMovement antigravity) {
		super(mineRobot);
		props = info;
		this.surfer = surfer;
		this.antigravity = antigravity;
		targetPoint = (FieldPoint) mineRobot;
	}

	@Override
	public String getName() {
		return "Segmented Move - " + surfer.getName();
	} // end of getName()

	@Override
	public MovingOrder getMovingInfo() {
		// Αλλαγή σημείου στόχου αν χρειάζεται
		if (_mineRobot.distance(targetPoint) < ΜΙΝ_DISTANCE_FROM_TARGET_POINT_TO_CHANGE_POINT) {
			selectNewStrategicPoint();
		}
		MovingOrder movingInfo = surfer.getMovingInfo();
		paintAngle = movingInfo.movingAngle;
		return movingInfo;
	} // end of getMovingInfo

	private void selectNewStrategicPoint() {
		double antigravityAngle = antigravity.getMovingAngle();
		targetPoint = _mineRobot.project(props.getStrategicPointDistance(), antigravityAngle);
	} // end of selectNewStrategicPoint()

	@Override
	public void onPaint(Graphics2D paint) {
		super.onPaint(paint);
		// paint waveSurfer
		surfer.onPaint(paint);
		antigravity.onPaint(paint);
		// σχεδιάζει το σημείο που έχει επιλεγεί σαν στρατηγικός στόχος.
		paint.setColor(Color.BLUE);
		paint.fillOval((int) targetPoint.x - 5, (int) targetPoint.y, 10, 10);
		// σχεδιάζει τη γωνία κίνησης του robot.
		FieldPoint tempPoint = _mineRobot.project(30, paintAngle);
		paint.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) tempPoint.x, (int) tempPoint.y);
	}// end of onPaint

} // end of class
