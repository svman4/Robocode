/**
 * Dec 18, 2016 - 9:27:20 PM
 *
 */
package gre.svman4.attack;

import gre.svman4.useful.Buffer;
import gre.svman4.useful.MotionState;
import gre.svman4.useful.RobotState;

/**
 * Αποθηκεύει χρήσιμες πληροφορίες σχετικά με την κατάσταση του robot που
 * δίνεται.
 *
 * @author Manos Gerakianakis
 *
 */
public class AttackLog {
	/** Η ενέργεια του robot. */
	public double				robotEnergy;
	/**
	 * Το ιστορικό κίνησης.
	 */
	public Buffer				robotLiteralDirection;
	/** Η θέση του robot. */
	public MotionState	robotPoint;

	public AttackLog(RobotState robot ) {
		robotPoint = new MotionState(robot);
		robotEnergy = robot.energy;
		// TODO πιθανόν να αλλάζει διαρκώς και να μη παραμένει σταθερό.
		robotLiteralDirection = robot.lateralDirectionArray;
	} // end of // constructor(RobotState)
        @Override
        public String toString() { 
            String text;
            text=robotPoint.toString()+","+robotEnergy+","+robotLiteralDirection.toString()+"";            
            return text;
        }
} // end of class AttackLog
