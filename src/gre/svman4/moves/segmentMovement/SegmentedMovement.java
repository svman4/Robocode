package gre.svman4.moves.segmentMovement;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;

import gre.svman4.leonidas.OnHitByBulletListener;
import gre.svman4.moves.Move;
import gre.svman4.moves.MovingOrder;
import gre.svman4.moves.LearningMove.waveSurfer.WaveSurfer;
import gre.svman4.moves.MeleeMove.AntigravityMovement;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.Force;
import gre.svman4.useful.RobotState;
import robocode.StatusEvent;

/**
 * Υλοποιεί μια υβριδική, "τμηματοποιημένη" στρατηγική κίνησης.
 * <p>
 * Η στρατηγική αυτή συνδυάζει δύο τεχνικές για να επιτύχει τόσο τακτική
 * επιβίωση όσο και στρατηγική τοποθέτηση στο πεδίο της μάχης:
 * <ol>
 *   <li><b>Στρατηγική Τοποθέτηση (Anti-Gravity)</b>: Σε τακτά χρονικά διαστήματα
 *       ή ως αντίδραση σε γεγονότα (π.χ. όταν δέχεται σφαίρα), σαρώνει ολόκληρο
 *       το πεδίο μάχης σε ένα πλέγμα. Χρησιμοποιώντας μια λογική "Anti-Gravity",
 *       υπολογίζει το πιο "ασφαλές" σημείο (αυτό με τη μικρότερη απωστική δύναμη
 *       από τους εχθρούς) και το ορίζει ως μακροπρόθεσμο στόχο ({@code targetPoint}).</li>
 *   <li><b>Τακτική Αποφυγή (Wave Surfing)</b>: Η ευθύνη για την κίνηση από γύρο
 *       σε γύρο ανατίθεται πλήρως σε έναν αλγόριθμο {@link WaveSurfer}. Ο WaveSurfer
 *       προσπαθεί να αποφύγει τις εχθρικές σφαίρες, αλλά ταυτόχρονα "επηρεάζεται"
 *       από το στρατηγικό {@code targetPoint}, κατευθύνοντας τις κινήσεις αποφυγής
 *       του προς αυτόν τον στόχο.</li>
 * </ol>
 *
 * @author svman4
 * @version 1.1
 * @since 2024-05-20 (Δημιουργία)
 * @since 2025-10-05 (Τροποποίηση: Προσθήκη δυναμικής επιλογής σημείου και σχολίων)
 */
public class SegmentedMovement extends Move implements OnHitByBulletListener {

	/** Ο μηχανισμός Wave Surfer για την τακτική αποφυγή σφαιρών. */
	private final WaveSurfer surfer;
	/** Ο μηχανισμός Anti-Gravity για τον υπολογισμό των απωστικών δυνάμεων. */
	private final AntigravityMovement antigravity;
	/** Το στρατηγικό σημείο-στόχος στο πεδίο μάχης. */
	private FieldPoint targetPoint;
	/** Αντικείμενο που παρέχει παραμέτρους διαμόρφωσης για την κίνηση. */
	private final ISegmentedMovementInfo props;
	/** Η γωνία κίνησης του τελευταίου γύρου, για σκοπούς οπτικοποίησης (painting). */
	private double paintAngle;

	public SegmentedMovement(ISegmentedMovementInfo info, RobotState mineRobot, WaveSurfer surfer,
			AntigravityMovement antigravity) {
		super(mineRobot);
		this.props = info;
		this.surfer = surfer;
		this.antigravity = antigravity;
		this.targetPoint = new FieldPoint(mineRobot.x, mineRobot.y);
	}

	@Override
	public String getName() {
		return "Segmented Move - " + surfer.getName();
	} // end of getName()

