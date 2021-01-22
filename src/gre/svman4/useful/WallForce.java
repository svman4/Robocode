/**
 * 24 Δεκ 2020 - 3:17:12 μ.μ.
 * 
 */
package gre.svman4.useful;

import java.awt.Color;
import java.awt.geom.Rectangle2D;

/**
 * @author Manos Gerakianakis 24/12/2020 Δημιουργία
 */
public class WallForce extends Force {
	public double[] calculate(FieldPoint point, Rectangle2D movingArea,
														int saveData) {
		double xForce = 0;
		double yForce = 0;
		xForce += 1 / Math.pow(point.x, 2);
		xForce -= 1 / Math.pow(movingArea.getMaxX() - point.x, 2);
		yForce += 1 / Math.pow(point.y, 2);
		yForce -= 1 / Math.pow(movingArea.getMaxY() - point.y, 2);

		if (saveData == Force.SAVE_INFO) {
			setX(xForce);
			setY(yForce);
		}
		return new double[] { xForce, yForce };
	} // end of calculateForceFromWalls()

	@Override
	public Color getColor() {
		return Color.GREEN;
	}

	@Override
	protected String getName() {

		return "WallForce";
	}
} // end of class WallForce
