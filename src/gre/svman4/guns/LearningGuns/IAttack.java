package gre.svman4.guns.LearningGuns;

import gre.svman4.guns.LearningGuns.guessFactorGun.IGuessFactorAttack;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.MotionState;
import gre.svman4.useful.RobotState;

/**
 * Αυτό το interface (ΙΑttack) ορίζει ένα συμβόλαιο για αντικείμενα που αναπαριστούν μια "επίθεση" ή μια "βολή" σε έναν αντίπαλο.
 * Περιέχει όλες τις απαραίτητες πληροφορίες για την κατάσταση του παιχνιδιού τη στιγμή της βολής (when shooting)
 * και τις προβλεπόμενες τιμές τη στιγμή της πρόσκρουσης (when hitting).
 * Αυτά τα δεδομένα χρησιμοποιούνται από τα "έξυπνα" όπλα (learning guns) για να εκπαιδευτούν και να βελτιώσουν τη στόχευσή τους.
 */
public interface IAttack  extends IGuessFactorAttack{

    /**
     * Επιστρέφει τη διαφορά γωνίας μεταξύ της κατεύθυνσης του όπλου μας και της κατεύθυνσης προς τον στόχο τη στιγμή της βολής.
     * @return Η διαφορά γωνίας σε ακτίνια (radians).
     */
	double getAttackingDiffAngle();

    /**
     * Επιστρέφει τη μέγιστη γωνία διαφυγής που μπορεί να έχει ο στόχος.
     * Αυτό εξαρτάται από την ταχύτητα της σφαίρας και την απόσταση.
     * @return Η μέγιστη γωνία διαφυγής σε ακτίνια (radians).
     */
	double getTargetMaxEscapeAngleWhenShooting();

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
     * Επιστρέφει την κατεύθυνση της πλευρικής κίνησης του στόχου (1 για δεξιά, -1 για αριστερά, 0 για καμία) τη στιγμή της βολής.
     * @return 1, -1, ή 0.
     */
	int getTargetLateralDirectionWhenShooting();

    /**
     * Επιστρέφει το όνομα του στοχευμένου ρομπότ.
     * @return Το όνομα του αντιπάλου.
     */
	String getTargetName();

    /**
     * Ελέγχει αν η επίθεση είναι πραγματική ή προσομοιωμένη (π.χ. για εκμάθηση).
     * @return true αν η βολή έγινε πραγματικά, false αν είναι για προσομοίωση.
     */
	boolean isReal();

    /**
     * Επιστρέφει την κατεύθυνση (heading) του στόχου σε μοίρες τη στιγμή της βολής.
     * @return Η κατεύθυνση του στόχου σε μοίρες.
     */
	double getTargetHeadingWhenShooting();

    /**
     * Επιστρέφει την ταχύτητα προσέγγισης του στόχου.
     * Θετική τιμή σημαίνει ότι ο στόχος πλησιάζει, αρνητική ότι απομακρύνεται.
     * @return Η ταχύτητα προσέγγισης.
     */
	double getTargetAdvancingVelocityWhenShooting();

    /**
     * Επιστρέφει την ταχύτητα της σφαίρας που εκτοξεύτηκε.
     * @return Η ταχύτητα της σφαίρας.
     */
	double getAttackVelocity();

    /**
     * Επιστρέφει την προβλεπόμενη απόσταση από τον στόχο τη στιγμή της πρόσκρουσης.
     * @return Η προβλεπόμενη απόσταση.
     */
	double getDistanceWhenHitting();

    /**
     * Επιστρέφει την προβλεπόμενη ταχύτητα του στόχου τη στιγμή της πρόσκρουσης.
     * @return Η προβλεπόμενη ταχύτητα.
     */
	double getTargetVelocityWhenHitting();

    /**
     * Επιστρέφει την προβλεπόμενη κατεύθυνση του στόχου τη στιγμή της πρόσκρουσης.
     * @return Η προβλεπόμενη κατεύθυνση σε μοίρες.
     */
	double getTargetHeadingWhenHitting();

    /**
     * Επιστρέφει την προβλεπόμενη ταχύτητα προσέγγισης του στόχου τη στιγμή της πρόσκρουσης.
     * @return Η προβλεπόμενη ταχύτητα προσέγγισης.
     */
	double getTargetAdvancingVelocityWhenHitting();

    /**
     * Επιστρέφει την κατάσταση (θέση, ταχύτητα, κλπ.) του στόχου τη στιγμή της βολής.
     * @return Ένα αντικείμενο RobotState που περιγράφει τον στόχο.
     */
	RobotState getTargetPointWhenShooting();

    /**
     * Επιστρέφει την κατάσταση κίνησης του δικού μας ρομπότ τη στιγμή της βολής.
     * @return Ένα αντικείμενο MotionState που περιγράφει το ρομπότ μας.
     */
	MotionState getShooterMotionStateWhenShooting();

    /**
     * Επιστρέφει την ενέργεια του στόχου τη στιγμή της βολής.
     * @return Η ενέργεια του στόχου.
     */
	double getTargetEnergyWhenShooting();

    /**
     * Επιστρέφει την αλλαγή στην κατεύθυνση του στόχου από την προηγούμενη κατάσταση, τη στιγμή της βολής.
     * @return Η αλλαγή κατεύθυνσης σε ακτίνια.
     */
	double getTargetDeltaHeadingWhenShooting();

    /**
     * Επιστρέφει την αλλαγή στην ταχύτητα του στόχου από την προηγούμενη κατάσταση, τη στιγμή της βολής.
     * @return Η αλλαγή ταχύτητας.
     */
	double getTargetDeltaVelocityWhenShooting();

    /**
     * Επιστρέφει το προβλεπόμενο σημείο (συντεταγμένες) πρόσκρουσης της σφαίρας στον στόχο.
     * @return Ένα αντικείμενο FieldPoint με τις συντεταγμένες πρόσκρουσης.
     */
	FieldPoint getTargetPointWhenHitting();

} // end of IAttack
