package gre.svman4.guns.LearningGuns;

import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.MotionState;
import gre.svman4.useful.RobotState;

public interface IAttack {

	double getAttackingDiffAngle();

	double getTargetMaxEscapeAngleWhenShooting();


	double getDistanceWhenShooting();

	double getTargetLateralVelocityWhenShooting();

	double getTargetVelocityWhenShooting();

	int getTargetLateralDirectionWhenShooting();

	String getTargetName();

	boolean isReal();

	double getTargetHeadingWhenShooting();

	double getTargetAdvancingVelocityWhenShooting();

	double getAttackVelocity();

	double getDistanceWhenHitting();

	double getTargetVelocityWhenHitting();

	double getTargetHeadingWhenHitting();

	double getTargetAdvancingVelocityWhenHitting();

	RobotState getTargetPointWhenShooting();

	MotionState getShooterMotionStateWhenShooting();

	double getTargetEnergyWhenShooting();

	double getTargetDeltaHeadingWhenShooting();

	double getTargetDeltaVelocityWhenShooting();

	FieldPoint getTargetPointWhenHitting();

} // end of IAttack
