package gre.svman4.attack;

import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.MotionState;

public interface IEnemyAttack {

	long getShootingTime();

	

	double getBulletPower();

	FieldPoint getEnemyShootPoint();

	MotionState getTargetPointAtShootingTime();
	double getEnemyEnergy();
	String getEnemyName();

	MotionState getShooter();

} // end of interface
