package gre.svman4.moves.oneVsOneMove;

import gre.svman4.guns.INewTargetListener;
import gre.svman4.guns.NewTargetEvent;
import gre.svman4.moves.Move;
import gre.svman4.useful.RobotState;

public abstract class OneVsOneMove extends Move implements INewTargetListener {

	@Override
	public void onNewTargetEvent(NewTargetEvent newTargetEvent) {

		_target = newTargetEvent.getTarget();

	} // end of onNewTargetEvent(NewTargetEvent)

	protected RobotState _target;

	/**
	 * 
	 * @param _mineRobot
	 *          Πληροφορίες απο το robot μας.
	 */
	public OneVsOneMove(RobotState mineRobot ) {
		super(mineRobot);
		return;
	} // end of constructor(RobotState)

} // end of class OneVsOne
