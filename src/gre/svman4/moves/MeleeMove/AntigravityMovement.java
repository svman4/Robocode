/* To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates and open the template
 * in the editor. */
package gre.svman4.moves.MeleeMove;

import java.awt.Graphics2D;

import gre.svman4.guns.INewTargetListener;
import gre.svman4.guns.NewTargetEvent;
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
 * 19/12/2018 - Δημιουργία ελεγκτή<br>
 * 2025-10-04 - Αναθεώρηση κώδικα, προσθήκη σχολίων και βελτιώσεων.
 *
 * @author svman4
 */
public class AntigravityMovement extends MeleeMove implements INewTargetListener {
	// --- Σταθερές για τη σχεδίαση στο onPaint (καλύτερη πρακτική από "magic numbers") ---
	private static final int MOVING_LINE_LENGTH = 80;
	private static final int LAST_POS_MARKER_SIZE = 12;
	private static final int SAFETY_CIRCLE_RADIUS = 20;
	private static final float SAFETY_CIRCLE_STROKE_WIDTH = 1.5f;
	private static final int ARROW_HEAD_SIZE = 10;

	// --- Δυνάμεις που επηρεάζουν την κίνηση ---
	private WallForce wallForce;
	private EnemyForce enemyForce;
	// Το lastPointForce μπορεί να μην αρχικοποιηθεί πάντα, οπότε το αρχικοποιούμε σε null.
	// ΣΧΟΛΙΟ: Η αρχικοποίηση εδώ σε null είναι καλή πρακτική για σαφήνεια.
	private LastPointForce lastPointForce = null;
	private KeepDistanceFromTarget keepDistanceFromTarget;
	private double wallMargin;

	public AntigravityMovement(RobotState _robot, IAntigravityMovementInfo props) {
		super(_robot);
		lastPointForce = new LastPointForce(props.getLastPointForceDampingFactor());
		wallForce = new WallForce(props.getAntigravityWallForceMultiplier());
		enemyForce = new EnemyForce(props.getAntigravityEnemyForceMultiplier());
		keepDistanceFromTarget = new KeepDistanceFromTarget(props.getKeepDistanceFromTargetMultiplier(),
				props.getPreferredDistanceFromTarget());
		wallMargin = props.getWallMargin();

	}

	@Override
	public String getName() {
		return "AntigravityMovement";
	} // end of getName

	/**
	 * Αντικείμενο που κρατά το ιστορικό των τελευταίων θέσεων του ρομπότ.
	 * Χρησιμοποιείται για να υπολογιστεί η δύναμη απομάκρυνσης από αυτές.
	 */
	private LastPositionHolder lastPositionHolder;

	/**
	 * Υπολογίζει τη συνολική δύναμη που ασκείται στο ρομπότ και επιστρέφει
	 * τη γωνία (σε ακτίνια) του result-ανύσματος της δύναμης.
	 * Αυτή η γωνία αντιπροσωπεύει την επιθυμητή κατεύθυνση κίνησης.
	 *
	 * @return Η γωνία κίνησης σε ακτίνια.
	 */
	public double getMovingAngle() {
		// Υπολογίζουμε τη συνολική δύναμη στο τρέχον σημείο που βρίσκεται το ρομπότ.
		Force force = calculateForceAtPoint(_mineRobot);
		return force.getRadianAngle();

	} // end of getMovingAngle

	@Override
	public MovingOrder getMovingInfo() {
		// Λαμβάνουμε την ιδανική γωνία κίνησης με βάση τις δυνάμεις.
		double angle = getMovingAngle();

		// Ελέγχουμε αν η getMovingAngle επέστρεψε μια ειδική τιμή που σηματοδοτεί
		// ότι δεν υπάρχει προτιμώμενη κατεύθυνση (π.χ. αν η συνολική δύναμη είναι μηδέν).
		// Σε αυτή την περίπτωση, δεν εκδίδουμε εντολή κίνησης.
		if (angle == Double.MAX_VALUE) {
			return null;
		}

		// Χρησιμοποιούμε Wall Smoothing για να αποφύγουμε συγκρούσεις με τους τοίχους.
		// Αυτή η τεχνική προσαρμόζει τη γωνία κίνησης ώστε το ρομπότ να "γλιστράει"
		// κατά μήκος των τοίχων αντί να προσπαθεί να κινηθεί μέσα από αυτούς.
		// Η σταθερή επιλογή ORIENTATION_LEFT κάνει την κίνηση κυκλική, που μπορεί να είναι
		// προβλέψιμη αλλά και αποτελεσματική.
		_movingAngle = WallSmoothing.run(_movingArea, wallMargin, _mineRobot, angle, WallSmoothing.ORIENTATION_LEFT);

		// Δημιουργούμε μια νέα εντολή κίνησης.
		// - _movingAngle: Η τελική γωνία μετά το wall smoothing.
		// - Rules.MAX_VELOCITY: Κινούμαστε πάντα με τη μέγιστη ταχύτητα για ευελιξία.
		// - 50: Η απόσταση που θα προσπαθήσει να κινηθεί. Μια μεγαλύτερη τιμή (π.χ. Double.POSITIVE_INFINITY) θα το έκανε να κινείται συνεχώς.
		return new MovingOrder(_movingAngle, Rules.MAX_VELOCITY, 50);
	} // end of getMovingInfo()

