/**
 * 24 Δεκ 2020 - 3:32:40 μ.μ.
 * 
 */
package gre.svman4.moves.MeleeMove;

import java.awt.Color;

import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.Force;

/**
 * @author Manos Gerakianakis
 *
 */
public class LastPointForce extends Force {


	public LastPointForce(double multiplier) {
		super(multiplier);
	}
	
	/**
	 * @param currentPoint
	 * @param fieldPoints
	 *          Πίνακας με τα σημεία που έχει περάσει το robot. Όσο πιο παλιό το
	 *          σημείο τόσο πιο μακρινή θέση έχει στον πίνακα. Στη θέση
	 *          FieldPoints[0] είναι το πιο κοντινό (χρονικά) σημείο.
	 * @param saveInfo
	 * @return
	 */
	public double[] calculate(FieldPoint currentPoint, FieldPoint[] fieldPoints,
														int saveInfo) {
		double xForce = 0;
		double yForce = 0;

		for (int index = 0; index < fieldPoints.length; index++) {
			FieldPoint point = fieldPoints[index];
			double angle = currentPoint.getAngleTo(point);
			double distanceSq = currentPoint.distanceSq(point);
			/**
			 * Πόσο αδιάφορο είναι το σημείο ανάλογα με την θέση. (Όσο πιο μεγάλο το i
			 * τόσο πιο παλιό το σημείο
			 */
			double dampingParameter = (1) / (Math.pow(multiplier+Double.MIN_NORMAL, (index)));
			xForce += (-Math.sin(angle) / (distanceSq + 1)) * dampingParameter;
			yForce += (-Math.cos(angle) / (distanceSq + 1)) * dampingParameter;
		}
		if(Double.isInfinite(yForce)|| Double.isInfinite(xForce)) {
        	return new double[] { 0, 0 };	
        }
		xForce/=fieldPoints.length;
		yForce/=fieldPoints.length;
		xForce*=multiplier;
		yForce*=multiplier;
		if (saveInfo == Force.SAVE_INFO) {
			setX(xForce);
			setY(yForce);
		}
		return new double[] { xForce, yForce };
	} // end of calculate()

	@Override
	public Color getColor() {
		return Color.magenta;
	} // end of getColor()

	@Override
	protected String getName() {
		return "LastPointForce";
	}

	public Force calculateForce(FieldPoint point, FieldPoint[] lastPositions, int saveInfo) {
		double[]vector=calculate(point,lastPositions,saveInfo);
		Force force=new Force(vector,1);
		return force;
	}
} // end of class LastPointForce
