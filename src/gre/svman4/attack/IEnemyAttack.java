package gre.svman4.attack;

import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.MotionState;

public interface IEnemyAttack {

	long getShootingTime();

	double getEnemyEnergy();

	double getBulletPower();

	FieldPoint getEnemyShootPoint();

	MotionState getTargetPointAtShootingTime();

	String getEnemyName();

	MotionState getShooter();

} // end of interface
