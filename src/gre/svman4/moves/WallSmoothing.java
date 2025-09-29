/**
 * 24 Δεκ 2020 - 12:51:53 μ.μ.
 */
package gre.svman4.moves;

import java.awt.geom.Rectangle2D;
import gre.svman4.useful.RobotState;

/**
 * Η κλάση {@code WallSmoothing} παρέχει μια στατική μέθοδο-βοηθό για την
 * υλοποίηση της τεχνικής "wall smoothing" (γλίστρημα στον τοίχο).
 * <p>
 * Ο σκοπός είναι να αποτρέψει το robot από το να κολλήσει στους τοίχους,
 * προσαρμόζοντας ομαλά τη γωνία κίνησής του όταν πλησιάζει σε έναν τοίχο, αντί
 * να σταματάει ή να αλλάζει απότομα κατεύθυνση.
 * <p>
 * Η λογική είναι απλή: αν η προβλεπόμενη μελλοντική θέση του robot βρίσκεται
 * εκτός των ορίων του πεδίου μάχης, η γωνία κίνησης τροποποιείται ελαφρώς
 * (αριστερά ή δεξιά) μέχρι να βρεθεί μια ασφαλής γωνία.
 *
 * @author Manos Gerakianakis
 */
public class WallSmoothing {

	/** Σταθερά που ορίζει την περιστροφή προς τα αριστερά. */
	public static final int ORIENTATION_LEFT = -1;
	/** Σταθερά που ορίζει την περιστροφή προς τα δεξιά. */
	public static final int ORIENTATION_RIGHT = 1;

	/**
	 * Πολλαπλασιαστής του περιθωρίου ασφαλείας από τον τοίχο ({@code WALL_MARGIN}).
	 * Καθορίζει πόσο "μακριά" θα κοιτάξει το robot για να προβλέψει μια πιθανή
	 * σύγκρουση. Μια μεγαλύτερη τιμή κάνει το robot να αρχίζει να "γλιστράει"
	 * νωρίτερα.
	 */
	private static final double TIMES_OF_WALL_MARGIN = 3;

	/**
	 * Το βήμα αύξησης (ή μείωσης) της γωνίας σε κάθε επανάληψη, σε ακτίνια.
	 * Μια μικρότερη τιμή οδηγεί σε πιο ομαλή κίνηση κοντά στον τοίχο, αλλά
	 * απαιτεί περισσότερους υπολογισμούς. Μια μεγαλύτερη τιμή είναι ταχύτερη αλλά
	 * μπορεί να προκαλέσει πιο "απότομη" κίνηση.
	 */
	private static final double INCREASE_OF_ANGLE_PER_STEP = 0.05;

	/**
	 * Εφαρμόζει τον αλγόριθμο "wall smoothing". Ελέγχει αν η προβλεπόμενη θέση
	 * του robot σε μια απόσταση {@code TIMES_OF_WALL_MARGIN * WALL_MARGIN} βρίσκεται
	 * εκτός του πεδίου μάχης. Αν ναι, τροποποιεί επαναληπτικά τη γωνία κίνησης
	 * ({@code movingAngle}) προς την κατεύθυνση που ορίζει το {@code orientation},
	 * μέχρι η προβλεπόμενη θέση να είναι εντός των ορίων.
	 *
	 * @param _movingArea   Το ορθογώνιο που ορίζει τα όρια του πεδίου μάχης.
	 * @param WALL_MARGIN   Το περιθώριο ασφαλείας από τον τοίχο. Το robot θα
	 *                      προσπαθήσει να μείνει τουλάχιστον τόσο μακριά.
	 * @param robot         Το αντικείμενο {@code RobotState} που περιέχει την
	 *                      τρέχουσα κατάσταση (θέση, γωνία κ.λπ.) του robot μας.
	 * @param movingAngle   Η αρχική, επιθυμητή γωνία κίνησης.
	 * @param orientation   Η κατεύθυνση περιστροφής για την αποφυγή του τοίχου
	 *                      ({@code ORIENTATION_LEFT} ή {@code ORIENTATION_RIGHT}).
	 * @return Την τελική, ασφαλή γωνία κίνησης μετά την εφαρμογή του "wall
	 *         smoothing".
	 */
	public static double run(Rectangle2D _movingArea, double WALL_MARGIN, RobotState robot, double movingAngle,
			int orientation) {
		assert orientation == ORIENTATION_LEFT || orientation == ORIENTATION_RIGHT;

		// Υπολογίζει τον μέγιστο αριθμό επαναλήψεων ως έναν πλήρη κύκλο (2 * PI)
		// διαιρεμένο με το βήμα της γωνίας. Αυτό λειτουργεί ως ένας μηχανισμός
		// ασφαλείας για την αποφυγή ατέρμονων βρόχων.
		int maxLoop = (int) (2 * Math.PI / INCREASE_OF_ANGLE_PER_STEP);
		// Μετρητής για τις επαναλήψεις του βρόχου.
		int numberOfLoop = 0;

		// Ο βρόχος εκτελείται όσο η προβλεπόμενη μελλοντική θέση είναι εκτός του
		// πεδίου μάχης (_movingArea.contains(...) == false) και δεν έχουμε ξεπεράσει
		// τον μέγιστο αριθμό επιτρεπόμενων επαναλήψεων.
		while (_movingArea.contains(robot.project(TIMES_OF_WALL_MARGIN * WALL_MARGIN, movingAngle)) == false
				&& numberOfLoop++ < maxLoop) {
			// Τροποποιεί τη γωνία κίνησης κατά ένα μικρό βήμα (INCREASE_OF_ANGLE_PER_STEP)
			// προς την καθορισμένη κατεύθυνση (orientation).
			movingAngle += orientation * INCREASE_OF_ANGLE_PER_STEP;
		}
		return movingAngle;
	} // end of run(RobotState,double,int)
} // end of class WallSmoothing
