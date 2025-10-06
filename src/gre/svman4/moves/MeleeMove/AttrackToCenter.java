package gre.svman4.moves.MeleeMove;

import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.Force;

public class AttrackToCenter extends Force {

	public AttrackToCenter(double multiplier) {
		super(multiplier);
	}

	public Force calculateForce(FieldPoint currentPoint, java.awt.geom.Rectangle2D.Double battleField, int saveInfo) {
		double[] vector = calculate(currentPoint, battleField, saveInfo);
		return new Force(vector, 1);
	}

	public double[] calculate(FieldPoint testPoint, java.awt.geom.Rectangle2D.Double battleField, int saveInfo) {
		double xForce = 0, yForce = 0;
		double centerX = battleField.getCenterX();
		double centerY = battleField.getCenterY();
		xForce = testPoint.x - centerX;
		xForce /= battleField.width / 2;
		yForce = testPoint.y - centerY;
		yForce /= battleField.height / 2;
		
		xForce*=multiplier;
		yForce*=multiplier;
		return new double[] { xForce, yForce };
	} // end of calculate()

} // end of class
