package gre.svman4.moves.MeleeMove;

import java.awt.Color;

import gre.svman4.enemies.Enemy;
import gre.svman4.guns.INewTargetListener;
import gre.svman4.guns.NewTargetEvent;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.Force;

/**
 * Κλάση που υλοποιεί δύναμη για διατήρηση προτιμώμενης απόστασης από τον στόχο.
 * Η δύναμη είναι ελκτική όταν βρισκόμαστε μακριά από τον στόχο και απωθητική όταν βρισκόμαστε πολύ κοντά.
 * 
 * @author Manos Gerakianakis
 */
public class KeepDistanceFromTarget extends Force implements INewTargetListener {
    Enemy targetPoint = null;          // Τρέχων στόχος
    private double preferredDistance;  // Προτιμώμενη απόσταση από τον στόχο

    /**
     * Κατασκευαστής - αρχικοποιεί τον πολλαπλασιαστή και την προτιμώμενη απόσταση
     * @param multiplier Πολλαπλασιαστής έντασης δύναμης
     * @param preferredDistance Προτιμώμενη απόσταση από τον στόχο
     */
    public KeepDistanceFromTarget(double multiplier, double preferredDistance) {
        super(multiplier);
        this.preferredDistance = preferredDistance;
    }

    @Override
    public Color getColor() {
        return Color.cyan;  // Κυανό χρώμα για οπτικοποίηση
    }

    @Override
    protected String getName() {
        return "KeepDistance";  // Όνομα τύπου δύναμης
    }

    /**
     * Υπολογίζει τη δύναμη διατήρησης απόστασης από τον στόχο.
     * 
     * Λογική υπολογισμού:
     * - Αν δεν υπάρχει στόχος ή ο στόχος είναι νεκρός, επιστρέφει μηδενική δύναμη
     * - Υπολογίζει τη διαφορά μεταξύ τρέχουσας και προτιμώμενης απόστασης
     * - Αν distanceDiff > 0 (είμαστε μακριά): δύναμη προς τον στόχο (ελκτική)
     * - Αν distanceDiff < 0 (είμαστε κοντά): δύναμη μακριά από τον στόχο (απωθητική)
     * - Η ένταση είναι αντιστρόφως ανάλογη της διαφοράς απόστασης
     * 
     * @param currentPoint Το τρέχον state του ρομπότ
     * @return Πίνακας [xForce, yForce] με τις συνιστώσες της δύναμης
     */
    public double[] calculate(FieldPoint currentPoint) {
        // Έλεγχος ύπαρξης έγκυρου στόχου
        if (targetPoint == null || targetPoint.alive == false) {
            return new double[] { 0, 0 };
        }
        
        // Υπολογισμός γωνίας και απόστασης από τον στόχο
        double angleToEnemy = currentPoint.getAngleTo(targetPoint);
        double distance = currentPoint.distance(targetPoint);
        double distanceDiff = distance - preferredDistance;
        
        // Υπολογισμός συνιστωσών δύναμης
        double xForce = Math.sin(angleToEnemy) * (distanceDiff + 1);
        double yForce = Math.cos(angleToEnemy) * (distanceDiff + 1);
        if(Double.isInfinite(yForce)|| Double.isInfinite(xForce)) {
        	return new double[] { 0, 0 };	
        }
        
        // Εφαρμογή πολλαπλασιαστή
        xForce *= multiplier;
        yForce *= multiplier;
        
        return new double[] { xForce, yForce };
    } // end of calculate

    /**
     * Διαχειριστής συμβάντος νέου στόχου - ενημερώνει τον τρέχοντα στόχο
     * @param newTargetEvent Το συμβάν νέου στόχου
     */
    @Override
    public void onNewTargetEvent(NewTargetEvent newTargetEvent) {
        targetPoint = newTargetEvent.getTarget();
    }

	public Force calculateForce(FieldPoint currentPoint) {
		double[] vector=calculate(currentPoint);
		
		return new Force(vector,1);
	}
} // end of class KeepDistanceFromTarget
