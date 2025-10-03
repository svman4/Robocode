/**
 * 25 Δεκ 2020 - 11:46:40 π.μ.
 * 
 */
package gre.svman4.useful;

import java.awt.Color;
import java.awt.Graphics2D;

import gre.svman4.leonidas.IPositionHolderInfo;
import gre.svman4.moves.LastPosition;
import robocode.BattleEndedEvent;
import robocode.RoundEndedEvent;
import robocode.StatusEvent;

/**
 * @author Manos Gerakianakis
 *
 */
public class LastPositionHolder implements IBattleStatusListener {
	private static LastPosition _lastPosition = new LastPosition(0, 0);
	private static LastPosition _beforeLastPosition = new LastPosition(0, 0);
	private double MAX_DISTANCE_FOR_SAVE_NEW_LAST_POSITION;
	private double MAX_TIME_FOR_SAVE_NEW_LAST_POSITION;
	private RobotState myRobotState;

	public LastPositionHolder(IPositionHolderInfo props, RobotState robot) {
		MAX_DISTANCE_FOR_SAVE_NEW_LAST_POSITION = (double) props.getMaxDistanceForSaveNewLastPosition();
		MAX_TIME_FOR_SAVE_NEW_LAST_POSITION = (double) props.getMaxTimeForSaveNewLastPosition();
		_lastPosition.setLocation(robot);
		_beforeLastPosition.setLocation(robot);
		myRobotState = robot;
	}

	/**
	 * Ελέγχει και ανανεώνει την προηγούμενη θέση
	 * 
	 * @param mineRobot
	 */
	public void refresh(RobotState mineRobot) {

		// True αν η απόσταση του robot από την προηγούμενη θέση είναι μεγαλύτερη
		// από LeonidasInfo.MAX_DISTANCE_FOR_SAVE_NEW_LAST_POSITION.
		boolean distanceFlag = _lastPosition.distance(mineRobot) > MAX_DISTANCE_FOR_SAVE_NEW_LAST_POSITION;

		// true Αν ο χρόνος από την προηγούμενη αποθήκευση είναι μεγαλύτερος από
		// LeonidasInfo.MAX_TIME_FOR_SAVE_NEW_LAST_POSITION
		boolean timeFlag = mineRobot.updateTime - _lastPosition.getLastUpdate() >= MAX_TIME_FOR_SAVE_NEW_LAST_POSITION;

		if (distanceFlag || timeFlag) {
			_beforeLastPosition.setLocation(_lastPosition);
			_beforeLastPosition.setLastUpdate(_lastPosition.getLastUpdate());
			_lastPosition.setLocation(mineRobot);
			_lastPosition.setLastUpdate(mineRobot.updateTime);
		}
	} // end of refreshLastPosition

	/**
	 * @param paint
	 */
	public static void onPaint(Graphics2D paint) {
		paint.setColor(Color.RED);
		paint.drawOval((int) _lastPosition.x - 2, (int) _lastPosition.y - 2, 4, 4);
		paint.drawOval((int) _beforeLastPosition.x - 2, (int) _beforeLastPosition.y - 2, 4, 4);
	}

	/**
	 * @return
	 */
	public FieldPoint[] getLastPositions() {
		return new FieldPoint[] { _lastPosition, _beforeLastPosition };
	}

	@Override
	public void onRoundEnded(RoundEndedEvent event) {
		
	}

	@Override
	public void onNewTurnEvent(StatusEvent event) {
		refresh(myRobotState);

		
	}

	@Override
	public void onBattleEnded(BattleEndedEvent event) {
		// TODO Auto-generated method stub
		
	}

}
