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
	int BINS=20;
	int ROLLING_AVERAGE_LIMIT=200;
	int getWaveSurferRollingAverageLimit();

	double getWaveSurferNoHitAttackReward();

	double getWaveSurferHitAttackReward();
	

} // end of interface
