/**
 * 30 Ιαν 2021 - 7:26:13 μ.μ.
 * 
 */
package gre.svman4.useful.tree.kdtree;

import java.util.ArrayList;

/**
 * 09/02/2021 - Υλοποίηση KD tree.
 * <p>
 * Κάθε κόμβος χωράει capacity δεδομένα. Αν δε χωράει άλλα δεδομένα, τότε
 * διασπάται σε δύο υποδέντρα που χωρίζουν ένα συγκεκριμμένο άξονα σε δύο ίσα
 * μέρη.
 * <p>
 * Μετά τη διάσπαση κάθε κόμβος συνεχίζει να κρατάει τα δεδομένα που είχε απλά
 * τα καινούργια προχωράνε με σκοπό να καταχωρηθούν κάπου στα δύο νέα υποδέντρα.
 * 
 * @author Manos Gerakianakis
 *
 */
public class KDTree {
	/**
	 * Οι διαστάσεις του χώρου.
	 */
	private double[][] size;
	/**
	 * Η χωρητικότητα κόμβου.
	 */
	private int capacity;
	private Point[] points;
	private boolean divided = false;
	private KDTree left, right;
	private int axeCounter;

	public KDTree(double[][] tempSize, int capacity) {
		if (size == null || size[0].length != 2) {
			System.out.println("size length must be 2.");
			return;
		}
		if (capacity <= 0) {
			System.out.println("capacity must be positive and no zero.");
		}
		this.size = tempSize;
		this.capacity = capacity;
		points = new Point[capacity];
		axeCounter = 0;

	} // end of constuctor(double[],int)

	/**
	 * @param tempSize
	 * @param capacity2
	 */
	protected KDTree(double[][] tempSize, int capacity, int axeCounter) {
		this.size = tempSize;
		this.capacity = capacity;
		points = new Point[capacity];
		this.axeCounter = axeCounter;
		return;
	} // end of constructor()

	public boolean insert(Point point) {

		double pointPlace[] = point.place;
		if (pointPlace.length != size.length) {
			System.out.println("Error on dimensions of point");
		}

		// Έλεγχος αν το point βρίσκεται εντός του χώρου.
		for (int i = 0; i < size.length; i++) {
			if (!(pointPlace[i] > size[i][0] && pointPlace[i] < size[i][1])) {
				// Το σημείο αυτό δεν βρίσκεται στο συγκεκριμμένο σημείο.
				return false;
			}
		}
		// Έλεγχος αν ο συγκεκριμμένος κόμβος είναι γεμάτος.
		int i = 0;
		while (i < capacity && points[i] != null) {
			i++;

		}
		if (i < capacity) {
			points[i] = point;
			return true;
		}
		if (!this.divided) {
			subdivide();
			this.divided = true;
		}
		return (left.insert(point) || right.insert(point));
	}

	/**
	 * Δημιουργεί δύο καινούργια υποδέντρα που χωρίζουν το χώρο του τρέχοντος κόμβου
	 * σε δύο μέρη. Ο χώρος χωρίζεται στον άξονα (axeCounter) που έχει οριστεί στην
	 * δημιουργία του κόμβου.
	 */
	private void subdivide() {
		double[][] tempSize = new double[size.length][2];
		int newAxeCounter = (axeCounter + 1) % size.length;
		for (int i = 0; i < tempSize.length; i++) {
			tempSize[i][0] = size[i][0];
		}
		tempSize[axeCounter][0] = size[axeCounter][0];
		tempSize[axeCounter][1] = size[axeCounter][1] / 2;

		left = new KDTree(tempSize, capacity, newAxeCounter);

		tempSize = new double[size.length][2];
		for (int i = 0; i < tempSize.length; i++) {
			tempSize[i][0] = size[i][0];
		}
		tempSize[axeCounter][0] = size[axeCounter][1] / 2;
		tempSize[axeCounter][1] = size[axeCounter][1];

		right = new KDTree(tempSize, capacity, newAxeCounter);

	} // end of subdivide

	/**
	 * @param distance
	 * @return
	 */
	public void query(double range[][], ArrayList<Point> points) {
		if (!this.intersect(range)) {
			return;

		}
		for (Point point : this.points) {
			if (point != null && contains(range, point)) {
				points.add(point);
			}
		}
		if (this.divided) {
			this.left.query(range, points);
			this.right.query(range, points);
		}
		return;
	}

	/**
	 * Έλεγχει αν το point ανοίκει στο range
	 * 
	 * @param range
	 * @param point
	 * @return
	 */
	private boolean contains(double range[][], Point point) {

		// Έλεγχος αν το point βρίσκεται εντός του χώρου.
		for (int i = 0; i < size.length; i++) {
			if (!(point.place[i] > range[i][0] && point.place[i] < size[i][1])) {
				// Το σημείο αυτό δεν βρίσκεται στο συγκεκριμμένο εύρος.
				return false;
			}
		}
		return true;
	} // end of contains(double[][],Point)

	/**
	 * @param range
	 * @return
	 */
	private boolean intersect(double range[][]) {
		boolean flag = true;
		for (int i = 0; i < size.length; i++) {
			if (range[i][0] > size[i][1] || range[i][1] < size[i][0]) {
				// Αν το range που μας ενδιαφέρει δεν έχει επαφή με κάνενα σημείο του
				// άξονα τότε είμαστε σίγουροι ότι δε τέμνεται σε κανένα σημείο.
				flag = false;
				break;
			}
		}
		return flag;
	} // end of intersect
} // end of class KTree
