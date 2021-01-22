/**
 * 22 Ιαν 2021 - 8:13:39 μ.μ.

 */
package gre.svman4.guns;

import gre.svman4.enemies.Enemy;

/**
 * @author Manos Gerakianakis
 *
 */
public interface INewAttackLaunchListener {

	/**
	 * @param _target
	 * @param info
	 */
	void onNewAttack(Enemy _target, GunInformation info);

} // end of INewAttackLaunchListener
