/**
 * 24 Δεκ 2020 - 7:41:54 μ.μ.
 * 
 */
package gre.svman4;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

import gre.svman4.guns.LearningGuns.guessFactorGun.IGuessFactorGunInfo;
import gre.svman4.moves.MeleeMove.IAntigravityMovementInfo;
import gre.svman4.moves.MeleeMove.ILastPointForceInfo;
import gre.svman4.useful.ISpeedLimitInfo;
import robocode.AdvancedRobot;
import robocode.BattleEndedEvent;

/**
 * @author Manos Gerakianakis
 *
 */
public class LeonidasInfo implements IPositionHolderInfo, IGuessFactorGunInfo, IAntigravityMovementInfo, ISpeedLimitInfo,ILastPointForceInfo {
	private static final boolean GENNETIC_ALGORITHM_OPTIMIZING = false;
	private static double ENEMY_ENERGY_TO_RAM = 0.2;

	/**
	 * Το επιτρεπτό σφάλμα του όπλου για να εκτοξεύσει την σφαίρα. Αν η κατεύθυνση
	 * του όπλου έχει GUN_TURN_REMAINING_THRESHOLD μοίρες απόκλιση σε σχέση με την
	 * κατεύθυνση που θέλουμε να έχει τότε εκτοξεύει την σφαίρα.
	 * <p>
	 * 
	 */
	private static double GUN_TURN_REMAINING_THRESHOLD = 2;
	/**
	 * Ο λιγότερος αριθμός αντιπάλων που το robot Μας έχει την δυνατότητα να
	 * χρησιμοποιήσει το AreaTargeting Gun.
	 */
	public static int MINIMUM_ENEMIES_FOR_AREA_TARGETING_GUN = 9;

	/**
	 * Η ελάχιστη απόσταση του robot απο το τοίχο.
	 */
	private static double WALL_MARGIN = 20;
	/**
	 * Η ενέργεια κάτω απο την οποία το robot μας απαγορεύεται να εξαπολύσει
	 * επίθεση.
	 */
	private static double ENERGY_LIMIT_TO_PREVENT_SHOOTING = 5;

	public double getEnemyEnergyToRam() {
		return enemyEnergyToRam;
	}

	private double enemyEnergyToRam = ENEMY_ENERGY_TO_RAM;

	public int getMinimumEnemiesForAreaTargetingGun() {
		return minimumEnemiesForAreaTargetingGun;
	}

	private int minimumEnemiesForAreaTargetingGun = MINIMUM_ENEMIES_FOR_AREA_TARGETING_GUN;

	public boolean getOptimizingStatus() {
		return GENNETIC_ALGORITHM_OPTIMIZING;
	}

	public double getEnergyLimitToPreventShooting() {
		return energyLimitToPreventShooting;
	}

	public double getWallMargin() {
		return wallMargin;
	}

	private double wallMargin = WALL_MARGIN;

	private double energyLimitToPreventShooting = ENERGY_LIMIT_TO_PREVENT_SHOOTING;

	private final static String FILENAME_FOR_READ = "info.dat";

	// Αλλαγή από info.dat σε Chromosome.properties
	// public static final double ExtendedMinimumRiskMovenent_EnemyEvaluateFactor =
	// 1;
	// public static final double
	// ExtendedMinimumRiskMovement_ClosestCornerEvaluateFactor = 0.4;
	// public static final double
	// ExtendedMinimumRiskMovement_lastPositionEvaluateFactor = 0.03;

	@SuppressWarnings("unused")
	public LeonidasInfo(AdvancedRobot _robot) {
		if (GENNETIC_ALGORITHM_OPTIMIZING == true) {
			readFromFile(_robot);

		}
	} // end of constructor


	/**
	 * Η ταχύτητα όταν το robot στρίβει.
	 */
	public static double SPEED_ON_ROBOT_TURN = 3;
	private double speedOnRobotTurn = SPEED_ON_ROBOT_TURN;

	public double getSpeedOnRobotTurn() {
		return speedOnRobotTurn;
	}

	public static void endOfBattle(AdvancedRobot robot, BattleEndedEvent event) {

	}

