/**
 * Dec 25, 2016 - 11:57:14 AM
 * 
 */
package gre.svman4.useful;

import java.util.HashMap;
import gre.svman4.enemies.Enemy;

/**
 * @author Manos Gerakianakis
 *
 */
public interface MultipleEnemies {

	void setEnemies(HashMap<String, Enemy> enemies);
}