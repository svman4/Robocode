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
public class AntigravityMovement extends MelleeMove {
	private WallForce				wallForce				= new WallForce();
	private EnemyForce			enemyForce			= new EnemyForce();
	private LastPointForce	lastPointForce	= new LastPointForce();
	public AntigravityMovement(RobotState mineRobot ) {
		super(mineRobot);
		
	} // end of constructor(RobotState)

	@Override
	public String getName() {
		return "AntigravityMovement";
	} // end of getName

	double[] antigravityForce = { 0, 0 };

	@Override
	public MovingOrder getMovingInfo() {

		// Calculate force from the walls

		double wForce[] = wallForce.calculate(_mineRobot, _movingArea,
				Force.SAVE_INFO);

		// Calculate force from enemies
		double enForce[] = enemyForce.calculate(_enemies, _mineRobot,
				Force.SAVE_INFO);
		// calculate force from lastPosition

		double laForce[] = lastPointForce.calculate(_mineRobot, LastPositionHolder.getLastPositions(),
				Force.SAVE_INFO);

		// Connecting and calculate the movingAngle.

		double xForce = 0;
		xForce += wForce[0];
		xForce += enForce[0];
		xForce += laForce[0];

		double yForce = 0;
		yForce += wForce[1];
		yForce += enForce[1];
		yForce += laForce[1];
		if (xForce == 0 && yForce == 0) {
			return null;
		}
		if (xForce == Double.NaN || yForce == Double.NaN)
			System.out.println("NaN value on Forces");
		double angle = Math.atan2(xForce, yForce);
		_movingAngle = WallSmoothing.run(_movingArea, WALL_MARGIN, _mineRobot,
				angle, WallSmoothing.ORIENTATION_LEFT);


		return new MovingOrder(_movingAngle, Rules.MAX_VELOCITY, 50);
	} // end of getMovingInfo()
	/** δείχνει την διεύθυνση που θα ακολουθήσει το robot */
	private double _movingAngle = 0;

	@Override
	public void onPaint(Graphics2D paint) {
	    super.onPaint(paint);
	    
	    // Αποθήκευση αρχικών ρυθμίσεων για επαναφορά
	    java.awt.Stroke originalStroke = paint.getStroke();
	    java.awt.Color originalColor = paint.getColor();
	    
	    // Σχεδίαση δυνάμεων με διαφορετικά χρώματα και βέλη
	    double max = Double.MIN_VALUE;
	    max = Double.max(max, wallForce.abs());
	    max = Double.max(max, lastPointForce.abs());
	    max = Double.max(max, enemyForce.abs());

	    // Δύναμη από τοίχους (Μπλε)
	    paint.setColor(new java.awt.Color(0, 0, 255, 150));
	    paint.setStroke(new java.awt.BasicStroke(2));
	    wallForce.onPaint(_mineRobot, max, paint);

	    // Δύναμη από τελευταία θέση (Πράσινο)
	    paint.setColor(new java.awt.Color(0, 255, 0, 150));
	    paint.setStroke(new java.awt.BasicStroke(2));
	    lastPointForce.onPaint(_mineRobot, max, paint);

	    // Δύναμη από εχθρούς (Κόκκινο)
	    paint.setColor(new java.awt.Color(255, 0, 0, 150));
	    paint.setStroke(new java.awt.BasicStroke(2));
	    enemyForce.onPaint(_mineRobot, max, paint);

	    // Σχεδίαση διεύθυνσης κίνησης (Κίτρινο βέλος με παχύτερη γραμμή)
	    FieldPoint point = _mineRobot.project(50, _movingAngle);
	    paint.setColor(new java.awt.Color(255, 255, 0, 200));
	    paint.setStroke(new java.awt.BasicStroke(3));
	    paint.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) point.x, (int) point.y);
	    
	    // Προσθήκη κεφαλίδας βέλους για διεύθυνση
	    drawArrowHead(paint, _mineRobot.x, _mineRobot.y, point.x, point.y, 10, 10);

	    // Σχεδίαση τελευταίας θέσης (Μωβ κύκλος)
	    paint.setColor(new java.awt.Color(128, 0, 128, 150));
	    paint.setStroke(new java.awt.BasicStroke(2));
	    LastPositionHolder.onPaint(paint);
	    
	    // Επαναφορά αρχικών ρυθμίσεων
	    paint.setStroke(originalStroke);
	    paint.setColor(originalColor);
	}

	/**
	 * Σχεδιάζει την κεφαλίδα ενός βέλους.
	 * 
	 * @param g      Το αντικείμενο Graphics2D.
	 * @param x1     Η x συντεταγμένη της αρχής του βέλους.
	 * @param y1     Η y συντεταγμένη της αρχής του βέλους.
	 * @param x2     Η x συντεταγμένη του τέλους του βέλους.
	 * @param y2     Η y συντεταγμένη του τέλους του βέλους.
	 * @param width  Το πλάτος της κεφαλίδας.
	 * @param height Το ύψος της κεφαλίδας.
	 */
	private void drawArrowHead(Graphics2D g, double x1, double y1, double x2, double y2, int width, int height) {
	    double dx = x2 - x1;
	    double dy = y2 - y1;
	    double angle = Math.atan2(dy, dx);
	    java.awt.geom.AffineTransform at = java.awt.geom.AffineTransform.getTranslateInstance(x2, y2);
	    at.rotate(angle - Math.PI / 2);
	    
	    java.awt.Polygon arrowHead = new java.awt.Polygon();
	    arrowHead.addPoint(0, 0);
	    arrowHead.addPoint(-width / 2, -height);
	    arrowHead.addPoint(width / 2, -height);
	    
	    g.fill(at.createTransformedShape(arrowHead));
	}

} // end of class AntigravityMovement
