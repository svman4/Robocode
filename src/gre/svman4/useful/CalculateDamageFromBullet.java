/**
 * 24 Δεκ 2020 - 11:10:31 μ.μ.
 * 
 */
package gre.svman4.useful;

/**
 * @author Manos Gerakianakis Υπολογίζει τη ζημία που προκάλεσε η σφαίρα.
 */
public class CalculateDamageFromBullet {

	/**
	 * @param power
	 * @return
	 */
	public static double calculate(double power) {
		double damage = 4 * power;
		if (power > 1) {
			damage += 2 * (power - 1);
		}
		return damage;
	} // end of calculate(double)
} // end of class CalculateDamageFromBullet
