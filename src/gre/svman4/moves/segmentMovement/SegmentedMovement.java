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
import gre.svman4.useful.RobotState;
import robocode.StatusEvent;

public class SegmentedMovement extends Move implements OnHitByBulletListener {

	private final WaveSurfer surfer;
	private final AntigravityMovement antigravity;
	/**
	 * Το στρατηγικό σημείο που θέλει να φτάσει το robot μας.
	 */
	private FieldPoint targetPoint;
	private ISegmentedMovementInfo props;
	private double paintAngle;

	public SegmentedMovement(ISegmentedMovementInfo info, RobotState mineRobot, WaveSurfer surfer,
			AntigravityMovement antigravity) {
		super(mineRobot);
		props = info;
		this.surfer = surfer;
		this.antigravity = antigravity;
		targetPoint = (FieldPoint) mineRobot;
	}

	@Override
	public String getName() {
		return "Segmented Move - " + surfer.getName();
	} // end of getName()

	@Override
	public MovingOrder getMovingInfo() {
		// Αλλαγή σημείου στόχου αν χρειάζεται
		if (needToChangeStrategicPoint == true) {
			selectNewStrategicPoint();
			needToChangeStrategicPoint = false;
		}

		MovingOrder movingInfo = surfer.getMovingInfo();
		paintAngle = movingInfo.movingAngle;
		return movingInfo;
	} // end of getMovingInfo

	private final ArrayList<StrategicPointWithScore> paintStrategicPoints = new ArrayList<>();
	private boolean needToChangeStrategicPoint = true;

	private void selectNewStrategicPoint() {
		FieldPoint bestPoint = null;
		paintStrategicPoints.clear();
		double bestPointScore = Double.POSITIVE_INFINITY;
		final int GRID_STEP = 100;
		for (int x = (int) (_movingArea.getMinX() + GRID_STEP / 2); x < _movingArea.getMaxX(); x += GRID_STEP) {
			for (int y = (int) (_movingArea.getMinY() + GRID_STEP / 2); y < _movingArea.getMaxY(); y += GRID_STEP) {
				FieldPoint point = new FieldPoint(x, y);

				double[] score = antigravity.calculateForceAtPoint(point);

				double currentScore = Math.sqrt((Math.pow(score[0], 2) + Math.pow(score[1], 2)));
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

	class StrategicPointWithScore {
		FieldPoint point;
		double score;
	} // end of embedded class

	@Override
	public void onPaint(Graphics2D paint) {
		
		// paint waveSurfer
		surfer.onPaint(paint);
		 //antigravity.onPaint(paint);

		// σχεδιάζει τη γωνία κίνησης του robot.
		FieldPoint tempPoint = _mineRobot.project(30, paintAngle);
		paint.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) tempPoint.x, (int) tempPoint.y);

		paintStrategicPoints(paint);

	}// end of onPaint

	public void paintStrategicPoints(Graphics2D paint) {
		// σχεδιάζει το σημείο που έχει επιλεγεί σαν στρατηγικός στόχος.
		paint.setColor(Color.BLUE);
		paint.fillOval((int) targetPoint.x - 5, (int) targetPoint.y, 10, 10);
		if (targetPoint != null) {
			paint.setColor(Color.CYAN);
			paint.drawOval((int) targetPoint.x - 10, (int) targetPoint.y - 10, 20, 20);
			paint.setColor(Color.BLUE);
			paint.fillOval((int) targetPoint.x - 5, (int) targetPoint.y - 5, 10, 10);
		}

		// Σχεδίαση όλων των υποψήφιων στρατηγικών σημείων (heatmap)
		if (!paintStrategicPoints.isEmpty()) {
			// Βρες το min και max score για να κανονικοποιήσεις τα χρώματα
			double minScore = Double.POSITIVE_INFINITY;
			double maxScore = Double.NEGATIVE_INFINITY;
			for (StrategicPointWithScore sps : paintStrategicPoints) {
				if (sps.score < minScore)
					minScore = sps.score;
				if (sps.score > maxScore)
					maxScore = sps.score;
			}

			double scoreRange = maxScore - minScore;
			if (scoreRange < 1e-9)
				scoreRange = 1.0; // Αποφυγή διαίρεσης με το μηδέν

			for (StrategicPointWithScore sps : paintStrategicPoints) {
				// Κανονικοποίηση του σκορ στο [0, 1]
				float normalizedScore = (float) ((sps.score - minScore) / scoreRange);
				// Δημιουργία χρώματος: 0=κόκκινο (κακό), 0.33=πράσινο (καλό)
				// Χρησιμοποιούμε (1 - normalizedScore) για να αντιστρέψουμε την κλίμακα
				float hue = 0.33f * (1 - normalizedScore);
				paint.setColor(Color.getHSBColor(hue, 1.0f, 1.0f));
				paint.fillRect((int) sps.point.x - 2, (int) sps.point.y - 2, 4, 4);
			}
		}

	} // end of paintStrategicPoints

	@Override
	public void onHitByBullet() {
		surfer.onHitByBullet();
		needToChangeStrategicPoint = true;
	} // end of onHitByBullet()

	@Override
	public void onBulletHitBullet(FieldPoint hitBulletLocation) {
		surfer.onBulletHitBullet(hitBulletLocation);

	}

	@Override
	public void onNewTurnEvent(StatusEvent event) {
		super.onNewTurnEvent(event);
		if (event.getTime() % props.getStrategicPlaceTurnRate() == 0) {
			needToChangeStrategicPoint = true;
		}
	} // end of onNewTurnEvent

} // end of class
