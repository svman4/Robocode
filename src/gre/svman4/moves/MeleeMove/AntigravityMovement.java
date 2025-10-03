/* To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates and open the template
 * in the editor. */
package gre.svman4.moves.MeleeMove;

import java.awt.Graphics2D;
import java.util.ArrayList;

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
public class AntigravityMovement extends MeleeMove {
	private WallForce wallForce = new WallForce();
	private EnemyForce enemyForce = new EnemyForce();
	private LastPointForce lastPointForce = null;

	private double wallMargin;
	private ArrayList<Force> forces = new ArrayList<>();

	public AntigravityMovement(RobotState _robot, IAntigravityMovementInfo props) {
		super(_robot);
		forces.add(wallForce);
		forces.add(enemyForce);
		lastPointForce = new LastPointForce(props);
		forces.add(lastPointForce);

		wallMargin = props.getWallMargin();
	}

	@Override
	public String getName() {
		return "AntigravityMovement";
	} // end of getName

	private LastPositionHolder lastPositionHolder;

	public double getMovingAngle() {
		// Calculate force from the walls
//		double wallForceVector[] = wallForce.calculate(_mineRobot, _movingArea, Force.SAVE_INFO);

		// Calculate force from enemies
		//double enemyForceVector[] = enemyForce.calculate(_enemies, _mineRobot, Force.SAVE_INFO);
		// calculate force from lastPosition


//		assert (lastPositionHolder!=null);
//		double lastPositionForceVector[] = { 0.0, 0.0 };		
//		lastPositionForceVector = lastPointForce.calculate(_mineRobot, lastPositionHolder.getLastPositions(),
//					Force.SAVE_INFO);
		


		double[] forceSum=new double[] {0,0};
		for (Force force : forces) {
			double forceVector[] = force.calculate(_mineRobot, _movingArea, Force.SAVE_INFO);
			forceSum[0]+=forceVector[0];
			forceSum[1]+=forceVector[1];
		}
//		double xForce = 0;
//		xForce += wallForceVector[0];
//		xForce += enemyForceVector[0];
//		xForce += lastPositionForceVector[0];
//
//		double yForce = 0;
//		yForce += wallForceVector[1];
//		yForce += enemyForceVector[1];
//		yForce += lastPositionForceVector[1];
		if (forceSum[0] == 0 && forceSum[1] == 0) {
			return Double.MAX_VALUE;
		}
		if (forceSum[0] == Double.NaN || forceSum[1] == Double.NaN)
			System.out.println("NaN value on Forces");
		double angle = Math.atan2(forceSum[0], forceSum[1]);
		return angle;

	}

	@Override
	public MovingOrder getMovingInfo() {

		double angle = getMovingAngle();
		if (angle == Double.MAX_VALUE) {
			return null;
		}
		_movingAngle = WallSmoothing.run(_movingArea, wallMargin, _mineRobot, angle, WallSmoothing.ORIENTATION_LEFT);

		return new MovingOrder(_movingAngle, Rules.MAX_VELOCITY, 50);
	} // end of getMovingInfo()

	/** δείχνει την διεύθυνση που θα ακολουθήσει το robot */
	private double _movingAngle = 0;

