package gre.svman4.moves.segmentMovement;

import java.awt.Graphics2D;

import gre.svman4.moves.Move;
import gre.svman4.moves.MovingOrder;
import gre.svman4.moves.LearningMove.waveSurfer.WaveSurfer;
import gre.svman4.moves.MeleeMove.AntigravityMovement;
import gre.svman4.useful.RobotState;

public class SegmentedMovement extends Move{

	private WaveSurfer surfer;
	private AntigravityMovement antigravity;

	public SegmentedMovement(RobotState mineRobot,WaveSurfer surfer, AntigravityMovement antigravity) {
		super(mineRobot);
		this.surfer=surfer;
		this.antigravity=antigravity;
	}

	@Override
	public String getName() {
		return "Segmented Move - "+surfer.getName();
	} // end of getName()

	@Override
	public MovingOrder getMovingInfo() {
		return null;
	} // end of getMovingInfo

	@Override
	public void onPaint(Graphics2D paint) {
		super.onPaint(paint);
		// paint waveSurfer
		surfer.onPaint(paint);
		antigravity.onPaint(paint);
	}// end of onPaint
	
} // end of class
