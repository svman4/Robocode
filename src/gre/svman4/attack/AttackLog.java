/**
 * Dec 18, 2016 - 9:27:20 PM
 *
 */
package gre.svman4.attack;

import gre.svman4.useful.Buffer;
import gre.svman4.useful.MotionState;
import gre.svman4.useful.RobotState;

/**
 * Αντιπροσωπεύει ένα "στιγμιότυπο" (snapshot) της κατάστασης ενός ρομπότ σε μια
 * συγκεκριμένη χρονική στιγμή. Χρησιμοποιείται για να καταγράψει τις συνθήκες
 * είτε κατά τη στιγμή της βολής, είτε κατά τη στιγμή της πρόσκρουσης μιας
 * σφαίρας.
 *
 * @author Manos Gerakianakis
 *
 */
public class AttackLog {
	/** Η ενέργεια του ρομπότ κατά τη στιγμή της καταγραφής. */
	public double robotEnergy;
	/**
	 * Το ιστορικό των πρόσφατων πλευρικών κινήσεων του ρομπότ. Χρήσιμο για την
	 * πρόβλεψη της μελλοντικής του κίνησης.
	 */
	public Buffer robotLiteralDirection;
	/**
	 * Η πλήρης κινητική κατάσταση του ρομπότ (θέση, κατεύθυνση, ταχύτητα) τη
	 * στιγμή της καταγραφής.
	 */
	public MotionState robotPoint;
	/**
	 * Η πλευρική ταχύτητα του ρομπότ σε σχέση με έναν παρατηρητή (π.χ. το δικό
	 * μας ρομπότ). Μια θετική τιμή συνήθως σημαίνει δεξιόστροφη κίνηση γύρω από
	 * τον παρατηρητή, ενώ μια αρνητική σημαίνει αριστερόστροφη.
	 */
	public double literalVelocity;
	/**
	 * Η ταχύτητα με την οποία το ρομπότ πλησιάζει ή απομακρύνεται από έναν
	 * παρατηρητή. Μια θετική τιμή σημαίνει ότι πλησιάζει, ενώ μια αρνητική
	 * σημαίνει ότι απομακρύνεται.
	 */
	public double advancingVelocity;
	public double deltaVelocity;

	/**
	 * Δημιουργεί ένα νέο αρχείο καταγραφής (Log) αντιγράφοντας την τρέχουσα
	 * κατάσταση από ένα αντικείμενο RobotState.
	 *
	 * @param robot Το αντικείμενο κατάστασης του ρομπότ από το οποίο θα
	 *              αντληθούν οι πληροφορίες.
	 */
	public AttackLog(RobotState robot) {
		robotPoint = new MotionState(robot);
		robotEnergy = robot.energy;
		// TODO: Κρίσιμη Σημείωση! Το buffer αντιγράφεται δια της αναφοράς (by
		// reference), όχι δια της τιμής (by value). Αυτό σημαίνει ότι αν το
		// αρχικό buffer στο αντικείμενο 'robot' αλλάξει στο μέλλον, θα αλλάξει
		// και το 'robotLiteralDirection' εδώ. Για ένα πραγματικό, αμετάβλητο
		// "στιγμιότυπο", θα χρειαζόταν 'deep copy' του buffer.
		robotLiteralDirection = robot.lateralDirectionArray;
	} // end of // constructor(RobotState)

	/**
	 * Επιστρέφει μια συνοπτική αναπαράσταση του Log σε μορφή String, χρήσιμη
	 * για αποσφαλμάτωση (debugging) ή καταγραφή σε αρχείο.
	 */
	@Override
	public String toString() {
		String text;
		text = robotPoint.toString() + "," + robotEnergy + "," + robotLiteralDirection.toString() + "";
		return text;
	} // end of toString

} // end of class AttackLog