	@Override
	public void onPaint(Graphics2D paint) {

		super.onPaint(paint);

		// Αποθήκευση αρχικών ρυθμίσεων γραφικών
		java.awt.Stroke originalStroke = paint.getStroke();
		java.awt.Color originalColor = paint.getColor();

		// Υπολογισμός μέγιστης δύναμης για κανονικοποίηση
		Double[] max = new Double[]{Double.MIN_VALUE};
		for (Force force : forces) {
			max[0]=Double.max(max[0],force.abs());
		}
//		max[0] = Double.max(max[0], wallForce.abs());
//		max[0] = Double.max(max[0], lastPointForce.abs());
//		max[0] = Double.max(max[0], enemyForce.abs());
		
		
		
		// Σχεδίαση δυνάμεων με διαφορετικά χρώματα
		
//		wallForce.onPaint(_mineRobot, max[0], paint);
//		lastPointForce.onPaint(_mineRobot, max, paint);
//		enemyForce.onPaint(_mineRobot, max, paint);

		forces.forEach(force-> {
			force.onPaint(_mineRobot,max[0],paint);
		});
		// Σχεδίαση κατεύθυνσης κίνησης με έντονη γραμμή
		paint.setStroke(new java.awt.BasicStroke(3));
		paint.setColor(java.awt.Color.GREEN);
		FieldPoint point = _mineRobot.project(80, _movingAngle);
		paint.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) point.x, (int) point.y);

		// Προσθήκη βέλους στην κατεύθυνση
		drawArrow(paint, _mineRobot.x, _mineRobot.y, point.x, point.y);

		// Σχεδίαση τελευταίας θέσης με ειδικό δείκτη
		assert lastPositionHolder != null;

		paint.setColor(java.awt.Color.ORANGE);
		paint.setStroke(new java.awt.BasicStroke(2));
		FieldPoint lastPos = lastPositionHolder.getLastPositions()[0];
		if (lastPos != null) {
			int markerSize = 12;
			paint.drawOval((int) lastPos.x - markerSize / 2, (int) lastPos.y - markerSize / 2, markerSize, markerSize);
			paint.drawLine((int) lastPos.x - markerSize / 2, (int) lastPos.y - markerSize / 2,
					(int) lastPos.x + markerSize / 2, (int) lastPos.y + markerSize / 2);
			paint.drawLine((int) lastPos.x - markerSize / 2, (int) lastPos.y + markerSize / 2,
					(int) lastPos.x + markerSize / 2, (int) lastPos.y - markerSize / 2);
		}

		// Προσθήκη κύκλου ασφαλείας γύρω από το ρομπότ
		paint.setColor(new java.awt.Color(255, 255, 0, 70)); // Ημιδιάφανο κίτρινο
		paint.fillOval((int) (_mineRobot.x - 20), (int) (_mineRobot.y - 20), (int) (20 * 2), (int) (20 * 2));
		paint.setColor(java.awt.Color.YELLOW);
		paint.setStroke(new java.awt.BasicStroke(1.5f, java.awt.BasicStroke.CAP_BUTT, java.awt.BasicStroke.JOIN_BEVEL,
				0, new float[] { 5 }, 0)); // Διακεκομμένη γραμμή
		paint.drawOval((int) (_mineRobot.x - 20), (int) (_mineRobot.y - 20), (int) (20 * 2), (int) (20 * 2));

		// Επαναφορά αρχικών ρυθμίσεων
		paint.setStroke(originalStroke);
		paint.setColor(originalColor);

		// Σχεδίαση πληροφοριών κειμένου
		paint.setColor(java.awt.Color.WHITE);
		paint.drawString("Antigravity Movement", (int) _mineRobot.x + 20, (int) _mineRobot.y - 20);
		paint.drawString(String.format("Angle: %.2f°", Math.toDegrees(_movingAngle)), (int) _mineRobot.x + 20,
				(int) _mineRobot.y - 5);
	}

	// Βοηθητική μέθοδος για σχεδίαση βέλους
	private void drawArrow(Graphics2D g, double x1, double y1, double x2, double y2) {
		double dx = x2 - x1;
		double dy = y2 - y1;
		double angle = Math.atan2(dy, dx);
		int len = (int) Math.sqrt(dx * dx + dy * dy);

		java.awt.geom.AffineTransform oldTransform = g.getTransform();

		g.translate(x1, y1);
		g.rotate(angle);

		// Σχεδίαση γραμμής βέλους
		g.drawLine(0, 0, len, 0);

		// Σχεδίαση κεφαλής βέλους
		int arrowHeadSize = 10;
		g.fillPolygon(new int[] { len, len - arrowHeadSize, len - arrowHeadSize, len },
				new int[] { 0, -arrowHeadSize / 2, arrowHeadSize / 2, 0 }, 4);

		g.setTransform(oldTransform);

	}

	@Override
	public void onRoundEnded(RoundEndedEvent event) {
		if (lastPositionHolder != null) {
			lastPositionHolder.refresh(_mineRobot);
		}
	} // end of onRoundEnded(RoundEndedEvent

	public void setLastPositionHolder(LastPositionHolder _lastPositionHolder) {
		lastPositionHolder = _lastPositionHolder;
	}

} // end of class AntigravityMovement
