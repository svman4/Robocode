package gre.svman4.guns.LearningGuns;

import gre.svman4.guns.LearningGuns.DeepQGun.IDeepQLearningAttack;
import gre.svman4.guns.LearningGuns.guessFactorGun.IGuessFactorAttack;
import gre.svman4.guns.LearningGuns.nn.deepQGun.IDeepQLearningGunAttack;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.MotionState;
import gre.svman4.useful.RobotState;

/**
 * Αυτό το interface (ΙΑttack) ορίζει ένα συμβόλαιο για αντικείμενα που αναπαριστούν μια "επίθεση" ή μια "βολή" σε έναν αντίπαλο.
 * Περιέχει όλες τις απαραίτητες πληροφορίες για την κατάσταση του παιχνιδιού τη στιγμή της βολής (when shooting)
 * και τις προβλεπόμενες τιμές τη στιγμή της πρόσκρουσης (when hitting).
 * Αυτά τα δεδομένα χρησιμοποιούνται από τα "έξυπνα" όπλα (learning guns) για να εκπαιδευτούν και να βελτιώσουν τη στόχευσή τους.
 */

public interface IAttack  extends IGuessFactorAttack,IDeepQLearningGunAttack{

    /**
     * Επιστρέφει την ταχύτητα προσέγγισης του στόχου.
     * Θετική τιμή σημαίνει ότι ο στόχος πλησιάζει, αρνητική ότι απομακρύνεται.
     * @return Η ταχύτητα προσέγγισης.
     */
	double getTargetAdvancingVelocityWhenShooting();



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
	RobotState getTargetRobotStateWhenShooting();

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
	double getTargetTurningRatioWhenShooting();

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
