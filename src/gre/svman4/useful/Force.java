/**
 * 24 Δεκ 2020 - 3:17:32 μ.μ.
 * 
 */
package gre.svman4.useful;

import java.awt.Color;
import java.awt.Graphics2D;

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
}