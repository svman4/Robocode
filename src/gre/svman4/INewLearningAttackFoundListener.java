/**
 * 2 Ιαν 2021 - 9:49:12 μ.μ.
 * 
 */
package gre.svman4;

import gre.svman4.attack.Attack;

/**
 * @author Manos Gerakianakis
 *
 */
public interface INewLearningAttackFoundListener {

	/**
	 * @param attack
	 */
	void onNewLearningAttackFound(Attack attack);

} // end of interface INewLearningAttackFoundListener