	public void readFromFile(AdvancedRobot robot) {

		try {
			java.io.File file = robot.getDataFile(FILENAME_FOR_READ);
			System.out.println(file.getAbsolutePath());
			if (file.exists()) {
				FileInputStream in = new FileInputStream(file);
				Properties props = new Properties();
				props.load(in);
				in.close();

				// Διάβασε τις τιμές από το Properties και χρησιμοποίησε τις default αν λείπουν
				gunTurnRemainingThreshold = getDoubleFromProperty(props, "GUN_TURN_REMAINING_THRESHOLD",
						GUN_TURN_REMAINING_THRESHOLD);

				wallMargin = getDoubleFromProperty(props, "WALL_MARGIN", WALL_MARGIN);
				energyLimitToPreventShooting = getDoubleFromProperty(props, "ENERGY_LIMIT_TO_PREVENT_SHOOTING",
						ENERGY_LIMIT_TO_PREVENT_SHOOTING);
				maxTimeForSaveNewLastPosition = getDoubleFromProperty(props, "MAX_TIME_FOR_SAVE_NEW_LAST_POSITION",
						MAX_TIME_FOR_SAVE_NEW_LAST_POSITION);

				speedOnRobotTurn = getDoubleFromProperty(props, "SPEED_ON_ROBOT_TURN", SPEED_ON_ROBOT_TURN);

				lastPointForceDampingFactor = getDoubleFromProperty(props, "LAST_POINT_FORCE_DAMPING_FACTOR",
						LAST_POINT_FORCE_DAMPING_FACTOR);

			} else {
				robot.out.println("File not found: " + file.getAbsolutePath());
			}
		} catch (IOException e) {
			robot.out.println("Could not read " + FILENAME_FOR_READ + ": " + e.getMessage());
		} catch (NumberFormatException e) {
			robot.out.println("Error parsing number in " + FILENAME_FOR_READ + ": " + e.getMessage());
		}
	} // end of readFromFile();

	private static double getDoubleFromProperty(Properties props, String value, double defaultValue) {
		String strValue = props.getProperty(value, "");
		if (strValue == "") {
			return defaultValue;
		}
		System.out.println(value + ":" + strValue);
		return Double.parseDouble(strValue);
	}

	private double gunTurnRemainingThreshold = GUN_TURN_REMAINING_THRESHOLD;

	public double getGunTurnRemainingThreshold() {

		return gunTurnRemainingThreshold;
	}

	private double maxDistanceForSaveNewLastPosition = MAX_DISTANCE_FOR_SAVE_NEW_LAST_POSITION;

	@Override
	public double getMaxDistanceForSaveNewLastPosition() {
		return maxDistanceForSaveNewLastPosition;
	}

	private double maxTimeForSaveNewLastPosition = MAX_TIME_FOR_SAVE_NEW_LAST_POSITION;

	@Override
	public double getMaxTimeForSaveNewLastPosition() {
		return maxTimeForSaveNewLastPosition;
	}

	private int guessFactorRollingAveragetCounterLimit = GUESS_FACTOR_ROLLING_AVERAGE_COUNTER_LIMIT;

	@Override
	public int getGuessFactorRollingAverageCounterLimit() {
		//
		return guessFactorRollingAveragetCounterLimit;
	}

	private int guessFactorBins = GUESS_FACTOR_BINS;

	@Override
	public int getGuessFactorBins() {
		return guessFactorBins;
	}

	private int guessFactorDistanceBins = GUESS_FACTOR_DISTANCE_BINS;

	@Override
	public int getGuessFactorDistanceBins() {
		return guessFactorDistanceBins;
	}

	private int guessFactorWallDistanceBins = GUESS_FACTOR_WALL_DISTANCE_BINS;

	@Override
	public int getGuessFactorWallDistanceBins() {
		return guessFactorWallDistanceBins;
	}

	private int guessFactorVelocityBins = GUESS_FACTOR_VELOCITY_BINS;

	@Override
	public int getGuessFactorVelocityBins() {
		return guessFactorVelocityBins;
	}

	private int guessFactorLateralVelocityBins = GUESS_FACTOR_LATERAL_VELOCITY_BINS;

	@Override
	public int getGuessFactorLateralVelocityBins() {
		return guessFactorLateralVelocityBins;
	}

	private double guessFactorWallMaxDistance = GUESS_FACTOR_WALL_MAX_DISTANCE;

	@Override
	public double getGuessFactorWallMaxDistance() {

		return guessFactorWallMaxDistance;
	}

	private double guessFactorMaxDistance = GUESS_FACTOR_MAX_DISTANCE;

	@Override
	public double getGuessFactorMaxDistance() {
		return guessFactorMaxDistance;
	}
	private double lastPointForceDampingFactor=ILastPointForceInfo.LAST_POINT_FORCE_DAMPING_FACTOR;
	@Override
	public double getLastPointForceDampingFactor() {
		
		return lastPointForceDampingFactor;
	}
	private double minAngleRadianToLowSpeed=ISpeedLimitInfo.MIN_RADIAN_TO_LOW_SPEED;

	@Override
	public double getMinangleToLowSpeed() {

		return minAngleRadianToLowSpeed;
	}
}