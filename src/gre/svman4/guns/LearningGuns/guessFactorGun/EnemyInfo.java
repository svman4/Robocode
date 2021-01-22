package gre.svman4.guns.LearningGuns.guessFactorGun;

	/**
	 * Κρατάει στοιχεία για τον αντίπαλο που αντιστοιχίζεται........<br>
	 * 21-12-2016 - Create date.
	 *
	 * @author Manos Gerakianakis
	 *
	 */
	class EnemyInfo implements IEnemyInfo {

		// public double factors[][][][] = new
		// double[VELOCITY_BINS][WALL_DISTANCE_BINS][DINSTANCE_BINS][BINS];
		public double	factors[][][][];
		public long		rollingAverageCounter	= 0;
		public EnemyInfo() {
			factors = new double[IEnemyInfo.VELOCITY_BINS][IEnemyInfo.WALL_DISTANCE_BINS][IEnemyInfo.DINSTANCE_BINS][IEnemyInfo.BINS];
		} // end of constructor()

	} // end of EnemyInfo