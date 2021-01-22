/**
 * 24 Δεκ 2020 - 7:41:54 μ.μ.
 * 
 */
package gre.svman4;

import java.io.File;
import java.util.HashMap;
import gre.svman4.useful.ReadAttributesFromFile;
import gre.svman4.useful.WriteAttributesToFile;
import robocode.AdvancedRobot;
import robocode.BattleEndedEvent;

/**
 * @author Manos Gerakianakis
 *
 */
public class LeonidasInfo {

	/**
	 *
	 */
	public static double				ENEMY_ENERGY_TO_RAM											= 0.2;
	/**
	 * Η ενέργεια κάτω απο την οποία το robot μας απαγορεύεται να εξαπολύσει
	 * επίθεση.
	 */
	public static double				ENERGY_LIMIT_TO_PREVENT_SHOOTING				= 5;
	private final static String	FILENAME_FOR_READ												= "info.dat";
	private final static String	FILENAME_FOR_WRITE											= "result.dat";
	public static final double ExtendedMinimumRiskMovenent_EnemyEvaluateFactor = 1;
	public static final double ExtendedMinimumRiskMovement_ClosestCornerEvaluateFactor = 0.4;
	public static final double ExtendedMinimumRiskMovement_lastPositionEvaluateFactor = 0.03;
	/**
	 * Το επιτρεπτό σφάλμα του όπλου για να εκτοξεύσει την σφαίρα. Αν η κατεύθυνση
	 * του όπλου έχει GUN_TURN_REMAINING_THRESHOLD μοίρες απόκλιση σε σχέση με την
	 * κατεύθυνση που θέλουμε να έχει τότε εκτοξεύει την σφαίρα.
	 * <p>
	 * 
	 */
	public static double				GUN_TURN_REMAINING_THRESHOLD						=2;
	/**
	 * Η επίδραση των σημείων απ όπου πέρασε το robot στη κίνηση του.</br>
	 * Η επίδραση είναι δυσανάλογο του τετραγώνου της απόστασης και ανάλογο με τον
	 * τύπο <code>(1) / (Math.pow(LeonidasInfo.LAST_POINT_FORCE_DAMPING_FACTOR,
	 * (index)));</code> (ώπου index η αρχαιότητα του σημείου).
	 */
	public static double				LAST_POINT_FORCE_DAMPING_FACTOR					= 7;
	/**
	 * Η μέγιστη απόσταση, μετά την οποία το robot αλλάζει την προηγούμενη θέση
	 * του.
	 */
	public static int						MAX_DISTANCE_FOR_SAVE_NEW_LAST_POSITION	= 50;
	public static double				MAX_TIME_FOR_SAVE_NEW_LAST_POSITION			= 30;

	/**
	 * Η ελάχιστη γωνία πάνω απο την οποία ελαχιστοποιείται η ταχύτητα του robot
	 * για καλύτερο έλεγχο της κίνησης. (σε μοίρες).
	 */
	public static double				MIN_ANGLE_TO_LOW_SPEED_DEGREES					= 30;

	public static double				MIN_ANGLE_TO_LOW_SPEED									= Math
			.toRadians(MIN_ANGLE_TO_LOW_SPEED_DEGREES);

	/**
	 * Ο λιγότερος αριθμός αντιπάλων που το robot Μας έχει την δυνατότητα να
	 * χρησιμοποιήσει το AreaTargeting Gun.
	 */
	public static int						MINIMUM_ENEMIES_FOR_AREA_TARGETING_GUN	= 9;
	/**
	 * Η ζημία που που προκλήθηκε από επίθεση άλλου robot
	 */
	public static double				RESULT_DAMAGE_FROM_ANOTHER_ROBOT				= 0;
	/**
	 * Η ζημία που έγινε επειδη το robot συγκρούστηκε με άλλο robot
	 */
	public static double				RESULT_DAMAGE_FROM_HIT_TO_ROBOT					= 0;
	/**
	 * Η ζημία που προκλήθηκε στο robot μας επειδή συγκρούστηκε στο τοίχο
	 */
	public static double				RESULT_DAMAGE_FROM_HIT_WALL							= 0;
	/**
	 * Η ζημία που προκλήθηκε στον αντίπαλο απο εμάς.
	 */
	public static double				RESULT_DAMAGE_TO_TARGET									= 0;
	/**
	 * Οι φορές που το robot χτυπήθηκε από αντίπαλο.
	 */
	public static int						RESULT_HIT_FROM_ANOTHER_ROBOT						= 0;
	/**
	 * Οι φορές που το robot μας χτυπήθηκε στο τοίχο.
	 */
	public static int						RESULT_HIT_ON_WALL											= 0;

	/**
	 * Οι φορές που οι επιθέσεις του robot μας προς τον αντίπαλο ήταν
	 * επιτυχημένες.
	 */
	public static int						RESULT_HIT_TO_TARGET										= 0;
	/**
	 * Η ταχύτητα όταν το robot στρίβει.
	 */
	public static double				SPEED_ON_ROBOT_TURN											= 3;

