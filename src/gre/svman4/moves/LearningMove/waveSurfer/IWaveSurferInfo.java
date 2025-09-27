package gre.svman4.moves.LearningMove.waveSurfer;

import gre.svman4.moves.IMoveInfo;

public interface IWaveSurferInfo extends IMoveInfo {

	double getWaveSurferMaxDistance();

	int getWaveSurferDistanceBins();

	int getWaveSurferVeloctyBins();

	int getWaveSurferBins();
	double MAX_DISTANCE=1000;
	int DISTANCE_BINS=6;
	int VELOCITY_BINS=4;
	int BINS=21;
	int ROLLING_AVERAGE_LIMIT=20;
	double NO_HIT_ATTACK_REWARD = 0;
	double HIT_ATTACK_REWARD = 1;
	int NUMBER_OF_ANGLE_FOR_PREDICTION=6;
	int getWaveSurferRollingAverageLimit();

	double getWaveSurferNoHitAttackReward();

	double getWaveSurferHitAttackReward();

	int getNumberOfAngleForPrediction();
	

} // end of interface
