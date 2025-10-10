/**
 * 24 Δεκ 2020 - 7:41:54 μ.μ.
 *
 */
package gre.svman4.leonidas;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

import gre.svman4.guns.ICalculateBulletPowerInfo;
import gre.svman4.guns.LearningGuns.guessFactorGun.IGuessFactorGunInfo;
import gre.svman4.guns.LearningGuns.situationAnalyzerGun.ISituationAnalyzerInfo;
import gre.svman4.moves.LearningMove.waveSurfer.IWaveSurferInfo;
import gre.svman4.moves.MeleeMove.IAntigravityMovementInfo;
import gre.svman4.moves.MeleeMove.ILastPointForceInfo;
import gre.svman4.moves.segmentMovement.ISegmentedMovementInfo;
import gre.svman4.useful.ISpeedLimitInfo;
import robocode.AdvancedRobot;
import robocode.BattleEndedEvent;

/**
 * Κεντρική κλάση διαμόρφωσης για το ρομπότ Leonidas.
 * 
 * Αυτή η κλάση συγκεντρώνει όλες τις παραμέτρους που απαιτούνται για τη λειτουργία των διαφόρων
 * ενοτήτων του ρομπότ (όπλα, κίνηση, κ.λπ.). Παρέχει προεπιλεγμένες τιμές για κάθε
 * παράμετρο και υλοποιεί τα αντίστοιχα interfaces πληροφοριών.
 * 
 * Επιπλέον, υποστηρίζει τη φόρτωση παραμέτρων από εξωτερικό αρχείο ("info.dat"),
 * το οποίο είναι χρήσιμο για τη βελτιστοποίηση των παραμέτρων μέσω γενετικών αλγορίθμων
 * ή άλλων τεχνικών μηχανικής μάθησης, χωρίς να απαιτείται η εκ νέου μεταγλώττιση του ρομπότ.
 * 
 * @author Manos Gerakianakis
 */
