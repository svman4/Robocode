package gre.svman4.moves.segmentMovement;

import java.awt.Color;
import java.awt.Graphics2D;

import gre.svman4.moves.MovingOrder;
import gre.svman4.moves.LearningMove.waveSurfer.WaveSurfer;
import gre.svman4.moves.MeleeMove.AntigravityMovement;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.RobotState;

public class SegmentedMovement extends WaveSurfer {


	
	private AntigravityMovement antigravity;
	/**
	 * Το στρατηγικό σημείο που θέλει να φτάσει το robot μας.
	 */
	private FieldPoint targetPoint;
	private ISegmentedMovementInfo props;
	private double paintAngle;
	private boolean changeTargetPointFlag=true;

	public SegmentedMovement(ISegmentedMovementInfo info, RobotState mineRobot,
			AntigravityMovement antigravity) {
		super(mineRobot,info);
		props = info;
		
		this.antigravity = antigravity;
		targetPoint = (FieldPoint) mineRobot;
	}

	@Override
	public String getName() {
		return "Segmented Move - Wave surfer";
	} // end of getName()

	@Override
	public MovingOrder getMovingInfo() {
		// Αλλαγή σημείου στόχου αν χρειάζεται
		if (_mineRobot.distance(targetPoint) < props.getMinDistanceFromTargetPointToChangePoint()) {
			changeTargetPointFlag=true;
		}
		if (changeTargetPointFlag==true) {
			assert antigravity!=null: "Δεν έχει δωθεί antigravity object στο segmentedMovement";
			selectNewStrategicPoint();
			changeTargetPointFlag=false;
		}
		MovingOrder movingInfo = super.getMovingInfo();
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
		assert antigravity!=null: "Δεν έχει δωθεί antigravity object στο segmentedMovement";
		antigravity.onPaint(paint);
		// σχεδιάζει το σημείο που έχει επιλεγεί σαν στρατηγικός στόχος.
		paint.setColor(Color.BLUE);
		paint.fillOval((int) targetPoint.x - 5, (int) targetPoint.y, 10, 10);
		// σχεδιάζει τη γωνία κίνησης του robot.
		FieldPoint tempPoint = _mineRobot.project(30, paintAngle);
		paint.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) tempPoint.x, (int) tempPoint.y);
	}// end of onPaint

	@Override
	public void onHitByBullet() {
		super.onHitByBullet();
		// εφόσον χτυπήθηκε αλλάζει στρατηγικό σημείο.
		changeTargetPointFlag=true;
	} // end of onHitByBullet
	
} // end of class
