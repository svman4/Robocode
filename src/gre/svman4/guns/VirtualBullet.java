package gre.svman4.guns;

import java.awt.Color;
import java.awt.Graphics2D;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.MotionState;

public class VirtualBullet extends MotionState {
	/**
	 * 
	 */
	private static final long	serialVersionUID	= 1L;
	/**
	 * Περιγράφει την θέση εκκίνησης της επίθεσης.
	 */
	private FieldPoint				startPosition			= new FieldPoint();

	private MotionState							target;

	public VirtualBullet(double x, double y ) {
		super(x, y);
		startPosition.setLocation(x, y);
		return;
	} // end of constructor(double,double)

	public FieldPoint getStartPosition() {
		return startPosition;
	}

	public MotionState getTarget() {
		return target;
	}

	public void onPaint(Graphics2D paint) {
		paint.setColor(Color.BLUE);
		paint.fillOval((int) this.x - 3, (int) this.y - 3, 6, 6);
	}// end of onPaint(Graphics2D)

	public void setStartPosition(FieldPoint startPosition) {
		this.startPosition = startPosition;
	}

	public void setTarget(MotionState target) {
		this.target = target;
	}
}
