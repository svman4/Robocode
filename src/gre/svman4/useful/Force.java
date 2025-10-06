/**
 * 24 Δεκ 2020 - 3:17:32 μ.μ.
 * 
 */
package gre.svman4.useful;

import java.awt.Color;
import java.awt.Graphics2D;

import robocode.util.Utils;

/**
 * Αφηρημένη κλάση που αναπαριστά μια δύναμη σε δύο διαστάσεις (2D vector).
 * Μπορεί να χρησιμοποιηθεί σε προσομοιώσεις φυσικής ή συστήματα κίνησης.
 * 
 * @author Manos Gerakianakis
 */
public class Force {
	protected double multiplier = 1;
	protected double dX = 0;
	protected double dY = 0;

	public Force(double multiplier) {
		this.multiplier = multiplier;
	}

	public Force(double[] vector, double multiplier) {
		dX=vector[0];
		dY=vector[1];
		this.multiplier=multiplier;
		// TODO Auto-generated constructor stub
	}

	public Force(double x, double y, double multiplier) {
		dX=x;
		dY=y;
		this.multiplier=multiplier;
	}

	// Σταθερές για διαχείριση κατάστασης αποθήκευσης πληροφοριών
	public static final int SAVE_INFO = 1;
	public static final int NO_SAVE = 0;

	// Απόσταση δείγματος για οπτικοποίηση (pixels)
	private static final double SAMPLE_DISTANCE = 50;

	/**
	 * Επιστρέφει την x-συνιστώσα της δύναμης.
	 * 
	 * @return Η τιμή της x-συνιστώσας
	 */
	public double getX() {
		return dX;
	}

	/**
	 * Επιστρέφει την y-συνιστώσα της δύναμης.
	 * 
	 * @return Η τιμή της y-συνιστώσας
	 */
	public double getY() {
		return dY;
	}

	/**
	 * Ορίζει την x-συνιστώσα της δύναμης.
	 * 
	 * @param x Η νέα τιμή για την x-συνιστώσα
	 */
	public void setX(double x) {
		dX = x;
	}

	/**
	 * Ορίζει την y-συνιστώσα της δύναμης.
	 * 
	 * @param y Η νέα τιμή για την y-συνιστώσα
	 */
	public void setY(double y) {
		dY = y;
	}

	/**
	 * Αφηρημένη μέθοδος που θα πρέπει να υλοποιηθεί από τις κλάσεις που
	 * κληρονομούν. Καθορίζει το χρώμα με το οποίο θα σχεδιάζεται η δύναμη.
	 * 
	 * @return Το χρώμα αναπαράστασης της δύναμης
	 */
	public Color getColor() {
		return Color.white;
	};

	/**
	 * Αφηρημένη μέθοδος για λήψη ονόματος της δύναμης.
	 * 
	 * @return Το όνομα του τύπου της δύναμης
	 */
	protected String getName() {
		return "Simple FOrce";
	}

	/**
	 * Σχεδιάζει την δύναμη ως γραμμή στο γραφικό περιβάλλον. Η γραμμή ξεκινά από το
	 * δοθέν σημείο και εκτείνεται προς την κατεύθυνση της δύναμης.
	 * 
	 * @param point Το σημείο εκκίνησης της δύναμης
	 * @param paint Το γραφικό αντικείμενο για σχεδίαση
	 */
	public void onPaint(FieldPoint point, Graphics2D paint) {
		paint.setColor(getColor());
		double angle = getRadianAngle(); // Υπολογισμός γωνίας προβολής
		FieldPoint paintPoint = point.project(SAMPLE_DISTANCE, angle); // Υπολογισμός τελικού σημείου
		paint.drawLine((int) point.x, (int) point.y, (int) paintPoint.x, (int) paintPoint.y);
	}

	protected double getRadianAngle() {
		return Math.atan2(getX(), getY());
	} // end of getRadianAngle

