/* To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates and open the template
 * in the editor. */
package gre.svman4.moves.MeleeMove;

import java.awt.Graphics2D;

import gre.svman4.moves.MovingOrder;
import gre.svman4.moves.WallSmoothing;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.Force;
import gre.svman4.useful.LastPositionHolder;
import gre.svman4.useful.RobotState;
import gre.svman4.useful.WallForce;
import robocode.RoundEndedEvent;
import robocode.Rules;

/**
 * <p>
 * Αυτός ο ελεγκτής δεν έχει ολοκληρωθεί. Έλεγχος κίνησης του robot.
 * Χρησιμοποιείται συνήθως σε περιβάλλον με πολλούς αντιπάλους.
 * </p>
 *
 * <p>
 * Υπολογίζει δυνάμεις και κινείται ώστε το σύνολο των δυνάμεων να είναι
 * μηδέν.<br>
 * Οι δυνάμεις που υπολογίζει είναι:
 * </p>
 *
 * <ul>
 * <li>Δύναμη απομάκρυνσης από κάθε αντίπαλο.<br>
 * Πολαπλασιασμένη με την ενέργεια του αντιπάλου.&nbsp;</li>
 * <li>Δύναμη απομάκρυνσης από κάθε τοίχο.&nbsp;<br>
 * Για να μη κλείνεται το robot κοντά σε τοίχους ή σε γωνίες.</li>
 * <li>Δύναμη απομάκρυνσης από την τελευταία θέση.&nbsp;<br>
 * Για να μη βρίσκεται πολύ ώρα στην ίδια θέση και γίνεται εύκολος στόχος.</li>
 * </ul>
 *
 * 19/12/2018 - Δημιουργία ελεγκτή
 *
 * @author svman4
 */
public class AntigravityMovement extends MelleeMove   {
	private WallForce				wallForce				= new WallForce();
	private EnemyForce			enemyForce			= new EnemyForce();
	private LastPointForce	lastPointForce=null;
	private double wallMargin;


	public AntigravityMovement(RobotState _robot, IAntigravityMovementInfo props ) {
		super(_robot);
		lastPointForce= new LastPointForce(props);
		wallMargin=props.getWallMargin();
	}
	@Override
	public String getName() {
		return "AntigravityMovement";
	} // end of getName

	double[] antigravityForce = { 0, 0 };
	private LastPositionHolder lastPositionHolder;

	@Override
	public MovingOrder getMovingInfo() {

		// Calculate force from the walls

		double wallForceVector[] = wallForce.calculate(_mineRobot, _movingArea,
				Force.SAVE_INFO);

		// Calculate force from enemies
		double enemyForceVector[] = enemyForce.calculate(_enemies, _mineRobot,
				Force.SAVE_INFO);
		// calculate force from lastPosition
		double lastPositionForceVector[]={0.0,0.0};
		if(lastPositionHolder!=null) {
			lastPositionForceVector= lastPointForce.calculate(_mineRobot, lastPositionHolder.getLastPositions(),
				Force.SAVE_INFO);
		} 

		// Connecting and calculate the movingAngle.

		double xForce = 0;
		xForce += wallForceVector[0];
		xForce += enemyForceVector[0];
		xForce += lastPositionForceVector[0];

		double yForce = 0;
		yForce += wallForceVector[1];
		yForce += enemyForceVector[1];
		yForce += lastPositionForceVector[1];
		if (xForce == 0 && yForce == 0) {
			return null;
		}
		if (xForce == Double.NaN || yForce == Double.NaN)
			System.out.println("NaN value on Forces");
		double angle = Math.atan2(xForce, yForce);
		_movingAngle = WallSmoothing.run(_movingArea, wallMargin, _mineRobot,
				angle, WallSmoothing.ORIENTATION_LEFT);


		return new MovingOrder(_movingAngle, Rules.MAX_VELOCITY, 50);
	} // end of getMovingInfo()
	/** δείχνει την διεύθυνση που θα ακολουθήσει το robot */
	private double _movingAngle = 0;

	@Override
	public void onPaint(Graphics2D paint) {
		super.onPaint(paint);
		// draw force

		double max = Double.MIN_VALUE;
		max = Double.max(max, wallForce.abs());
		max = Double.max(max, lastPointForce.abs());
		max = Double.max(max, enemyForce.abs());

		wallForce.onPaint(_mineRobot, max, paint);
		lastPointForce.onPaint(_mineRobot, max, paint);
		enemyForce.onPaint(_mineRobot, max, paint);

		// draw direction
		FieldPoint point = _mineRobot.project(50, _movingAngle);
		paint.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) point.x,
				(int) point.y);

		// draw last point
		LastPositionHolder.onPaint(paint);
	}
	// private final FieldPoint _lastPosition;

	@Override
	public void onRoundEnded(RoundEndedEvent event) {
		lastPositionHolder.refresh(_mineRobot);	
	} //end of onRoundEnded(RoundEndedEvent
	public void setLastPositionHolder(LastPositionHolder _lastPositionHolder) {
		lastPositionHolder=_lastPositionHolder;
	}

} // end of class AntigravityMovement
