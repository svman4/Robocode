package gre.svman4.guns.LearningGuns.guessFactorGun;

public interface IGuessFactorGunInfo {
	public int getGuessFactorRollingAverageCounterLimit();

	public int getGuessFactorBins();

	public int getGuessFactorDistanceBins();

	public int getGuessFactorWallDistanceBins();

	public int getGuessFactorVelocityBins();

	public int getGuessFactorLateralVelocityBins();

	public double getGuessFactorWallMaxDistance();

	public double getGuessFactorMaxDistance();
	public double getGuessFactorVirtualAttackWeight();
	public double getGuessFactorRealAttackWeight();

	double GUESS_FACTOR_MAX_DISTANCE = 600;
	double GUESS_FACTOR_WALL_MAX_DISTANCE = 100;
	int GUESS_FACTOR_LATERAL_VELOCITY_BINS = 4;
	int GUESS_FACTOR_VELOCITY_BINS = 4;
	int GUESS_FACTOR_WALL_DISTANCE_BINS = 5;
	int GUESS_FACTOR_DISTANCE_BINS = 8;
	static final int GUESS_FACTOR_ROLLING_AVERAGE_COUNTER_LIMIT = 25;
	static final int GUESS_FACTOR_BINS = 60;
	double GUESS_FACTOR_REAL_ATTACK_WEIGHT=2;
	double GUESS_FACTOR_VIRTUAL_ATTACK_WEIGHT=1.0;
} // end of interface
