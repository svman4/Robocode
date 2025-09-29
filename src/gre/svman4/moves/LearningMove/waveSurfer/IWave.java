package gre.svman4.moves.LearningMove.waveSurfer;

import java.awt.Graphics2D;

import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.MotionState;

/**
 * Ορίζει τη "σύμβαση" (contract) για οποιαδήποτε κλάση που αναπαριστά ένα "κύμα" βολής.
 * Κάθε κλάση που υλοποιεί αυτό το interface πρέπει να παρέχει τις συγκεκριμένες μεθόδους,
 * εξασφαλίζοντας ότι μπορεί να χρησιμοποιηθεί από τον αλγόριθμο του WaveSurfer.
 */
public interface IWave {

	/**
	 * @return Το σημείο (x, y) από το οποίο ξεκίνησε το κύμα (η θέση του εχθρού).
	 */
	FieldPoint getWaveStartPoint();

	/**
	 * @return Την ταχύτητα του κύματος, η οποία ισούται με την ταχύτητα της εχθρικής σφαίρας.
	 */
	double getWaveSpeed();

	/**
	 * @return Την απόσταση που έχει διανύσει το κύμα από το σημείο εκκίνησής του μέχρι στιγμής.
	 */
	double getDistanceTravelled();

	/**
	 * Ενημερώνει την κατάσταση του κύματος. Συνήθως καλείται μία φορά ανά γύρο (turn)
	 * για να αυξήσει την απόσταση που έχει διανύσει το κύμα.
	 */
	void onNewTurn();

	/**
	 * @return Το όνομα του robot που εκτόξευσε τη σφαίρα (του "shooter").
	 */
	String getShooterName();

	/**
	 * Μέθοδος για την οπτική αναπαράσταση του κύματος στην οθόνη, για σκοπούς αποσφαλμάτωσης (debugging).
	 * @param paint Το αντικείμενο Graphics2D που χρησιμοποιείται για τη σχεδίαση.
	 */
	void onPaint(Graphics2D paint);

	/**
	 * @return Την απόλυτη γωνία από τον shooter προς τον στόχο τη στιγμή της βολής.
	 */
	double getDirectAngle();

	/**
	 * @return Την πλήρη κατάσταση (θέση, κατεύθυνση, ταχύτητα) του δικού μας robot τη στιγμή που έγινε η βολή.
	 */
	public MotionState getMineRobotPointAtShooting();

	/**
	 * @return Την πλήρη κατάσταση του εχθρού (shooter) τη στιγμή που έγινε η βολή.
	 */
	MotionState getShooter();

	/**
	 * Υπολογίζει τον "Παράγοντα Πρόβλεψης" (Guess Factor) για μια δεδομένη τοποθεσία.
	 * @param targetLocation Η τοποθεσία (συνήθως του robot μας) για την οποία θα υπολογιστεί ο παράγοντας.
	 * @return Μια τιμή (συνήθως από -1 έως 1) που αντιπροσωπεύει τη σχετική θέση του σημείου μέσα στο τόξο διαφυγής.
	 */
	double getFactor(FieldPoint targetLocation);

	/**
	 * @return Την πλευρική κατεύθυνση (1 ή -1) του robot μας σε σχέση με τον shooter τη στιγμή της βολής.
	 */
	int getLateralDirection();
 } // end of interface
