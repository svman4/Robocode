package gre.svman4.guns.LearningGuns.nn.deepQGun;

public interface IDeepQLearningGunAttack {

	double getAttackingDiffAngle();

	double getDistanceWhenShooting();

	double getTargetVelocityWhenShooting();

	double getTargetHeadingWhenShooting();

	double getTargetAdvancingVelocityWhenShooting();

	double getAttackVelocity();

	boolean isReal();

	double getDistanceWhenHitting();

	double getTargetVelocityWhenHitting();

	double getTargetHeadingWhenHitting();

	double getTargetAdvancingVelocityWhenHitting();


} // end of interface
