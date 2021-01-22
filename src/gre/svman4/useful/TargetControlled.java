/**
 * Dec 22, 2016 - 12:19:14 AM
 * 
 */
package gre.svman4.useful;

/**
 * @author Manos Gerakianakis
 * @deprecated
 */
public interface TargetControlled {
	/**
	 * Αποθηκεύει το αντίπαλο robot που στοχεύει το robot.
	 * 
	 * @param enemy
	 */
	public void setTarget(RobotState enemy);

} // end of interface TargetControlled
