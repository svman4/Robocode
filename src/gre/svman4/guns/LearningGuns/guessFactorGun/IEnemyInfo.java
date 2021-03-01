/**
 * 24 Δεκ 2020 - 11:55:15 π.μ.
 * 
 */
package gre.svman4.guns.LearningGuns.guessFactorGun;

/**
 * @author Manos Gerakianakis
 *
 */
interface IEnemyInfo {

	int			ROLLING_AVERAGE_COUNTER_LIMIT	= 100;
	int			BINS													= 60;
	int			DINSTANCE_BINS								= 8;
	int			WALL_DISTANCE_BINS						= 5;
	double	WALL_MAX_DISTANCE							= 100;
	double	MAX_DISTANCE									= 600;
	int			VELOCITY_BINS									= 4;
	int			LATERAL_VELOCITY_BINS					= 4;
	long REAL_ATTACK_LEARNING_HEIGHT_LIMIT = 20;

} // end of IEnemyInfo