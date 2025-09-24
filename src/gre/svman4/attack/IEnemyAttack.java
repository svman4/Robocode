package gre.svman4.attack;

import gre.svman4.useful.FieldPoint;

public interface IEnemyAttack {

	long getShootingTime();

	double getEnemyEnergy();

	double getBulletPower();

	FieldPoint getEnemyShootPoint();

	FieldPoint getTargetPointAtShootingTime();

	String getEnemyName();

} // end of interface
