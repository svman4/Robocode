package gre.svman4.moves.segmentMovement;

import gre.svman4.moves.LearningMove.waveSurfer.IWaveSurferInfo;

public interface ISegmentedMovementInfo extends IWaveSurferInfo{

	final double STRATEGIC_POINT_PREFERRED_DISTANCE = 100;
	final int MΙΝ_DISTANCE_FROM_TARGET_POINT_TO_CHANGE_POINT = 5;
	double getStrategicPointDistance();

	double getMinDistanceFromTargetPointToChangePoint();

}
