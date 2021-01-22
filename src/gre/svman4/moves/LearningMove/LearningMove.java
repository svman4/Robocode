/**
 * Dec 24, 2016 - 10:44:40 PM
 * 
 */
package gre.svman4.moves.LearningMove;

import gre.svman4.attack.Attack;
import gre.svman4.moves.Move;
import gre.svman4.useful.RobotState;

/**
 * @author Manos Gerakianakis
 *
 */
public abstract class LearningMove extends Move {

	/**
	 * @param _mineRobot
	 */
	public LearningMove(RobotState mineRobot ) {
		super(mineRobot);
	}// end of constructor(RobotState)

	/**
	 * Εκπαιδεύει τον οδηγό, για να αποκρούει παρόμοιες επιθέσεις.
	 * 
	 * @param attack
	 *          Η ολοκληρωμένη επίθεση
	 * @param hit
	 *          Αν η επίθεση του αντιπάλου ήταν επιτυχημένη.
	 */
	public abstract void learn(Attack attack, boolean hit);
} // end of class LearningMove
