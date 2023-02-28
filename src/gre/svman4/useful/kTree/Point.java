/**
 * 30 Ιαν 2021 - 8:00:27 μ.μ.
 * 
 */
package gre.svman4.useful.kTree;

/**
 * @author Manos Gerakianakis
 *
 */
public class Point {
	/**
	 * Η θέση στο χώρο του kTree.
	 */
	public double place[];
	/**
	 * Οι πληροφορίες που θέλουμε να επιστρέφονται.
	 */
	public Object info;

	public String toString() {
		StringBuilder string = new StringBuilder();
		string.append("\n");
		for (double d : place) {
			string.append(d + " ");
		}
		return string.toString();
	} // end of toString
} // end of class
