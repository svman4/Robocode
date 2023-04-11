/**
 * 30 Ιαν 2021 - 8:00:27 μ.μ.
 * 
 */
package gre.svman4.useful.tree.kdtree;

import gre.svman4.useful.tree.UserData;

/**
 * @author Manos Gerakianakis
 *
 */
public class Point {
	/**
	 * Η θέση στο χώρο.
	 */
	public double		place[];
	public UserData	info;
	public Point() {
		place = new double[2];
	}

}
