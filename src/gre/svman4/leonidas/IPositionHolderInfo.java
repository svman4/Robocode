package gre.svman4.leonidas;

public interface IPositionHolderInfo {

	double getMaxDistanceForSaveNewLastPosition();

	double getMaxTimeForSaveNewLastPosition();
	/**
	 * Η μέγιστη απόσταση, μετά την οποία το robot αλλάζει την προηγούμενη θέση του.
	 */
	static double MAX_DISTANCE_FOR_SAVE_NEW_LAST_POSITION = 50;
	static double MAX_TIME_FOR_SAVE_NEW_LAST_POSITION = 30;
}
