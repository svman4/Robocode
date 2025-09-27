package gre.svman4.moves.LearningMove.waveSurfer;

import java.awt.Graphics2D;

import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.MotionState;

public interface IWave {

	FieldPoint getWaveStartPoint();

	double getWaveSpeed();

	double getDistanceTravelled();

	void onNewTurn();

	String getShooterName();

	void onPaint(Graphics2D paint);

	double getDirectAngle();
	public MotionState getMineRobotPointAtShooting();

	MotionState getShooter();

	double getFactor(FieldPoint targetLocation);
	int getLateralDirection();
 } // end of interface
