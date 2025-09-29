package gre.svman4.moves.LearningMove.waveSurfer;

import gre.svman4.moves.IMoveInfo;

/**
 * Αυτό το interface ορίζει τις μεθόδους και τις σταθερές που χρησιμοποιούνται για τη διαμόρφωση
 * της στρατηγικής κίνησης {@link WaveSurfer}. Μια κλάση που υλοποιεί αυτό το interface μπορεί να παρέχει
 * τις τιμές για τις παραμέτρους του αλγορίθμου, επιτρέποντας την εύκολη παραμετροποίησή του.
 */
public interface IWaveSurferInfo extends IMoveInfo {

	/**
	 * @return Η μέγιστη απόσταση από τον εχθρό που λαμβάνεται υπόψη για την τμηματοποίηση (segmentation).
	 */
	double getWaveSurferMaxDistance();

	/**
	 * @return Ο αριθμός των "bins" (τμημάτων) για την τμηματοποίηση βάσει της απόστασης.
	 */
	int getWaveSurferDistanceBins();

	/**
	 * @return Ο αριθμός των "bins" για την τμηματοποίηση βάσει της ταχύτητας.
	 */
	int getWaveSurferVeloctyBins();

	/**
	 * @return Ο συνολικός αριθμός των "bins" που χρησιμοποιούνται για τον Παράγοντα Πρόβλεψης (Guess Factor) της κίνησης.
	 */
	int getWaveSurferBins();

	/**
	 * @return Το όριο για τον μετρητή του κυλιόμενου μέσου όρου (rolling average).
	 */
	int getWaveSurferRollingAverageLimit();

	/**
	 * @return Το "βάρος" ή η "ανταμοιβή" εκμάθησης όταν μια εχθρική βολή ΔΕΝ χτυπά το robot. (Συνήθως 0, δηλαδή δεν μαθαίνει από τις αστοχίες).
	 */
	double getWaveSurferNoHitAttackReward();

	/**
	 * @return Το "βάρος" ή η "ανταμοιβή" εκμάθησης όταν μια εχθρική βολή χτυπά το robot. (Αυξάνει τον κίνδυνο για το συγκεκριμένο σημείο).
	 */
	double getWaveSurferHitAttackReward();

	/**
	 * @return Ο αριθμός των υποψήφιων γωνιών που θα ελεγχθούν γύρω από το robot για να βρεθεί η ασφαλέστερη διαδρομή.
	 */
	int getNumberOfAngleForPrediction();

	// --- Σταθερές που παρέχουν προεπιλεγμένες τιμές ---

	/** Προεπιλεγμένη μέγιστη απόσταση για την τμηματοποίηση. */
	double MAX_DISTANCE = 1000;
	/** Προεπιλεγμένος αριθμός bins για την απόσταση. */
	int DISTANCE_BINS = 6;
	/** Προεπιλεγμένος αριθμός bins για την ταχύτητα. */
	int VELOCITY_BINS = 4;
	/** Προεπιλεγμένος αριθμός bins για τον Παράγοντα Πρόβλεψης. */
	int BINS = 21;
	/** Προεπιλεγμένο όριο για τον κυλιόμενο μέσο όρο. */
	int ROLLING_AVERAGE_LIMIT = 20;
	/** Προεπιλεγμένη ανταμοιβή όταν η βολή αστοχεί. */
	double NO_HIT_ATTACK_REWARD = 0;
	/** Προεπιλεγμένη ανταμοιβή όταν η βολή πετυχαίνει. */
	double HIT_ATTACK_REWARD = 1;
	/** Προεπιλεγμένος αριθμός γωνιών προς έλεγχο. */
	int NUMBER_OF_ANGLE_FOR_PREDICTION = 6;
	double getWaveSurferkeepDistance();
	double getWaveSurferKeepDistanceAngle();
	int KEEP_DISTANCE=600;
	double KEEP_DISTANCE_ANGLE=0.5;

} // end of interface
