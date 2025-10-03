package gre.svman4.leonidas;

import gre.svman4.attack.IEnemyAttack;
import gre.svman4.enemies.Enemy;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.MotionState;
import gre.svman4.useful.RobotState;

public class EnemyAttack implements IEnemyAttack {

	private double enemyEnergyAtShootingTime;
	private double bulletPower;
	private FieldPoint startPointOfAttack;
	private MotionState targetPointAtShootingTime;
	private String shooterName;
	private long timeWhenShooting;
	private MotionState shooter;

	public EnemyAttack(Enemy shooter, RobotState target, long time) {
		shooterName=shooter.name;
		startPointOfAttack=(FieldPoint)shooter.clone();
		enemyEnergyAtShootingTime=shooter.deltaEnergy+shooter.energy;
		bulletPower=shooter.deltaEnergy;
		targetPointAtShootingTime=(MotionState) target.clone();
		timeWhenShooting=time-1;		
		this.shooter=(MotionState) shooter.clone();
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
	public MotionState getTargetPointAtShootingTime() {
		
		return targetPointAtShootingTime;
	}

	@Override
	public String getEnemyName() {
		return shooterName;
	}

	@Override
	public long getShootingTime() {
		return timeWhenShooting;
	}


	@Override
	public MotionState getShooter() {
		return shooter;
	}
 
} // end of class EnemyAttack
