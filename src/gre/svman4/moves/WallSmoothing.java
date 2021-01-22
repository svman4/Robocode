/**
 * 24 Δεκ 2020 - 12:51:53 μ.μ.
 * 
 */
package gre.svman4.moves;

import java.awt.geom.Rectangle2D;
import gre.svman4.useful.RobotState;

/**
 * @author Manos Gerakianakis
 *
 */
public class WallSmoothing {
	public static final int			ORIENTATION_LEFT						= -1;
	public static final int			ORIENTATION_RIGHT						= 1;
	/**
	 * το πολλαπλάσιο της απόστασης του robot από τον τοίχο που πρέπει να αρχίσει
	 * το smoothing
	 */
	private static final double	TIMES_OF_WALL_MARGIN				= 3;
	/**
	 * Η ακρίβεια αύξησης(ή μείωσης) της γωνίας. Αυξάνοντας το χάνουμε σε
	 * λεπτομέρεια κίνησης αλλά η λύση έρχεται γρηγορότερα.
	 */
	private static final double	INCREASE_OF_ANGLE_PER_STEP	= 0.05;

	public static double run(	Rectangle2D _movingArea, double WALL_MARGIN,
														RobotState robot, double movingAngle,
														int orientation) {
		assert orientation == ORIENTATION_LEFT || orientation == ORIENTATION_RIGHT;
		// Το numberOfLoop προστίθεται για να σταματάει η επανάληψη μετά από
		// LOOPING_MAX_TIMES
		/**
		 * Μέχρι πόσες φορές επιτρέπεται να ελέγξει για καλύτερη γωνία κίνησης πριν
		 * εγκαταλείψει την επανάληψη.
		 */
		int maxLoop = (int) (2 * Math.PI / INCREASE_OF_ANGLE_PER_STEP);
		int numberOfLoop = 0;
		while (_movingArea.contains(
				robot.project(TIMES_OF_WALL_MARGIN * WALL_MARGIN, movingAngle)) == false
				&& numberOfLoop++ < maxLoop) {
			movingAngle += orientation * INCREASE_OF_ANGLE_PER_STEP;
		}
		return movingAngle;
	} // end of run(RobotState,double,int)
} // end of class WallSmoothing
