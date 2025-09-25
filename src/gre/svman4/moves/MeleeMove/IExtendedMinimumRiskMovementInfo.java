package gre.svman4.moves.MeleeMove;

import gre.svman4.moves.IMoveInfo;

public interface IExtendedMinimumRiskMovementInfo extends IMoveInfo {

	
	double CLOSEST_CORNER_EVAL_FACTOR = 0.5;
	int BETTER_DISTANCE_FROM_CLOSEST_CORNER = 250;
	double getClosestCornerEvalFactor();
	int getBetterDistanceFromClosestCorner();

}
