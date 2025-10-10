package gre.svman4.guns.LearningGuns.guessFactorGun;

public interface IGuessFactorAttack{

    /**
     * Επιστρέφει τη μέγιστη γωνία διαφυγής που μπορεί να έχει ο στόχος.
     * Αυτό εξαρτάται από την ταχύτητα της σφαίρας και την απόσταση.
     * @return Η μέγιστη γωνία διαφυγής σε ακτίνια (radians).
     */
	double getTargetMaxEscapeAngleWhenShooting();

    /**
     * Επιστρέφει την κατεύθυνση της πλευρικής κίνησης του στόχου (1 για δεξιά, -1 για αριστερά, 0 για καμία) τη στιγμή της βολής.
     * @return 1, -1, ή 0.
     */
	int getTargetLateralDirectionWhenShooting();
	  /**
     * Επιστρέφει την απόσταση από τον στόχο τη στιγμή της βολής.
     * @return Η απόσταση σε pixels.
     */
	double getDistanceWhenShooting();

    /**
     * Επιστρέφει την πλευρική ταχύτητα του στόχου τη στιγμή της βολής.
     * Η πλευρική ταχύτητα είναι η ταχύτητα που είναι κάθετη στη γραμμή μεταξύ του ρομπότ μας και του στόχου.
     * Είναι κρίσιμη για τη στόχευση GuessFactor.
     * @return Η πλευρική ταχύτητα (θετική για δεξιά, αρνητική για αριστερά).
     */
	double getTargetLateralVelocityWhenShooting();

    /**
     * Επιστρέφει τη συνολική ταχύτητα του στόχου τη στιγμή της βολής.
     * @return Η ταχύτητα σε pixels/tick.
     */
	double getTargetVelocityWhenShooting();

	 

    /**
     * Ελέγχει αν η επίθεση είναι πραγματική ή προσομοιωμένη (π.χ. για εκμάθηση).
     * @return true αν η βολή έγινε πραγματικά, false αν είναι για προσομοίωση.
     */
	boolean isReal();

	/**
     * Επιστρέφει το όνομα του στοχευμένου ρομπότ.
     * @return Το όνομα του αντιπάλου.
     */
	String getTargetName();
    /**
     * Επιστρέφει τη διαφορά γωνίας μεταξύ της κατεύθυνσης του όπλου μας και της κατεύθυνσης προς τον στόχο τη στιγμή της βολής.
     * @return Η διαφορά γωνίας σε ακτίνια (radians).
     */
	double getAttackingDiffAngle();
    /**
     * Επιστρέφει την ταχύτητα της σφαίρας που εκτοξεύτηκε.
     * @return Η ταχύτητα της σφαίρας.
     */
	double getAttackVelocity();
	/**
     * Επιστρέφει την αλλαγή στην κατεύθυνση του στόχου από την προηγούμενη κατάσταση, τη στιγμή της βολής.
     * @return Η αλλαγή κατεύθυνσης σε ακτίνια.
     */
	
	public double getTargetTurningRatioWhenShooting();

	long getTargetMovingTimeWhenShooting();

} // end of interface IGuessFactorAttack