	/**
	 * Σχεδιάζει την δύναμη με κλιμάκωση βάσει μέγιστης τιμής. Το μήκος της γραμμής
	 * είναι ανάλογο του μεγέθους της δύναμης σε σχέση με τη μέγιστη τιμή.
	 * 
	 * @param point   Το σημείο εκκίνησης της δύναμης
	 * @param maxSize Η μέγιστη τιμή για κλιμάκωση
	 * @param paint   Το γραφικό αντικείμενο για σχεδίαση
	 */
	public void onPaint(FieldPoint point, double maxSize, Graphics2D paint) {
		paint.setColor(getColor());
		double abs = distance(); // Απόλυτη τιμή της δύναμης
		double distance = SAMPLE_DISTANCE * (abs / maxSize); // Κλιμάκωση μήκους
		double angle = Math.atan2(getX(), getY());
		FieldPoint paintPoint = point.project(distance, angle);
		paint.drawLine((int) point.x, (int) point.y, (int) paintPoint.x, (int) paintPoint.y);
	}

	/**
	 * Υπολογίζει την απόλυτη τιμή (μέτρο) της δύναμης.
	 * 
	 * @return Το μέτρο της δύναμης. Επιστρέφει Double.MAX_VALUE σε περίπτωση
	 *         overflow.
	 */
	public double distance() {
		double x = getX();
		double y = getY();
		double result = Math.sqrt(x * x + y * y);

		// Αναμένεται απροσδόκητη συμπεριφορά αν χρησιμοποιηθεί Double.MAX_VALUE
		if (Double.isInfinite(result)) {
			result = Double.MAX_VALUE;
		}
		return result;
	} // end of abs
	public double[] getVector() {
		return new double[] {dX,dY};
	}

	public void add(Force calculateForce) {
		dX+=calculateForce.getX();
		dY+=calculateForce.getY();
		
	}
	/**
     * Ελέγχει αν η συνολική υπολογιζόμενη δύναμη είναι ελκτική
     * ως προς τον τρέχοντα στόχο (αν υπάρχει).
     * * Η δύναμη θεωρείται ελκτική αν η κατεύθυνσή της βρίσκεται
     * εντός ενός τόξου (π.χ., 90 μοιρών) προς τον στόχο.
     * * @return true αν η δύναμη δείχνει προς τον στόχο, false διαφορετικά.
     */
    public boolean isAttractiveToTarget(FieldPoint sourcePoint, FieldPoint testPoint) {
        // 1. Βρες το σημείο-στόχο (Target)
        
        if (testPoint == null) {
            // Αν δεν υπάρχει στόχος, η έννοια της "ελκτικής" δύναμης δεν έχει νόημα.
            // Επιστρέφουμε false ή θα μπορούσαμε να επιστρέψουμε true/false ανάλογα
            // με το τι εξυπηρετεί τον αλγόριθμό σας. Εδώ επιλέγουμε false.
            return false;
        }

        // 2. Υπολογισμός της συνολικής δύναμης
        double[] forceVector = getVector();
        double forceX = forceVector[0];
        double forceY = forceVector[1];

        // 3. Υπολογισμός της γωνίας της συνολικής δύναμης (προς τα πού "σπρώχνει" το ρομπότ)
        // Η γωνία είναι radians.
        double forceAngle = Math.atan2(forceX, forceY);

        // 4. Υπολογισμός της γωνίας από το ρομπότ προς τον στόχο
        double angleToTarget = testPoint.getAngleTo(sourcePoint);

        // 5. Υπολογισμός της σχετικής γωνίας
        // Βρίσκουμε πόσο απέχει η γωνία της δύναμης από τη γωνία προς τον στόχο.
        // normalRelativeAngle χρησιμοποιείται για να είναι η διαφορά [-π, π].
        double angleDifference = Utils.normalRelativeAngle(forceAngle - angleToTarget);

        // 6. Σύγκριση
        // Η δύναμη είναι "ελκτική" αν η γωνία της βρίσκεται εντός +/- 45 μοιρών (π/4 radians)
        // από τη γωνία προς τον στόχο.
        return Math.abs(angleDifference) < Math.PI / 4.0; // +/- 45 μοίρες
    }
}