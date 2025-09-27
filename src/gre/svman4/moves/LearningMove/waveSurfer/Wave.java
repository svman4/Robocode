package gre.svman4.moves.LearningMove.waveSurfer;

import java.awt.Color;
import java.awt.Graphics2D;

import gre.svman4.attack.IEnemyAttack;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.MaxEscapeAngle;
import gre.svman4.useful.MotionState;
import robocode.Rules;
import robocode.util.Utils;

public class Wave implements IWave {

	private long fireTime;
	private double enemyEnergy;
	private double waveSpeed;
	private FieldPoint waveStartPoint;
	private MotionState mineRobotPointAtShooting;
	private double distanceTravelled;
	private String shooterName;
	private double directAngleBetweenShooterAndTarget;
	private MotionState shooter;

	public long getFireTime() {
		return fireTime;
	}

	public double getEnemyEnergy() {
		return enemyEnergy;
	}

	public double getWaveSpeed() {
		return waveSpeed;
	}

	public FieldPoint getWaveStartPoint() {
		return waveStartPoint;
	}

	public MotionState getMineRobotPointAtShooting() {
		return mineRobotPointAtShooting;
	}

	public double getDistanceTravelled() {
		return distanceTravelled;
	}

	public Wave(IEnemyAttack newAttack) {
		shooterName = newAttack.getEnemyName();
		fireTime = newAttack.getShootingTime();
		waveSpeed = Rules.getBulletSpeed(newAttack.getBulletPower());
		waveStartPoint = newAttack.getEnemyShootPoint();
		distanceTravelled = waveSpeed;
		enemyEnergy = newAttack.getEnemyEnergy();
		mineRobotPointAtShooting = newAttack.getTargetPointAtShootingTime();
		directAngleBetweenShooterAndTarget = waveStartPoint.getAngleTo(mineRobotPointAtShooting);
		shooter = (MotionState) newAttack.getShooter();

	} // end of constructor(IEnemyAttack)

	public String getShooterName() {
		return shooterName;
	}

	public void onNewTurn() {
		distanceTravelled += waveSpeed;
	}

	public void onPaint(Graphics2D paint) {
		paint.setColor(Color.red);
		FieldPoint tempPoint = waveStartPoint.project(distanceTravelled, directAngleBetweenShooterAndTarget);
		paint.drawLine((int) waveStartPoint.x, (int) waveStartPoint.y, (int) tempPoint.x, (int) tempPoint.y);
		return;
	}

	@Override
	public double getDirectAngle() {
		return directAngleBetweenShooterAndTarget;
	}

	@Override
	public MotionState getShooter() {
		return shooter;
	}

	@Override
	public double getFactor(FieldPoint targetLocation) {
		int lateralDirection = getLateralDirection();
		double offsetAngle = (waveStartPoint.getAngleTo(targetLocation) - getDirectAngle());
		double maxEscapeAngle = MaxEscapeAngle.getMaxEscapeAngle(Rules.MAX_VELOCITY, waveSpeed);
		double factor = Utils.normalRelativeAngle(offsetAngle) / maxEscapeAngle * lateralDirection;
		return factor;

	} // end of getFactor

	@Override
	public int getLateralDirection() {
		return mineRobotPointAtShooting.getLateralDirection(shooter);
	}

} // end of class
