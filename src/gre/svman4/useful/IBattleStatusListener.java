/**
 * 21 Ιαν 2021 - 2:40:20 μ.μ.

 */
package gre.svman4.useful;

import robocode.BattleEndedEvent;
import robocode.RoundEndedEvent;
import robocode.StatusEvent;

/**
 * @author Manos Gerakianakis
 *
 */
public interface IBattleStatusListener {
	public void onNewTurnEvent(StatusEvent event);
	public void onRoundEnded(RoundEndedEvent event);
	public void onBattleEnded(BattleEndedEvent event);
} // end of interface IOnNewTurnListener
