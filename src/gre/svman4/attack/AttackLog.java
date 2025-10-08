/**
 * Dec 18, 2016 - 9:27:20 PM
 *
 */
package gre.svman4.attack;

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
	
	/**
	 * Η πλήρης κινητική κατάσταση του ρομπότ (θέση, κατεύθυνση, ταχύτητα) τη
	 * στιγμή της καταγραφής.
	 */
	public RobotState robotPoint;
	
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
		robotPoint = (RobotState) robot.clone();

	} // end of  constructor(RobotState)

	/**
	 * Επιστρέφει μια συνοπτική αναπαράσταση του Log σε μορφή String, χρήσιμη
	 * για αποσφαλμάτωση (debugging) ή καταγραφή σε αρχείο.
	 */
	@Override
	public String toString() {
		String text;
		text = robotPoint.toString() + "," + robotPoint.energy;
		return text;
	} // end of toString

} // end of class AttackLog
