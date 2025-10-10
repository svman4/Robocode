package gre.svman4.guns.LearningGuns.guessFactorGun;

/**
 * Αυτό το interface ορίζει τις μεθόδους και τις σταθερές που χρησιμοποιούνται
 * για τη διαμόρφωση του {@link GuessFactorGun}. Μια κλάση που υλοποιεί αυτό το
 * interface μπορεί να παρέχει τις τιμές για τις παραμέτρους του όπλου,
 * επιτρέποντας την εύκολη παραμετροποίησή του.
 */
public interface IGuessFactorGunInfo {

	/**
	 * @return Το όριο για τον μετρητή του κυλιόμενου μέσου όρου. Όταν ο μετρητής
	 *         φτάσει αυτό το όριο, σταματά να αυξάνεται, κάνοντας τα παλαιότερα
	 *         δεδομένα να έχουν μικρότερη επίδραση.
	 */
	public int getGuessFactorRollingAverageCounterLimit();

	/**
	 * @return Ο συνολικός αριθμός των "bins" (τμημάτων) που χρησιμοποιούνται για
	 *         τον Παράγοντα Πρόβλεψης (Guess Factor). Ένας μεγαλύτερος αριθμός
	 *         επιτρέπει πιο λεπτομερή στόχευση αλλά απαιτεί περισσότερα δεδομένα
	 *         για να είναι αποτελεσματικός.
	 */
	public int getGuessFactorBins();

	/**
	 * @return Ο αριθμός των "bins" για την τμηματοποίηση (segmentation) βάσει της
	 *         απόστασης από τον εχθρό.
	 */
	public int getGuessFactorDistanceBins();

	/**
	 * @return Ο αριθμός των "bins" για την τμηματοποίηση βάσει της απόστασης του
	 *         εχθρού από τον τοίχο. (Δεν χρησιμοποιείται στην τρέχουσα υλοποίηση
	 *         του GuessFactorGun).
	 */
	public int getGuessFactorWallDistanceBins();

	/**
	 * @return Ο αριθμός των "bins" για την τμηματοποίηση βάσει της ταχύτητας του
	 *         εχθρού.
	 */
	public int getGuessFactorVelocityBins();

	/**
	
	 */
	public int getGuessFactorTurningRatioBins();

	/**
	 * @return Η μέγιστη απόσταση από τον τοίχο που λαμβάνεται υπόψη. (Δεν
	 *         χρησιμοποιείται στην τρέχουσα υλοποίηση).
	 */
	public double getGuessFactorWallMaxDistance();

	/**
	 * @return Η μέγιστη απόσταση από τον εχθρό που λαμβάνεται υπόψη για την
	 *         τμηματοποίηση.
	 */
	public double getGuessFactorMaxDistance();

	public long getGuessFactorMaxMovingTime();
	/**
	 * @return Το "βάρος" εκμάθησης για τις εικονικές βολές (virtual bullets).
	 */
	public double getGuessFactorVirtualAttackWeight();

	/**
	 * @return Το "βάρος" εκμάθησης για τις πραγματικές βολές. Συνήθως μεγαλύτερο
	 *         από το βάρος των εικονικών.
	 */
	public double getGuessFactorRealAttackWeight();

	public int getGuessFactorAttackSpeedBins();
	// --- Σταθερές που παρέχουν προεπιλεγμένες τιμές ---

	/** Προεπιλεγμένη μέγιστη απόσταση για την τμηματοποίηση. */
	double GUESS_FACTOR_MAX_DISTANCE = 600;
	/** Προεπιλεγμένη μέγιστη απόσταση από τον τοίχο. */
	double GUESS_FACTOR_WALL_MAX_DISTANCE = 100;

	int GUESS_FACTOR_TURNING_RATIO_BINS = 4;
	/** Προεπιλεγμένος αριθμός bins για την ταχύτητα. */
	int GUESS_FACTOR_VELOCITY_BINS = 5;
	/** Προεπιλεγμένος αριθμός bins για την απόσταση από τον τοίχο. */
	int GUESS_FACTOR_WALL_DISTANCE_BINS = 1;

	/** Προεπιλεγμένος αριθμός bins για την απόσταση. */
	int GUESS_FACTOR_DISTANCE_BINS = 6;
	/** Προεπιλεγμένο όριο για τον μετρητή του κυλιόμενου μέσου όρου. */
	static final int GUESS_FACTOR_ROLLING_AVERAGE_COUNTER_LIMIT = 150;
	/** Προεπιλεγμένος αριθμός bins για τον Παράγοντα Πρόβλεψης. */
	static final int GUESS_FACTOR_BINS = 61;
	/** Προεπιλεγμένο βάρος εκμάθησης για πραγματικές βολές. */
	double GUESS_FACTOR_REAL_ATTACK_WEIGHT = 1;
	/** Προεπιλεγμένο βάρος εκμάθησης για εικονικές βολές. */
	double GUESS_FACTOR_VIRTUAL_ATTACK_WEIGHT = 1;

	int GUESS_FACTOR_ATTACK_VELOCITY_BINS = 3;
	long GUESS_FACTOR_MOVING_TIME_MAX_VALUE=30;
	int GUESS_FACTOR_MOVING_TIME_BINS = 5;
	public int getGuessFactorMovingTimeBins();
} // end of interface
