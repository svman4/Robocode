/**
 * 24 Δεκ 2020 - 3:17:32 μ.μ.
 * 
 */
package gre.svman4.useful;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * @author Manos Gerakianakis
 *
 */
public abstract class Force {

	public static final int			SAVE_INFO				= 1;
	public static final int			_NO_SAVE				= 0;
	private static final double	SAMPLE_DISTANCE	= 50;
	double[]										force						= { 0, 0 };
	public double getX() {
		return force[0];
	} // end of getX()

	public double getY() {
		return force[1];
	} // end of getY()

	public void setX(double x) {
		force[0] = x;
	} // end of setX(double)

	public void setY(double y) {
		force[1] = y;
	} // end of setY(double)

	public abstract Color getColor();

	/**
	 * @param _mineRobot
	 * @param paint
	 */
	public void onPaint(FieldPoint point, Graphics2D paint) {
		paint.setColor(getColor());
		double angle = Math.atan2(getX(), getY());
		FieldPoint paintPoint = point.project(50, angle);
		paint.drawLine((int) point.x, (int) point.y, (int) paintPoint.x,
				(int) paintPoint.y);
	} // end of onPaint(FieldPoint,Graphics2D)

	/**
	 * @param _mineRobot
	 * @param paint
	 */
	public void onPaint(FieldPoint point, double maxSize, Graphics2D paint) {
		paint.setColor(getColor());
		double abs = abs();
		double distance = SAMPLE_DISTANCE * (abs / maxSize);
		double angle = Math.atan2(getX(), getY());
		FieldPoint paintPoint = point.project(distance, angle);
		paint.drawLine((int) point.x, (int) point.y, (int) paintPoint.x,
				(int) paintPoint.y);

	} // end of onPaint(FieldPoint,Graphics2D)

	/**
	 * @return
	 */
	protected abstract String getName();

	/**
	 * @return
	 */
	public double abs() {
		double x = getX();
		double y = getY();
		double result = Math.sqrt(Math.pow(x, 2) + Math.pow(y, 2));
		if (Double.isInfinite(result)) {
			result = Double.MAX_VALUE;
		}
		return result;
	}
} // end of class Force
