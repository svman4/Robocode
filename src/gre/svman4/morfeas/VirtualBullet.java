package gre.svman4.morfeas;

import gre.svman4.useful.MotionState;

public class VirtualBullet extends MotionState {
	private static final long	serialVersionUID	= -7728575866887975300L;
	public int								gunNumber;
	// public OneVsOneGun gun;
	public EnemyState					target;

	public VirtualBullet(double x, double y ) {
		super(x, y);
	} // end of constructor(double,double)
} // end of class VirtualBullet