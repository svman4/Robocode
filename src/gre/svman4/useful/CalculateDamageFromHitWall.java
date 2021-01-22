/**
 * 24 Δεκ 2020 - 11:29:13 μ.μ.
 * 
 */
package gre.svman4.useful;

/**
 * @author Manos Gerakianakis
 *
 */
public class CalculateDamageFromHitWall {

	/**
	 * @param velocity
	 * @return
	 */
	public static double calculate(double velocity) {
		double damage = 0;
		damage = Math.abs(velocity) * 0.5 - 1;
		if (damage < 0) {
			damage = 0;
		}
		return damage;
	} // end of calculate(double)

}// end of class CalculateDamageFromHitWall
