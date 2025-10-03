package gre.svman4.moves.MeleeMove;

public interface IAntigravityMovementInfo extends ILastPointForceInfo{

	double WALL_FORCE_MULTIPLIER = 2;
	double ENEMY_FORCE_MULTIPLIER = 1;
	double KEEP_DISTANCE_MULTIPLIER=4;
	double PREFERRED_DISTANCE_FROM_TARGET=400;
	double getAntigravityWallForceMultiplier();

	double getAntigravityEnemyForceMultiplier();

	double getKeepDistanceFromTargetMultiplier();

	double getPreferredDistanceFromTarget();

	

}
