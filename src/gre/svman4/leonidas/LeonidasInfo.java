/**
 * 24 Δεκ 2020 - 7:41:54 μ.μ.
 *
 */
package gre.svman4.leonidas;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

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
 * @author Manos Gerakianakis
 *
 */
public class LeonidasInfo implements IPositionHolderInfo, IGuessFactorGunInfo, IAntigravityMovementInfo,
		ISpeedLimitInfo, ILastPointForceInfo, ISituationAnalyzerInfo, IWaveSurferInfo, ISegmentedMovementInfo {
	private static double ENEMY_ENERGY_TO_RAM = 0.2;
	/**
	 * Η ενέργεια κάτω απο την οποία το robot μας απαγορεύεται να εξαπολύσει
	 * επίθεση.
	 */
	private static double ENERGY_LIMIT_TO_PREVENT_SHOOTING = 5;

	private final static String FILENAME_FOR_READ = "info.dat";
	private static final boolean GENNETIC_ALGORITHM_OPTIMIZING = false;

	/**
	 * Το επιτρεπτό σφάλμα του όπλου για να εκτοξεύσει την σφαίρα. Αν η κατεύθυνση
	 * του όπλου έχει GUN_TURN_REMAINING_THRESHOLD μοίρες απόκλιση σε σχέση με την
	 * κατεύθυνση που θέλουμε να έχει τότε εκτοξεύει την σφαίρα.
	 * <p>
	 *
	 */
	private static double GUN_TURN_REMAINING_THRESHOLD = 1;
	/**
	 * Ο λιγότερος αριθμός αντιπάλων που το robot Μας έχει την δυνατότητα να
	 * χρησιμοποιήσει το AreaTargeting Gun.
	 */
	public static int MINIMUM_ENEMIES_FOR_AREA_TARGETING_GUN = 9;

	/**
	 * 
	 * Η ταχύτητα όταν το robot στρίβει.
	 */
	public static double SPEED_ON_ROBOT_TURN = 3;

	/**
	 * Η ελάχιστη απόσταση του robot απο το τοίχο.
	 */
	private static double WALL_MARGIN = 40;

	public static void endOfBattle(AdvancedRobot robot, BattleEndedEvent event) {

	}

	private static double getDoubleFromProperty(Properties props, String value, double defaultValue) {
		String strValue = props.getProperty(value, "");
		if (strValue == "") {
			return defaultValue;
		}
		System.out.println(value + ":" + strValue);
		return Double.parseDouble(strValue);
	}

	private double leonidasEnemyEnergyToRam = ENEMY_ENERGY_TO_RAM;

	private double leonidasEnergyLimitToPreventShooting = ENERGY_LIMIT_TO_PREVENT_SHOOTING;

	private int guessFactorBins = IGuessFactorGunInfo.GUESS_FACTOR_BINS;

	private int guessFactorDistanceBins = IGuessFactorGunInfo.GUESS_FACTOR_DISTANCE_BINS;

	private double guessFactorMaxDistance = IGuessFactorGunInfo.GUESS_FACTOR_MAX_DISTANCE;

	private int guessFactorRollingAveragetCounterLimit = IGuessFactorGunInfo.GUESS_FACTOR_ROLLING_AVERAGE_COUNTER_LIMIT;

	private int guessFactorVelocityBins = IGuessFactorGunInfo.GUESS_FACTOR_VELOCITY_BINS;
	private int guessFactorWallDistanceBins = IGuessFactorGunInfo.GUESS_FACTOR_WALL_DISTANCE_BINS;

	private double guessFactorWallMaxDistance = IGuessFactorGunInfo.GUESS_FACTOR_WALL_MAX_DISTANCE;

	private double leonidasGunTurnRemainingThreshold = GUN_TURN_REMAINING_THRESHOLD;

	private double lastPointForceDampingFactor = ILastPointForceInfo.LAST_POINT_FORCE_DAMPING_FACTOR;

	private double maxDistanceForSaveNewLastPosition = MAX_DISTANCE_FOR_SAVE_NEW_LAST_POSITION;

	private double maxTimeForSaveNewLastPosition = MAX_TIME_FOR_SAVE_NEW_LAST_POSITION;

	private double minAngleRadianToLowSpeed = ISpeedLimitInfo.MIN_RADIAN_TO_LOW_SPEED;

	private int leonidasMinimumEnemiesForAreaTargetingGun = MINIMUM_ENEMIES_FOR_AREA_TARGETING_GUN;

	private double speedOnRobotTurn = SPEED_ON_ROBOT_TURN;

	private double leonidasWallMargin = WALL_MARGIN;

	public LeonidasInfo(AdvancedRobot _robot) {
		if (GENNETIC_ALGORITHM_OPTIMIZING) {
			readFromFile(_robot);

		}
	} // end of constructor

	public double getEnemyEnergyToRam() {
		return leonidasEnemyEnergyToRam;
	}

	public double getEnergyLimitToPreventShooting() {
		return leonidasEnergyLimitToPreventShooting;
	}

	@Override
	public int getGuessFactorBins() {
		return guessFactorBins;
	}

	@Override
	public int getGuessFactorDistanceBins() {
		return guessFactorDistanceBins;
	}

	@Override
	public int getGuessFactorTurningRatioBins() {
		return IGuessFactorGunInfo.GUESS_FACTOR_TURNING_RATIO_BINS;
	}

	@Override
	public double getGuessFactorMaxDistance() {
		return guessFactorMaxDistance;
	}

	@Override
	public int getGuessFactorRollingAverageCounterLimit() {
		//
		return guessFactorRollingAveragetCounterLimit;
	}

	@Override
	public int getGuessFactorVelocityBins() {
		return guessFactorVelocityBins;
	}

	@Override
	public int getGuessFactorWallDistanceBins() {
		return guessFactorWallDistanceBins;
	}

	@Override
	public double getGuessFactorWallMaxDistance() {

		return guessFactorWallMaxDistance;
	}

	public double getGunTurnRemainingThreshold() {

		return leonidasGunTurnRemainingThreshold;
	}

	@Override
	public double getLastPointForceDampingFactor() {

		return lastPointForceDampingFactor;
	}

	@Override
	public double getMaxDistanceForSaveNewLastPosition() {
		return maxDistanceForSaveNewLastPosition;
	}

	@Override
	public double getMaxTimeForSaveNewLastPosition() {
		return maxTimeForSaveNewLastPosition;
	}

	@Override
	public double getMinangleToLowSpeed() {

		return minAngleRadianToLowSpeed;
	}

	public int getMinimumEnemiesForAreaTargetingGun() {
		return leonidasMinimumEnemiesForAreaTargetingGun;
	}

	public boolean getOptimizingStatus() {
		return GENNETIC_ALGORITHM_OPTIMIZING;
	}

	@Override
	public double getSpeedOnRobotTurn() {
		return speedOnRobotTurn;
	}

	@Override
	public double getWallMargin() {
		return leonidasWallMargin;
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

				leonidasWallMargin = getDoubleFromProperty(props, "WALL_MARGIN", WALL_MARGIN);
				speedOnRobotTurn = getDoubleFromProperty(props, "SPEED_ON_ROBOT_TURN", SPEED_ON_ROBOT_TURN);
				maxTimeForSaveNewLastPosition = getDoubleFromProperty(props, "MAX_TIME_FOR_SAVE_NEW_LAST_POSITION",
						MAX_TIME_FOR_SAVE_NEW_LAST_POSITION);

				maxDistanceForSaveNewLastPosition = getDoubleFromProperty(props,
						"MAX_DISTANCE_FOR_SAVE_NEW_LAST_POSITION", MAX_DISTANCE_FOR_SAVE_NEW_LAST_POSITION);
				lastPointForceDampingFactor = getDoubleFromProperty(props, "LAST_POINT_FORCE_DAMPING_FACTOR",
						LAST_POINT_FORCE_DAMPING_FACTOR);
				leonidasGunTurnRemainingThreshold = getDoubleFromProperty(props, "GUN_TURN_REMAINING_THRESHOLD",
						GUN_TURN_REMAINING_THRESHOLD);
				leonidasEnergyLimitToPreventShooting = getDoubleFromProperty(props, "ENERGY_LIMIT_TO_PREVENT_SHOOTING",
						ENERGY_LIMIT_TO_PREVENT_SHOOTING);
				leonidasEnemyEnergyToRam = getDoubleFromProperty(props, "ENEMY_ENERGY_TO_RAM", ENEMY_ENERGY_TO_RAM);

				/*
				 * 
				 * <chromosome> <name>MIN_ANGLE_TO_LOW_SPEED_DEGREES</name> <min>0</min>
				 * <max>200</max> <initial>120</initial> </chromosome> <chromosome>
				 * <name></name> <min>0</min> <max>10</max> <initial>7.57</initial>
				 * </chromosome> <chromosome> <name></name> <min>0</min> <max>10</max>
				 * <initial>5</initial> </chromosome> <chromosome>
				 * <name>ENEMY_ENERGY_TO_RAM</name> <min>0</min> <max>10</max>
				 * <initial>1</initial> </chromosome>
				 * 
				 */
				// Διάβασε τις τιμές από το Properties και χρησιμοποίησε τις default αν λείπουν
				leonidasGunTurnRemainingThreshold = getDoubleFromProperty(props, "GUN_TURN_REMAINING_THRESHOLD",
						GUN_TURN_REMAINING_THRESHOLD);

				leonidasWallMargin = getDoubleFromProperty(props, "WALL_MARGIN", WALL_MARGIN);
				leonidasEnergyLimitToPreventShooting = getDoubleFromProperty(props, "ENERGY_LIMIT_TO_PREVENT_SHOOTING",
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

	// implement of ISituationAnalyzerInfo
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
	public int getNumberOfAngleForPrediction() {

		return IWaveSurferInfo.NUMBER_OF_ANGLE_FOR_PREDICTION;
	}

	@Override
	public double getStrategicPointDistance() {
		return ISegmentedMovementInfo.STRATEGIC_POINT_PREFERRED_DISTANCE;
	}

} // end of class