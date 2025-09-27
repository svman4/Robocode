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
		// double[VELOCITY_BINS][LATERAL_VELOCITY_BINS][DINSTANCE_BINS][BINS];
		public double	factors[][][][];
		public long		rollingAverageCounter	= 0;
		public EnemyInfo(IGuessFactorGunInfo info) {
			factors = new double[info.getGuessFactorVelocityBins()][info.getGuessFactorLateralVelocityBins()][info.getGuessFactorDistanceBins()][info.getGuessFactorBins()];
		} // end of constructor()

	} // end of EnemyInfo