public class LeonidasInfo implements IPositionHolderInfo, IGuessFactorGunInfo, IAntigravityMovementInfo,
		ISpeedLimitInfo, ILastPointForceInfo, ISituationAnalyzerInfo, IWaveSurferInfo, ISegmentedMovementInfo, ICalculateBulletPowerInfo {
	
	// --- Σταθερές Παράμετροι του Ρομπότ ---

	/**
	 * Το όριο ενέργειας του αντιπάλου κάτω από το οποίο το ρομπότ μας μπορεί να
	 * επιχειρήσει εμβολισμό (ramming).
	 */
	private static double ENEMY_ENERGY_TO_RAM = 0.2;
	
	/**
	 * Η ενέργεια κάτω από την οποία το ρομπότ μας απαγορεύεται να πυροβολήσει,
	 * για εξοικονόμηση ενέργειας.
	 */
	private static double ENERGY_LIMIT_TO_PREVENT_SHOOTING = 5;

	/**
	 * Το όνομα του αρχείου από το οποίο φορτώνονται οι παράμετροι κατά τη
	 * βελτιστοποίηση.
	 */
	private final static String FILENAME_FOR_READ = "info.dat";
	
	/**
	 * Ρύθμιση για την ενεργοποίηση ή απενεργοποίηση της φόρτωσης παραμέτρων από
	 * αρχείο. Όταν είναι true, οι παράμετροι διαβάζονται από το "info.dat".
	 * Διορθώθηκε το ορθογραφικό λάθος από "GENNETIC" σε "GENETIC".
	 */
	private static final boolean GENETIC_ALGORITHM_OPTIMIZING = false;

	/**
	 * Το επιτρεπτό σφάλμα του όπλου (σε μοίρες) για να πυροβολήσει. Αν η
	 * γωνία που απομένει για να στρίψει το όπλο είναι μικρότερη από αυτή την τιμή,
	 * τότε πυροβολεί.
	 */
	private static double GUN_TURN_REMAINING_THRESHOLD = 1;
	
	/**
	 * Ο ελάχιστος αριθμός αντιπάλων που απαιτείται για να ενεργοποιηθεί το όπλο
	 * στόχευσης περιοχής (AreaTargeting Gun).
	 */
	public static int MINIMUM_ENEMIES_FOR_AREA_TARGETING_GUN = 9;

	/**
	 * Η ταχύτητα του ρομπότ όταν στρίβει το σώμα του.
	 */
	public static double SPEED_ON_ROBOT_TURN = 3;

	/**
	 * Η ελάχιστη απόσταση που πρέπει να διατηρεί το ρομπότ από τους τοίχους
	 * του πεδίου μάχης για να αποφεύγει τις συγκρούσεις.
	 */
	private static double WALL_MARGIN = 40;

	/**
	 * Μέθοδος που καλείται στο τέλος κάθε μάχης. Μπορεί να χρησιμοποιηθεί για
	 * αποθήκευση δεδομένων ή άλλες ενέργειες.
	 * @param robot Το ρομπότ μας.
	 * @param event Το γεγονός τέλους μάχης.
	 */
	public static void endOfBattle(AdvancedRobot robot, BattleEndedEvent event) {
		// Προς το παρόν δεν χρησιμοποιείται.
	}

	/**
	 * Βοηθητική μέθοδος για την ασφαλή ανάγνωση μιας τιμής double από ένα αντικείμενο Properties.
	 * @param props Το αντικείμενο Properties.
	 * @param value Το όνομα της ιδιότητας.
	 * @param defaultValue Η προεπιλεγμένη τιμή που θα επιστραφεί αν η ιδιότητα δεν βρεθεί.
	 * @return Η τιμή της ιδιότητας ή η προεπιλεγμένη τιμή.
	 */
	@SuppressWarnings("unused")
	private static double getDoubleFromProperty(Properties props, String value, double defaultValue) {
		String strValue = props.getProperty(value, "");
		if (strValue.isEmpty()) {
			return defaultValue;
		}
		System.out.println(value + ":" + strValue);
		return Double.parseDouble(strValue);
	}

	// --- Μεταβλητές Διαμόρφωσης του Ρομπότ ---
	// Αυτές οι μεταβλητές αρχικοποιούνται με τις παραπάνω σταθερές, αλλά μπορούν
	// να αντικατασταθούν από τις τιμές που διαβάζονται από το αρχείο "info.dat".

//	private double leonidasEnemyEnergyToRam = ENEMY_ENERGY_TO_RAM;
//	private double leonidasEnergyLimitToPreventShooting = ENERGY_LIMIT_TO_PREVENT_SHOOTING;
//	private int guessFactorBins = IGuessFactorGunInfo.GUESS_FACTOR_BINS;
//	private int guessFactorDistanceBins = IGuessFactorGunInfo.GUESS_FACTOR_DISTANCE_BINS;
//	private double guessFactorMaxDistance = IGuessFactorGunInfo.GUESS_FACTOR_MAX_DISTANCE;
//	private int guessFactorRollingAveragetCounterLimit = IGuessFactorGunInfo.GUESS_FACTOR_ROLLING_AVERAGE_COUNTER_LIMIT;
//	private int guessFactorVelocityBins = IGuessFactorGunInfo.GUESS_FACTOR_VELOCITY_BINS;
//	private int guessFactorWallDistanceBins = IGuessFactorGunInfo.GUESS_FACTOR_WALL_DISTANCE_BINS;
//	private double guessFactorWallMaxDistance = IGuessFactorGunInfo.GUESS_FACTOR_WALL_MAX_DISTANCE;
//	private double leonidasGunTurnRemainingThreshold = GUN_TURN_REMAINING_THRESHOLD;
//	private double maxDistanceForSaveNewLastPosition = MAX_DISTANCE_FOR_SAVE_NEW_LAST_POSITION;
//	private double maxTimeForSaveNewLastPosition = MAX_TIME_FOR_SAVE_NEW_LAST_POSITION;
//	private double minAngleRadianToLowSpeed = ISpeedLimitInfo.MIN_RADIAN_TO_LOW_SPEED;
//	private int leonidasMinimumEnemiesForAreaTargetingGun = MINIMUM_ENEMIES_FOR_AREA_TARGETING_GUN;
//	private double speedOnRobotTurn = SPEED_ON_ROBOT_TURN;
//	private double leonidasWallMargin = WALL_MARGIN;

	/**
	 * Κατασκευαστής της κλάσης.
	 * Εάν η βελτιστοποίηση μέσω γενετικού αλγορίθμου είναι ενεργοποιημένη,
	 * καλεί τη μέθοδο readFromFile για να φορτώσει τις παραμέτρους.
	 * @param _robot Το αντικείμενο του ρομπότ.
	 */
	public LeonidasInfo(AdvancedRobot _robot) {
		if (GENETIC_ALGORITHM_OPTIMIZING) {
			readFromFile(_robot);
		}
	}

	/**
	 * Διαβάζει τις παραμέτρους διαμόρφωσης από το αρχείο "info.dat".
	 * Αυτό επιτρέπει τη δυναμική αλλαγή της συμπεριφοράς του ρομπότ χωρίς
	 * νέα μεταγλώττιση.
	 * @param robot Το αντικείμενο του ρομπότ, που χρησιμοποιείται για την πρόσβαση στο σύστημα αρχείων.
	 */
	public void readFromFile(AdvancedRobot robot) {
		try {
			java.io.File file = robot.getDataFile(FILENAME_FOR_READ);
			robot.out.println("Reading properties from: " + file.getAbsolutePath());
			if (file.exists()) {
				FileInputStream in = new FileInputStream(file);
				Properties props = new Properties();
				props.load(in);
				in.close();

				// Φόρτωση των τιμών από το αρχείο Properties.
				// Χρησιμοποιείται η helper μέθοδος getDoubleFromProperty για ασφαλή ανάγνωση.
				//leonidasWallMargin = getDoubleFromProperty(props, "WALL_MARGIN", WALL_MARGIN);
				//speedOnRobotTurn = getDoubleFromProperty(props, "SPEED_ON_ROBOT_TURN", SPEED_ON_ROBOT_TURN);
				//maxTimeForSaveNewLastPosition = getDoubleFromProperty(props, "MAX_TIME_FOR_SAVE_NEW_LAST_POSITION",
						//MAX_TIME_FOR_SAVE_NEW_LAST_POSITION);
				//maxDistanceForSaveNewLastPosition = getDoubleFromProperty(props,
					//	"MAX_DISTANCE_FOR_SAVE_NEW_LAST_POSITION", MAX_DISTANCE_FOR_SAVE_NEW_LAST_POSITION);
				
				//leonidasGunTurnRemainingThreshold = getDoubleFromProperty(props, "GUN_TURN_REMAINING_THRESHOLD",
					//	GUN_TURN_REMAINING_THRESHOLD);
				//leonidasEnergyLimitToPreventShooting = getDoubleFromProperty(props, "ENERGY_LIMIT_TO_PREVENT_SHOOTING",
						//ENERGY_LIMIT_TO_PREVENT_SHOOTING);
				//leonidasEnemyEnergyToRam = getDoubleFromProperty(props, "ENEMY_ENERGY_TO_RAM", ENEMY_ENERGY_TO_RAM);
				
				// ΣΗΜΕΙΩΣΗ: Το παρακάτω μπλοκ κώδικα φαίνεται να είναι ένας διπλότυπος του παραπάνω.
				// Θα πρέπει να αφαιρεθεί για να βελτιωθεί η αναγνωσιμότητα και η συντηρησιμότητα του κώδικα.
				/*
				 * <chromosome> <name>MIN_ANGLE_TO_LOW_SPEED_DEGREES</name> <min>0</min>
				 * <max>200</max> <initial>120</initial> </chromosome> <chromosome>
				 * <name></name> <min>0</min> <max>10</max> <initial>7.57</initial>
				 * </chromosome> <chromosome> <name></name> <min>0</min> <max>10</max>
				 * <initial>5</initial> </chromosome> <chromosome>
				 * <name>ENEMY_ENERGY_TO_RAM</name> <min>0</min> <max>10</max>
				 * <initial>1</initial> </chromosome>
				 */
				// leonidasGunTurnRemainingThreshold = getDoubleFromProperty(props, "GUN_TURN_REMAINING_THRESHOLD",
				// 		GUN_TURN_REMAINING_THRESHOLD);
				// leonidasWallMargin = getDoubleFromProperty(props, "WALL_MARGIN", WALL_MARGIN);
				// leonidasEnergyLimitToPreventShooting = getDoubleFromProperty(props, "ENERGY_LIMIT_TO_PREVENT_SHOOTING",
				// 		ENERGY_LIMIT_TO_PREVENT_SHOOTING);
				// maxTimeForSaveNewLastPosition = getDoubleFromProperty(props, "MAX_TIME_FOR_SAVE_NEW_LAST_POSITION",
				// 		MAX_TIME_FOR_SAVE_NEW_LAST_POSITION);
				// speedOnRobotTurn = getDoubleFromProperty(props, "SPEED_ON_ROBOT_TURN", SPEED_ON_ROBOT_TURN);
				// lastPointForceDampingFactor = getDoubleFromProperty(props, "LAST_POINT_FORCE_DAMPING_FACTOR",
				// 		LAST_POINT_FORCE_DAMPING_FACTOR);

			} else {
				robot.out.println("File not found: " + file.getAbsolutePath());
			}
		} catch (IOException e) {
			robot.out.println("Could not read " + FILENAME_FOR_READ + ": " + e.getMessage());
		} catch (NumberFormatException e) {
			robot.out.println("Error parsing number in " + FILENAME_FOR_READ + ": " + e.getMessage());
		}
	}

	// --- Getters για τις παραμέτρους ---
	// Οι παρακάτω μέθοδοι παρέχουν πρόσβαση στις τιμές των παραμέτρων
	// και υλοποιούν τα συμβόλαια των διαφόρων interfaces.

	public double getEnemyEnergyToRam() {
		return ENEMY_ENERGY_TO_RAM;
	}

	public double getEnergyLimitToPreventShooting() {
		return ENERGY_LIMIT_TO_PREVENT_SHOOTING;
	}

	@Override
	public int getGuessFactorBins() {
		return IGuessFactorGunInfo.GUESS_FACTOR_BINS;
	}

	@Override
	public int getGuessFactorDistanceBins() {
		return IGuessFactorGunInfo.GUESS_FACTOR_DISTANCE_BINS;
	}

	@Override
	public int getGuessFactorTurningRatioBins() {
		return IGuessFactorGunInfo.GUESS_FACTOR_TURNING_RATIO_BINS;
	}

	@Override
	public double getGuessFactorMaxDistance() {
		return IGuessFactorGunInfo.GUESS_FACTOR_MAX_DISTANCE;
	}

	@Override
	public int getGuessFactorRollingAverageCounterLimit() {
		return IGuessFactorGunInfo.GUESS_FACTOR_ROLLING_AVERAGE_COUNTER_LIMIT;
	}

	@Override
	public int getGuessFactorVelocityBins() {
		return IGuessFactorGunInfo.GUESS_FACTOR_VELOCITY_BINS;
	}

	@Override
	public int getGuessFactorWallDistanceBins() {
		return IGuessFactorGunInfo.GUESS_FACTOR_WALL_DISTANCE_BINS;
	}

	@Override
	public double getGuessFactorWallMaxDistance() {
		return IGuessFactorGunInfo.GUESS_FACTOR_WALL_MAX_DISTANCE;
	}

	public double getGunTurnRemainingThreshold() {
		return GUN_TURN_REMAINING_THRESHOLD;
	}

	@Override
	public double getMaxDistanceForSaveNewLastPosition() {
		return MAX_DISTANCE_FOR_SAVE_NEW_LAST_POSITION;
	}

	@Override
	public double getMaxTimeForSaveNewLastPosition() {
		return MAX_TIME_FOR_SAVE_NEW_LAST_POSITION;
	}

	@Override
	public double getMinangleToLowSpeed() {
		return MIN_RADIAN_TO_LOW_SPEED;
	}

	public int getMinimumEnemiesForAreaTargetingGun() {
		return MINIMUM_ENEMIES_FOR_AREA_TARGETING_GUN;
	}

	public boolean getOptimizingStatus() {
		return GENETIC_ALGORITHM_OPTIMIZING;
	}

	@Override
	public double getSpeedOnRobotTurn() {
		return SPEED_ON_ROBOT_TURN;
	}

	@Override
	public double getWallMargin() {
		return WALL_MARGIN;
	}

	// --- Υλοποίηση του ISituationAnalyzerInfo ---
	@Override
	public int getHistorySize() {
		return ISituationAnalyzerInfo.historySize;
	}

	@Override
	public double getDistanceWeight() {
		return ISituationAnalyzerInfo.distanceWeight;
	}

	@Override
	public double getVelocityWeight() {
		return ISituationAnalyzerInfo.velocityWeight;
	}

	@Override
	public double getHeadingWeight() {
		return ISituationAnalyzerInfo.headingWeight;
	}

	@Override
	public int getBestSituationSize() {
		return ISituationAnalyzerInfo.bestSituationSize;
	}

	@Override
	public double getDeltaVelocityWeight() {
		return ISituationAnalyzerInfo.deltaVelocityWeight;
	}

	@Override
	public double getDeltaHeadingWeight() {
		return ISituationAnalyzerInfo.deltaHeadingWeight;
	}

	@Override
	public double getClusterTolerance() {
		return ISituationAnalyzerInfo.clusterTolerance;
	}

	// --- Υλοποίηση του IGuessFactorGunInfo (συνέχεια) ---
	@Override
	public double getGuessFactorVirtualAttackWeight() {
		return IGuessFactorGunInfo.GUESS_FACTOR_VIRTUAL_ATTACK_WEIGHT;
	}

	@Override
	public double getGuessFactorRealAttackWeight() {
		return IGuessFactorGunInfo.GUESS_FACTOR_REAL_ATTACK_WEIGHT;
	}

	@Override
	public int getGuessFactorAttackSpeedBins() {
		return IGuessFactorGunInfo.GUESS_FACTOR_ATTACK_VELOCITY_BINS;
	}

	// --- Υλοποίηση του IWaveSurferInfo ---
	@Override
	public double getWaveSurferMaxDistance() {
		return IWaveSurferInfo.MAX_DISTANCE;
	}

	@Override
	public int getWaveSurferDistanceBins() {
		return IWaveSurferInfo.DISTANCE_BINS;
	}

	@Override
	public int getWaveSurferVeloctyBins() {
		return IWaveSurferInfo.VELOCITY_BINS;
	}

	@Override
	public int getWaveSurferBins() {
		return IWaveSurferInfo.BINS;
	}

	@Override
	public int getWaveSurferRollingAverageLimit() {
		return IWaveSurferInfo.ROLLING_AVERAGE_LIMIT;
	}

	@Override
	public double getWaveSurferNoHitAttackReward() {
		return IWaveSurferInfo.NO_HIT_ATTACK_REWARD;
	}

	@Override
	public double getWaveSurferHitAttackReward() {
		return IWaveSurferInfo.HIT_ATTACK_REWARD;
	}

	@Override
	public int getNumberOfExtraCoupleAngleForPrediction() {
		return IWaveSurferInfo.NUMBER_OF_EXTRA_ANGLE_FOR_PREDICTION;
	}

	// --- Υλοποίηση του ISegmentedMovementInfo ---
	@Override
	public int getStrategicPointDistance() {
		return ISegmentedMovementInfo.STRATEGIC_POINT_PREFERRED_DISTANCE;
	}

	@Override
	public double getMinDistanceFromTargetPointToChangePoint() {
		return ISegmentedMovementInfo.MΙΝ_DISTANCE_FROM_TARGET_POINT_TO_CHANGE_POINT;
	}

	@Override
	public double getAntigravityWallForceMultiplier() {
		
		return IAntigravityMovementInfo.WALL_FORCE_MULTIPLIER;
	}

	@Override
	public double getAntigravityEnemyForceMultiplier() {
		return IAntigravityMovementInfo.ENEMY_FORCE_MULTIPLIER;
	}
	@Override
	public double getLastPointForceDampingFactor() {
		return ILastPointForceInfo.LAST_POINT_FORCE_DAMPING_FACTOR;
	}

	@Override
	public double getKeepDistanceFromTargetMultiplier() {
		return IAntigravityMovementInfo.KEEP_DISTANCE_MULTIPLIER;
	}

	@Override
	public double getPreferredDistanceFromTarget() {
		return IAntigravityMovementInfo.PREFERRED_DISTANCE_FROM_TARGET;
	}

	@Override
	public long getStrategicPlaceTurnRate() {
		return ISegmentedMovementInfo.STRATEGIC_PLACE_TURN_RATE;
	}

	@Override
	public double getDistanceDangerFactor() {
		return IWaveSurferInfo.DISTANCE_DANGER_FACTOR;
	}

	@Override
	public double getFanWidth() {
		return IWaveSurferInfo.FAN_WIDTH;
	}

	@Override
	public int getPreferredDistance() {
		return ICalculateBulletPowerInfo.DISTANCE_PARAMETER_FOR_BULLET_POWER;
	}

	@Override
	public long getGuessFactorMaxMovingTime() {
		return GUESS_FACTOR_MOVING_TIME_MAX_VALUE;
	}

	@Override
	public int getGuessFactorMovingTimeBins() {
		return IGuessFactorGunInfo.GUESS_FACTOR_MOVING_TIME_BINS;
	}

} // end of leonidasInfo