	/**
	 * Η ελάχιστη απόσταση του robot απο το τοίχο.
	 */
	public static double				WALL_MARGIN															= 20;

	public static void endOfBattle(AdvancedRobot robot, BattleEndedEvent event) {
		HashMap<String, Number> info = new HashMap<>();
		int score = event.getResults().getScore();
		int rank = event.getResults().getRank();
		int lastSurvivorBonus = event.getResults().getLastSurvivorBonus();

		info.put("RESULT_DAMAGE_FROM_ANOTHER_ROBOT",
				RESULT_DAMAGE_FROM_ANOTHER_ROBOT);
		info.put("RESULT_HIT_TO_TARGET", RESULT_HIT_TO_TARGET);
		info.put("RESULT_HIT_FROM_ANOTHER_ROBOT", RESULT_HIT_FROM_ANOTHER_ROBOT);
		info.put("RESULT_HIT_ON_WALL", RESULT_HIT_ON_WALL);
		info.put("RESULT_DAMAGE_TO_TARGET", RESULT_DAMAGE_TO_TARGET);
		info.put("RESULT_DAMAGE_FROM_HIT_WALL", RESULT_DAMAGE_FROM_HIT_WALL);
		info.put("RESULT_DAMAGE_FROM_HIT_TO_ROBOT",
				RESULT_DAMAGE_FROM_HIT_TO_ROBOT);
		info.put("TOTAL_SCORE", score);
		info.put("FINAL_RANK", rank);
		info.put("LAST_SURVIROR_BONUS", lastSurvivorBonus);

		File file = robot.getDataFile(FILENAME_FOR_WRITE);
		WriteAttributesToFile.write(info, file);

		for (String key : info.keySet()) {

			Number n = info.get(key);
			System.out.println(key + "-->" + n);
		}
	}

	private static double readDoubleValue(String string, Number initialValue,
																				HashMap<String, String> info) {
		String text = info.get(string);
		try {
			return Double.parseDouble(text.replace(',', '.'));
		} catch (NumberFormatException | NullPointerException exp) {
			return (double) initialValue;
		}
	} // end of readDoubleValue

	protected static void readFromFile(AdvancedRobot robot) {
		HashMap<String, String> info = new HashMap<>();
		boolean ReadingFileSuccess = ReadAttributesFromFile.read(robot, info,
				FILENAME_FOR_READ);
		if (ReadingFileSuccess == false) {
			// Αν δεν έχει γίνει σωστή ανάγνωση από το αρχείο τότε σταματά την
			// ανάκτηση των δεδομένων.
			System.out.println("Error on reading from file");
			return;
		}
		if (info.size() == 0) {
			return;
		}
		double value;

		value = readDoubleValue("GUN_TURN_REMAINING_THRESHOLD",
				GUN_TURN_REMAINING_THRESHOLD, info);
		GUN_TURN_REMAINING_THRESHOLD = value;

		value = readDoubleValue("MINIMUM_ENEMIES_FOR_AREA_TARGETING_GUN",
				MINIMUM_ENEMIES_FOR_AREA_TARGETING_GUN, info);
		MINIMUM_ENEMIES_FOR_AREA_TARGETING_GUN = (int) value;

		value = readDoubleValue("WALL_MARGIN", WALL_MARGIN, info);
		WALL_MARGIN = value;

		value = readDoubleValue("MIN_ANGLE_TO_LOW_SPEED_DEGREES",
				MIN_ANGLE_TO_LOW_SPEED_DEGREES, info);
		MIN_ANGLE_TO_LOW_SPEED_DEGREES = value;

		value = readDoubleValue("SPEED_ON_ROBOT_TURN", SPEED_ON_ROBOT_TURN, info);
		SPEED_ON_ROBOT_TURN = value;

		value = readDoubleValue("ENEMY_ENERGY_TO_RAM", ENEMY_ENERGY_TO_RAM, info);
		ENEMY_ENERGY_TO_RAM = value;

		value = readDoubleValue("ENERGY_LIMIT_TO_PREVENT_SHOOTING",
				ENERGY_LIMIT_TO_PREVENT_SHOOTING, info);
		ENERGY_LIMIT_TO_PREVENT_SHOOTING = value;

		value = readDoubleValue("MAX_TIME_FOR_SAVE_NEW_LAST_POSITION",
				MAX_TIME_FOR_SAVE_NEW_LAST_POSITION, info);
		MAX_TIME_FOR_SAVE_NEW_LAST_POSITION = (long) value;

		value = readDoubleValue("MAX_DISTANCE_FOR_SAVE_NEW_LAST_POSITION",
				MAX_DISTANCE_FOR_SAVE_NEW_LAST_POSITION, info);
		MAX_DISTANCE_FOR_SAVE_NEW_LAST_POSITION = (int) value;

		value = readDoubleValue("LAST_POINT_FORCE_DAMPING_FACTOR",
				LAST_POINT_FORCE_DAMPING_FACTOR, info);
		LAST_POINT_FORCE_DAMPING_FACTOR = value;

	} // end of readFromFile();

}