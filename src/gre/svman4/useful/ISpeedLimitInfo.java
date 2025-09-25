package gre.svman4.useful;

public interface ISpeedLimitInfo {

	double MIN_ANGLE_TO_LOW_SPEED_DEGREES = 30;

	double MIN_RADIAN_TO_LOW_SPEED = Math.toRadians(MIN_ANGLE_TO_LOW_SPEED_DEGREES);

	double getMinangleToLowSpeed();

	double getSpeedOnRobotTurn();

}
