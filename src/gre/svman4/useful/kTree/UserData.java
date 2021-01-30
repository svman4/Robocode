/**
 * 30 Ιαν 2021 - 7:42:20 μ.μ.
 * 
 */
package gre.svman4.useful.kTree;

/**
 * @author Manos Gerakianakis
 *
 */
public class UserData {

	public double	angle;
	public double	distance;
	public double	velocity;
	public double	x ,y;
	public double	time;

	/**
	 * @param targetMovingAngle
	 * @param targetMovingDistance
	 */
	public UserData(double diffAngle, double movingDistance ) {
		this.angle = diffAngle;
		this.distance = movingDistance;
	}

	public double distance() {
		double squaredSum = 0;
		squaredSum += Math.pow(angle, 2);
		squaredSum += Math.pow(distance, 2);
		squaredSum += Math.pow(velocity, 2);
		return Math.sqrt(squaredSum);
	}
} // end of class UserData
