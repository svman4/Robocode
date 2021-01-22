/**
 * 2 Ιαν 2021 - 7:11:19 μ.μ.
 * 
 */
package gre.svman4.guns;

import gre.svman4.enemies.Enemy;

/**
 * @author Manos Gerakianakis
 *
 */
public class NewTargetEvent {

	private Enemy target;

	/**
	 * @param target
	 */
	public NewTargetEvent(Enemy target ) {
		this.target = target;
	} // end of constructor(Enemy)

	public Enemy getTarget() {
		return target;
	}
} // end of class NewTargetEvent