	/**
	 * Κύρια μέθοδος λήψης απόφασης κίνησης.
	 * <p>
	 * Ελέγχει αν πρέπει να υπολογιστεί νέο στρατηγικό σημείο και, στη συνέχεια,
	 * αναθέτει στον {@link #surfer} την τελική απόφαση για την κίνηση του γύρου.
	 *
	 * @return Το {@link MovingOrder} που καθορίζει την κίνηση του ρομπότ.
	 */
	@Override
	public MovingOrder getMovingInfo() {
		if (needToChangeStrategicPoint == true) {
			selectNewStrategicPoint();
			needToChangeStrategicPoint = false;
		}

		MovingOrder movingInfo = surfer.getMovingInfo();
		paintAngle = movingInfo.movingAngle;
		return movingInfo;
	} // end of getMovingInfo

	/** Λίστα που αποθηκεύει τα υποψήφια στρατηγικά σημεία και το σκορ τους για οπτικοποίηση. */
	private final ArrayList<StrategicPointWithScore> paintStrategicPoints = new ArrayList<>();
	/** Flag που υποδεικνύει αν πρέπει να γίνει επανυπολογισμός του στρατηγικού σημείου. */
	private boolean needToChangeStrategicPoint = true;

	/**
	 * Σαρώνει το πεδίο μάχης για να βρει το βέλτιστο στρατηγικό σημείο.
	 * <p>
	 * Χωρίζει το πεδίο σε ένα πλέγμα (grid) και για κάθε σημείο του πλέγματος:
	 * <ol>
	 *   <li>Υπολογίζει τη συνολική απωστική "δύναμη" από όλους τους εχθρούς χρησιμοποιώντας τον αλγόριθμο Anti-Gravity.</li>
	 *   <li>Επιλέγει το σημείο με τη <b>μικρότερη</b> συνολική δύναμη ως το πιο ασφαλές.</li>
	 * </ol>
	 * Το σημείο αυτό ορίζεται ως το νέο {@link #targetPoint} και ενημερώνεται ο {@link #surfer}.
	 */
	private void selectNewStrategicPoint() {
		FieldPoint bestPoint = null;
		paintStrategicPoints.clear();
		double bestPointScore = Double.POSITIVE_INFINITY;

		final int GRID_STEP = 100;
		for (int x = (int) (_movingArea.getMinX() + GRID_STEP / 2); x < _movingArea.getMaxX(); x += GRID_STEP) {
			for (int y = (int) (_movingArea.getMinY() + GRID_STEP / 2); y < _movingArea.getMaxY(); y += GRID_STEP) {
				FieldPoint point = new FieldPoint(x, y);

				// Υπολογισμός της δύναμης anti-gravity στο συγκεκριμένο σημείο.
				Force force = antigravity.calculateForceAtPoint(point);

				// Το σκορ είναι το μέτρο του διανύσματος της δύναμης.
				double currentScore = force.distance();
				StrategicPointWithScore paintScore = new StrategicPointWithScore();
				paintScore.point = point;
				paintScore.score = currentScore;
				paintStrategicPoints.add(paintScore);
				if (currentScore < bestPointScore) {
					bestPointScore = currentScore;
					bestPoint = point;
				}
			}
		}
		targetPoint = bestPoint;
		surfer.setPreferredPoint(targetPoint);		
	} // end of selectNewStrategicPoint()

	/**
	 * Εσωτερική κλάση-δομή για την αποθήκευση ενός σημείου και του σκορ του,
	 * για χρήση στην οπτικοποίηση (painting).
	 */
	class StrategicPointWithScore {
		FieldPoint point;
		double score;
	} // end of embedded class