	/** δείχνει την διεύθυνση που θα ακολουθήσει το robot */
	private double _movingAngle = 0;

	@Override
	public void onPaint(Graphics2D paint) {
		// Αυτή η μέθοδος είναι για debugging και οπτικοποιεί τις δυνάμεις και την κίνηση.
		super.onPaint(paint);

		// Αποθήκευση αρχικών ρυθμίσεων γραφικών
		java.awt.Stroke originalStroke = paint.getStroke();
		java.awt.Color originalColor = paint.getColor();

		// Υπολογισμός μέγιστης δύναμης για κανονικοποίηση
		double max = Double.MIN_VALUE;
		max = Double.max(max, wallForce.distance());
		max = Double.max(max, lastPointForce.distance());
		max = Double.max(max, enemyForce.distance());

		// Σχεδίαση δυνάμεων με διαφορετικά χρώματα
		wallForce.onPaint(_mineRobot, max, paint);
		lastPointForce.onPaint(_mineRobot, max, paint);
		enemyForce.onPaint(_mineRobot, max, paint);

		// Σχεδίαση κατεύθυνσης κίνησης με έντονη γραμμή
		paint.setStroke(new java.awt.BasicStroke(3));
		paint.setColor(java.awt.Color.GREEN);
		FieldPoint point = _mineRobot.project(MOVING_LINE_LENGTH, _movingAngle);
		paint.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) point.x, (int) point.y);

		// Προσθήκη βέλους στην κατεύθυνση
		drawArrow(paint, _mineRobot.x, _mineRobot.y, point.x, point.y);

		// Σχεδίαση τελευταίας θέσης με ειδικό δείκτη
		// Βεβαιωνόμαστε ότι το lastPositionHolder δεν είναι null πριν το χρησιμοποιήσουμε.
		if (lastPositionHolder != null) {
			paint.setColor(java.awt.Color.ORANGE);
			paint.setStroke(new java.awt.BasicStroke(2));
			FieldPoint lastPos = lastPositionHolder.getLastPositions()[0];
			if (lastPos != null) {
				paint.drawOval((int) lastPos.x - LAST_POS_MARKER_SIZE / 2, (int) lastPos.y - LAST_POS_MARKER_SIZE / 2, LAST_POS_MARKER_SIZE,
						LAST_POS_MARKER_SIZE);
				paint.drawLine((int) lastPos.x - LAST_POS_MARKER_SIZE / 2, (int) lastPos.y - LAST_POS_MARKER_SIZE / 2,
						(int) lastPos.x + LAST_POS_MARKER_SIZE / 2, (int) lastPos.y + LAST_POS_MARKER_SIZE / 2);
				paint.drawLine((int) lastPos.x - LAST_POS_MARKER_SIZE / 2, (int) lastPos.y + LAST_POS_MARKER_SIZE / 2,
						(int) lastPos.x + LAST_POS_MARKER_SIZE / 2, (int) lastPos.y - LAST_POS_MARKER_SIZE / 2);
			}
		}

		// Προσθήκη κύκλου ασφαλείας γύρω από το ρομπότ
		paint.setColor(new java.awt.Color(255, 255, 0, 70)); // Ημιδιάφανο κίτρινο
		paint.fillOval((int) (_mineRobot.x - SAFETY_CIRCLE_RADIUS), (int) (_mineRobot.y - SAFETY_CIRCLE_RADIUS), (int) (SAFETY_CIRCLE_RADIUS * 2), (int) (SAFETY_CIRCLE_RADIUS * 2));
		paint.setColor(java.awt.Color.YELLOW);
		paint.setStroke(new java.awt.BasicStroke(SAFETY_CIRCLE_STROKE_WIDTH, java.awt.BasicStroke.CAP_BUTT, java.awt.BasicStroke.JOIN_BEVEL,
				0, new float[] { 5 }, 0)); // Διακεκομμένη γραμμή
		paint.drawOval((int) (_mineRobot.x - SAFETY_CIRCLE_RADIUS), (int) (_mineRobot.y - SAFETY_CIRCLE_RADIUS), (int) (SAFETY_CIRCLE_RADIUS * 2), (int) (SAFETY_CIRCLE_RADIUS * 2));

		// Επαναφορά αρχικών ρυθμίσεων
		paint.setStroke(originalStroke);
		paint.setColor(originalColor);

		// Σχεδίαση πληροφοριών κειμένου
		paint.setColor(java.awt.Color.WHITE);
		paint.drawString("Antigravity Movement", (int) _mineRobot.x + 20, (int) _mineRobot.y - 20);
		paint.drawString(String.format("Angle: %.2f°", Math.toDegrees(_movingAngle)), (int) _mineRobot.x + 20,
				(int) _mineRobot.y - 5);
	}

	/**
	 * Βοηθητική μέθοδος για τη σχεδίαση ενός βέλους μεταξύ δύο σημείων.
	 * @param g Το αντικείμενο Graphics2D για τη σχεδίαση.
	 * @param x1 Η x-συντεταγμένη του σημείου έναρξης.
	 * @param y1 Η y-συντεταγμένη του σημείου έναρξης.
	 * @param x2 Η x-συντεταγμένη του σημείου τέλους.
	 * @param y2 Η y-συντεταγμένη του σημείου τέλους.
	 */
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
		g.fillPolygon(new int[] { len, len - ARROW_HEAD_SIZE, len - ARROW_HEAD_SIZE, len },
				new int[] { 0, -ARROW_HEAD_SIZE / 2, ARROW_HEAD_SIZE / 2, 0 }, 4);

		g.setTransform(oldTransform);

	}

	@Override
	public void onRoundEnded(RoundEndedEvent event) {
		// Στο τέλος του γύρου, καθαρίζουμε το ιστορικό θέσεων για να είναι έτοιμο για τον επόμενο.
		if (lastPositionHolder != null) {
			lastPositionHolder.refresh(_mineRobot);
		}
	} // end of onRoundEnded(RoundEndedEvent

	public void setLastPositionHolder(LastPositionHolder _lastPositionHolder) {
		lastPositionHolder = _lastPositionHolder;

	} // end of setLastPositionHolder

	@Override
	public void onNewTargetEvent(NewTargetEvent newTargetEvent) {
		keepDistanceFromTarget.onNewTargetEvent(newTargetEvent);

	} // end of onNewTargetEvent

	/**
	 * Υπολογίζει το συνολικό διάνυσμα δύναμης σε ένα δεδομένο σημείο του πεδίου.
	 * Αθροίζει τις απωστικές δυνάμεις από τους τοίχους, τους εχθρούς και τις
	 * προηγούμενες θέσεις του ρομπότ.
	 *
	 * @param point Το σημείο στο οποίο θα υπολογιστεί η δύναμη.
	 * @return Ένα αντικείμενο Force που αντιπροσωπεύει το συνολικό διάνυσμα δύναμης.
	 */
	public Force calculateForceAtPoint(FieldPoint point) {
		// Αρχικοποιούμε ένα μηδενικό διάνυσμα δύναμης.
		Force force = new Force(0, 0, 1);

		// 1. Προσθέτουμε τη δύναμη απομάκρυνσης από τους τοίχους.
		force.add(wallForce.calculateForce(point, _movingArea, Force.SAVE_INFO));

		// 2. Προσθέτουμε τη δύναμη απομάκρυνσης από όλους τους εχθρούς.
		force.add(enemyForce.calculateForce(_enemies, point, Force.SAVE_INFO));

		// 3. Προσθέτουμε τη δύναμη που μας κρατά σε μια επιθυμητή απόσταση από τον τρέχοντα στόχο.
		force.add(keepDistanceFromTarget.calculateForce(point));

		// 4. Προσθέτουμε τη δύναμη απομάκρυνσης από τις τελευταίες μας θέσεις.
		// ΠΡΟΤΑΣΗ ΒΕΛΤΙΩΣΗΣ: Η χρήση 'assert' δεν είναι ασφαλής σε production,
		// καθώς μπορεί να είναι απενεργοποιημένη. Ένας έλεγχος για null είναι πιο στιβαρός.
		// assert lastPositionHolder != null;
		if (lastPositionHolder != null) {
			force.add(lastPointForce.calculateForce(_mineRobot, lastPositionHolder.getLastPositions(), Force.SAVE_INFO));
		}

		return force;

	} // end of calculateForceAtPoint
} // end of class AntigravityMovement
