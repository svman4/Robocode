package gre.svman4.moves.segmentMovement;

public interface ISegmentedMovementInfo {

	final double STRATEGIC_POINT_PREFERRED_DISTANCE = 100;
	final int MΙΝ_DISTANCE_FROM_TARGET_POINT_TO_CHANGE_POINT = 20;
	final long STRATEGIC_PLACE_TURN_RATE=50;
	double getStrategicPointDistance();

	double getMinDistanceFromTargetPointToChangePoint();

	long getStrategicPlaceTurnRate();
	
} // end of interface
