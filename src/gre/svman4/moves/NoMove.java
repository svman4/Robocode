/**
 * Dec 18, 2016 - 10:03:33 PM
 * 
 */
package gre.svman4.moves;

import gre.svman4.useful.RobotState;
import robocode.RoundEndedEvent;

/**
 * Έλεγχος κίνησης του robot. Σε αυτή την κίνηση του robot το robot παραμένει
 * ακίνητο.
 * 
 * 
 * @author Manos Gerakianakis
 *
 */
public class NoMove extends Move {

	public NoMove(RobotState mineRobot) {
		super(mineRobot);
	} // end of constructor(RobotState,HashMap<String,Enemy>)

	@Override
	public String getName() {
		return "NoMove";
	} // end of getName()
	/* (non-Javadoc)
	 * @see gre.svman4.moves.Move#run() */
	@Override
	public MovingOrder getMovingInfo() {
		return null;
	} // end of run()

	@Override
	public void onRoundEnded(RoundEndedEvent event) {
		// TODO Auto-generated method stub
		
	}

} // end of class NoMove();
