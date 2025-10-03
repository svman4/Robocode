package gre.svman4.moves.segmentMovement;

public interface ISegmentedMovementInfo {

	final double STRATEGIC_POINT_PREFERRED_DISTANCE = 100;
	final int MΙΝ_DISTANCE_FROM_TARGET_POINT_TO_CHANGE_POINT = 5;
	double getStrategicPointDistance();

	double getMinDistanceFromTargetPointToChangePoint();

}
