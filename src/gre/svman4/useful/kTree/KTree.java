/**
 * 30 Ιαν 2021 - 7:26:13 μ.μ.
 * 
 */
package gre.svman4.useful.kTree;

import java.util.ArrayList;

/**
 * @author Manos Gerakianakis
 *
 */
public class KTree {
	/**
	 * Οι διαστάσεις του χώρου.
	 */
	private double[][]	size;
	/**
	 * Η χωρητικότητα κόμβου.
	 */
	private int					capacity;
	private Point[]			points;
	private boolean			divided	= false;
	private KTree				se ,sw ,ne ,nw;

	public KTree(double[] size, int capacity ) {
		if (size == null || size.length != 2) {
			System.out.println("size length must be 2.");
			return;
		}
		if (!(capacity > 0)) {
			System.out.println("capacity must be positive and no zero.");
		}
		this.size = new double[size.length][2];
		for (int i = 0; i < size.length; i++) {
			this.size[i][0] = 0;
			this.size[i][1] = size[i];
		}
		this.capacity = capacity;
		points = new Point[capacity];

	} // end of constuctor(double[],int)

	/**
	 * @param tempSize
	 * @param capacity2
	 */
	public KTree(double[][] tempSize, int capacity ) {
		this.size = tempSize;
		this.capacity = capacity;
		points = new Point[capacity];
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
		return (ne.insert(point) || nw.insert(point) || se.insert(point)
				|| sw.insert(point));
	}

	/**
	 * 
	 */
	private void subdivide() {
		double tempSize[][];
		tempSize = new double[size.length][2];
		tempSize[0][0] = size[0][0];
		tempSize[0][1] = size[0][1] / 2;
		tempSize[1][0] = size[1][0];
		tempSize[1][1] = size[1][1] / 2;
		ne = new KTree(tempSize, capacity);

		tempSize = new double[size.length][2];
		tempSize[0][0] = size[0][1] / 2;
		tempSize[0][1] = size[0][1];
		tempSize[1][0] = size[1][0];
		tempSize[1][1] = size[1][1] / 2;
		nw = new KTree(tempSize, capacity);

		tempSize = new double[size.length][2];
		tempSize[0][0] = size[0][0];
		tempSize[0][1] = size[0][1] / 2;
		tempSize[1][0] = size[1][1] / 2;
		tempSize[1][1] = size[1][1];
		se = new KTree(tempSize, capacity);

		tempSize = new double[size.length][2];
		tempSize[0][0] = size[0][1]/2;
		tempSize[0][1] = size[0][1] ;
		tempSize[1][0] = size[1][1] / 2;
		tempSize[1][1] = size[1][1];
		sw = new KTree(tempSize, capacity);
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
			this.ne.query(range, points);
			this.nw.query(range, points);
			this.se.query(range, points);
			this.sw.query(range, points);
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
		// boolean result1;
		// if ((range[0][0] > size[0][1] || range[0][1] < size[0][0])
		// || (range[1][0] > size[1][1] || range[1][1] < size[1][0])) {
		// result1 = false;
		// } else {
		// result1 = true;
		// }
		// boolean noIntersect = (range[0][0] > size[0][1] || range[0][1] <
		// size[0][0]
		// || range[1][0] > size[1][1] || range[1][1] < size[1][0]);
		// boolean result = !noIntersect;
		// if (flag == result) {
		// flag = flag;
		// } else
		// result = result;
		// return result;
		return flag;

	} // end of intersect
} // end of class KTree