	/**
	 * Διαχειρίζεται την οπτικοποίηση (painting) των πληροφοριών εντοπισμού σφαλμάτων.
	 * Καλεί τις αντίστοιχες μεθόδους onPaint των υπο-компоненτων.
	 * @param paint Το αντικείμενο Graphics2D για τη σχεδίαση.
	 */
	@Override
	public void onPaint(Graphics2D paint) {
		surfer.onPaint(paint);

		// Σχεδιάζει μια γραμμή που δείχνει την τρέχουσα κατεύθυνση κίνησης.
		FieldPoint tempPoint = _mineRobot.project(30, paintAngle);
		paint.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) tempPoint.x, (int) tempPoint.y);

		paintStrategicPoints(paint);
	}// end of onPaint

	/** Σχεδιάζει το heatmap των στρατηγικών σημείων και τον επιλεγμένο στόχο. */
	public void paintStrategicPoints(Graphics2D paint) {
		if (targetPoint != null) {
			paint.setColor(Color.CYAN);
			paint.drawOval((int) (targetPoint.x - 7), (int) (targetPoint.y - 7),14,14);
			paint.setColor(Color.BLUE);
			paint.fillOval((int) targetPoint.x - 5, (int) targetPoint.y - 5, 10, 10);
		}

//		// Σχεδίαση του heatmap των υποψήφιων στρατηγικών σημείων.
//		if (!paintStrategicPoints.isEmpty()) {
//			// Εύρεση min/max score για κανονικοποίηση των χρωμάτων (πράσινο=ασφαλές, κόκκινο=επικίνδυνο).
//			double minScore = Double.POSITIVE_INFINITY;
//			double maxScore = Double.NEGATIVE_INFINITY;
//			for (StrategicPointWithScore sps : paintStrategicPoints) {
//				if (sps.score < minScore)
//					minScore = sps.score;
//				if (sps.score > maxScore)
//					maxScore = sps.score;
//			}
//
//			double scoreRange = maxScore - minScore;
//			if (scoreRange < 1e-9)
//				scoreRange = 1.0; // Αποφυγή διαίρεσης με το μηδέν
//
//			for (StrategicPointWithScore sps : paintStrategicPoints) {
//				// Κανονικοποίηση του σκορ στο [0, 1] και μετατροπή σε χρώμα (Hue).
//				float normalizedScore = (float) ((sps.score - minScore) / scoreRange);
//				// 0.33f είναι πράσινο, 0.0f είναι κόκκινο. Αντιστρέφουμε για να αντιστοιχεί το χαμηλό σκορ στο πράσινο.
//				float hue = 0.33f * (1 - normalizedScore);
//				paint.setColor(Color.getHSBColor(hue, 1.0f, 1.0f));
//				paint.fillRect((int) sps.point.x - 2, (int) sps.point.y - 2, 4, 4);
//			}
//		}

	} // end of paintStrategicPoints

	/**
	 * Καλείται όταν το ρομπότ χτυπηθεί από εχθρική σφαίρα.
	 * <p>
	 * Ενημερώνει τον WaveSurfer και θέτει το flag {@link #needToChangeStrategicPoint}
	 * σε true, ώστε να βρεθεί άμεσα ένα νέο, ασφαλέστερο στρατηγικό σημείο.
	 */
	@Override
	public void onHitByBullet() {
		surfer.onHitByBullet();
		needToChangeStrategicPoint = true;
	} // end of onHitByBullet()

	/**
	 * Καλείται όταν μια σφαίρα του ρομπότ μας συγκρουστεί με εχθρική σφαίρα.
	 * @param hitBulletLocation Το σημείο της σύγκρουσης.
	 */
	@Override
	public void onBulletHitBullet(FieldPoint hitBulletLocation) {
		surfer.onBulletHitBullet(hitBulletLocation);
	}

	/**
	 * Καλείται σε κάθε νέο γύρο της μάχης.
	 * <p>
	 * Χρησιμοποιείται για να ενεργοποιεί περιοδικά τον επανυπολογισμό του στρατηγικού σημείου.
	 * @param event Το StatusEvent του τρέχοντος γύρου.
	 */
	@Override
	public void onNewTurnEvent(StatusEvent event) {
		super.onNewTurnEvent(event);
		if (event.getTime() % props.getStrategicPlaceTurnRate() == 0) {
			needToChangeStrategicPoint = true;
		}
		if (_mineRobot.distance(targetPoint)<=props.getStrategicPointDistance()) {
			needToChangeStrategicPoint=true;
		}
	} // end of onNewTurnEvent

} // end of class
