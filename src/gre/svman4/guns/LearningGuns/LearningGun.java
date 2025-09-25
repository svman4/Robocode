
package gre.svman4.guns.LearningGuns;

import java.awt.Color;
import java.awt.Graphics2D;

import gre.svman4.INewLearningAttackFoundListener;
import gre.svman4.guns.Gun;
import gre.svman4.guns.INewTargetListener;
import gre.svman4.guns.NewTargetEvent;
import gre.svman4.useful.IBattleStatusListener;
import gre.svman4.useful.RobotState;
import robocode.RoundEndedEvent;

/**
 * Αφηρημένη κλάση για όλα τα όπλα που μπορούν να προσαρμοστούν δυναμικά
 * στη συμπεριφορά του αντιπάλου. Διαχειρίζεται την κατάσταση του τρέχοντος στόχου.
 *
 * @author Manos Gerakianakis
 * @date 21/12/2016
 */
public abstract class LearningGun extends Gun implements INewTargetListener, INewLearningAttackFoundListener,IBattleStatusListener {
	// Σταθερές για τη σχεδίαση του δείκτη στόχου
	private static final int TARGET_INDICATOR_RADIUS = 9;
	private static final int TARGET_INDICATOR_DIAMETER = TARGET_INDICATOR_RADIUS * 2;
	private static final Color TARGET_INDICATOR_COLOR = Color.RED;

	/**
	 * Η τρέχουσα κατάσταση (state) του αντιπάλου που στοχεύουμε.
	 * Ενημερώνεται μέσω της onNewTargetEvent.
	 */
	protected RobotState target;

	public LearningGun(RobotState mineRobot) {
		super(mineRobot);
	}
	public void onRoundEnded(RoundEndedEvent event){};
	@Override
	public void onNewTargetEvent(NewTargetEvent newTargetEvent) {
		this.target = newTargetEvent.getTarget();
	}

	/**
	 * Σχεδιάζει έναν οπτικό δείκτη (κόκκινο κύκλο) στη θέση του τρέχοντος στόχου.
	 * @param g Το αντικείμενο Graphics2D για τη σχεδίαση.
	 */
	@Override
	public void onPaint(Graphics2D g) {
		// Σχεδίασε μόνο αν υπάρχει έγκυρος στόχος για αποφυγή NullPointerException.
		if (target != null) {
			g.setColor(TARGET_INDICATOR_COLOR);
			int x = (int) target.x - TARGET_INDICATOR_RADIUS;
			int y = (int) target.y - TARGET_INDICATOR_RADIUS;
			g.fillOval(x, y, TARGET_INDICATOR_DIAMETER, TARGET_INDICATOR_DIAMETER);
		}
	}

	// Η μέθοδος του INewLearningAttackFoundListener αναμένεται να υλοποιηθεί
	// από τις συγκεκριμένες υποκλάσεις (concrete subclasses).

} // end of class LearningGun
