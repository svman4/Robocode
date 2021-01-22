/**
 * 24 Δεκ 2020 - 12:13:34 μ.μ.
 * 
 */
package gre.svman4.enemies;

/**
 * 24/12/2020
 * Εντοπίζει σε ποιό σημείο του πεδίου μάχης βρίσκεται ο αντίπαλος.
 * 
 * @author Manos Gerakianakis
 * 
 *
 */
public class FindRelativePosition {
	public static final int	ON_CENTER		= 0;
	public static final int	NEAR_WALL		= 1;
	public static final int	NEAR_CORNER	= 2;
	/**
	 * Υπολογιζεί σε ποιό σημείο του πεδίου μάχης είναι ο αντίπαλαος.
	 * 
	 * @param enemy
	 * @return
	 */
	public static int run(Enemy enemy) {

		return ON_CENTER;
	}

}
