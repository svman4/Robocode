package gre.svman4.guns.LearningGuns.DeepQGun;

public interface IDeepQLearningAttack {

	double getAttackingDiffAngle();

	double getDistanceWhenShooting();

	double getTargetVelocityWhenShooting();

	double getTargetHeadingWhenShooting();

	double getTargetAdvancingVelocityWhenShooting();

	double getAttackVelocity();

	double getDistanceWhenHitting();

	double getTargetVelocityWhenHitting();

	double getTargetHeadingWhenHitting();

	double getTargetAdvancingVelocityWhenHitting();

	boolean isReal();

}
