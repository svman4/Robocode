package gre.svman4;

import gre.svman4.attack.IEnemyAttack;
import gre.svman4.enemies.Enemy;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.RobotState;

public class EnemyAttack implements IEnemyAttack {

	private double enemyEnergyAtShootingTime;
	private double bulletPower;
	private FieldPoint startPointOfAttack;
	private FieldPoint targetPointAtShootingTime;
	private String shooterName;
	private long timeWhenShooting;

	public EnemyAttack(Enemy shooter, RobotState target, long time) {
		shooterName=shooter.name;
		startPointOfAttack=(FieldPoint)shooter.clone();
		enemyEnergyAtShootingTime=shooter.deltaEnergy+shooter.energy;
		bulletPower=shooter.deltaEnergy;
		targetPointAtShootingTime=(FieldPoint) target.clone();
		timeWhenShooting=time-1;		
	} // end of constructor


	@Override
	public double getEnemyEnergy() {
		
		return enemyEnergyAtShootingTime;
	}

	@Override
	public double getBulletPower() {
		
		return bulletPower;
	}

	@Override
	public FieldPoint getEnemyShootPoint() {
		
		return startPointOfAttack;
	}

	@Override
	public FieldPoint getTargetPointAtShootingTime() {
		
		return targetPointAtShootingTime;
	}

	@Override
	public String getEnemyName() {
		// TODO Auto-generated method stub
		return shooterName;
	}

	@Override
	public long getShootingTime() {
		// TODO Auto-generated method stub
		return timeWhenShooting;
	}
 
} // end of class EnemyAttack
