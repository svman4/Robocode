package gre.svman4.guns.OneVsOne;

import java.awt.Color;
import java.awt.Graphics2D;
import gre.svman4.guns.Gun;
import gre.svman4.guns.INewTargetListener;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.RobotState;

public abstract class OneVsOneGun extends Gun implements INewTargetListener{
	@Override
	public void onPaint(Graphics2D paint) {
		super.onPaint(paint);
		paint.setColor(Color.RED);
		paint.fillOval((int) _target.x - 9, (int) _target.y - 9, 18, 18);
              //  showLineWithDistanceOnScreen(paint);
		
	}
	protected RobotState				_target;
	public OneVsOneGun(RobotState me) {
		super(me);
	} // end of constructor(RobotState)
    //    @Override
//	public void setTarget(RobotState enemy) {
//		_target=enemy;
//	} // end of setTarget(Enemy)

    protected void showLineWithDistanceOnScreen(Graphics2D paint) {
        {
			// Εμφανίζει την απόσταση απο τον εχθρό στην οθόνη.
			final FieldPoint tempPoint = new FieldPoint();
			double temp;
			temp = _mineRobot.distance(_target);
			paint.setColor(getColor(-100, -temp + 100, 100));
			paint.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) _target.x, (int) _target.y);
			tempPoint.setLocation(_mineRobot.getMeanPoint(_target));
			paint.drawString(String.format("%.0fpx", temp), (int) tempPoint.x,
					(int) tempPoint.y);
		}
    }
} // end of abstact class OneVsOneGun