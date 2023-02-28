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
class KTreeNode {
	/**
	 * Οι διαστάσεις του χώρου.
	 */
	private double[][]	size;
	private Point[]			points;
	private boolean			divided							= false;

	/** O αριθμός των σημείων που υπάρχουν από το συγκεκριμμένο κόμβο και κάτω. */
	private long				pointCounter				= 0;
	int									depthOfTreeHere			= 0;
	private int					divideSegmentCount	= 2;

	private KTreeNode		child[]							= null;

	/**
	 * @param size
	 * @param capacity
	 */
	public KTreeNode(double[][] size, int capacity, int depthOfTreeHere,
			int divideSegmentCount ) {
		if (size == null) {
			System.err.println("Error on size parameter.");
			return;
		}
		if ((capacity <= 0)) {
			System.err.println("capacity must be positive and no zero.");
		}
		this.divideSegmentCount = divideSegmentCount;
		this.depthOfTreeHere = depthOfTreeHere % size.length;

		this.size = size;

		points = new Point[capacity];
		return;
	} // end of constructor()

	public boolean insert(Point point) {
		int capacity = points.length;
		double pointPlace[] = point.place;
		if (pointPlace.length != size.length) {
			System.out.println("Error on dimensions of point");
		}

		// Έλεγχος αν το point βρίσκεται εντός του χώρου.
		for (int i = 0; i < size.length; i++) {
			if (!(pointPlace[i] > size[i][0] && pointPlace[i] <= size[i][1])) {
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
			this.pointCounter++;
			return true;
		}
		// Αφού φτάσει εδώ σημαίνει πως ο κόμβος είναι γεμάτος
		if (!this.divided) {
			subdivide();
			this.divided = true;
		}
		boolean insertState = false;
		for (KTreeNode node : this.child) {
			insertState = node.insert(point);
			if (insertState == true) {
				break;
			}
		}
		if (insertState) {
			pointCounter++;
		}
		return insertState;
	} // end of insert(Point)

	private void subdivide() {
		// Η διαίρεση γίνεται διαιρώντας τον άξονα που αντιστοιχεί στο
		// depthOfTreeHere.
		// Χωρίζεται σε divideSegmentCount κομμάτια.
		child = new KTreeNode[divideSegmentCount];
		double lowAxeValue = size[depthOfTreeHere][0];
		double maxAxeValue = size[depthOfTreeHere][1];
		double step = (maxAxeValue - lowAxeValue) / divideSegmentCount;

		// System.out.println(
		// "Subdive,depth=" + depthOfTreeHere + " low=" + lowAxeValue + " max=" +
		// maxAxeValue + " step=" + step);
		maxAxeValue = lowAxeValue + step;
		for (int i = 0; i < this.divideSegmentCount; i++) {

			double temp[][] = new double[size.length][2];
			copyArray(size, temp);
			temp[depthOfTreeHere][0] = lowAxeValue;
			temp[depthOfTreeHere][1] = maxAxeValue;
			child[i] = new KTreeNode(temp, this.points.length,
					((depthOfTreeHere + 1) % size.length), divideSegmentCount);

			lowAxeValue += step;
			maxAxeValue += step;
		}
	} // end of subdivide

	private void copyArray(double[][] A, double[][] B) {
		if (A.length != B.length)
			return;
		for (int i = 0; i < A.length; i++) {

			for (int j = 0; j < A[0].length; j++) {
				B[i][j] = A[i][j];
			}
		}
	}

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
			for (KTreeNode node : child) {
				node.query(range, points);
			}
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
			if (!(point.place[i] >= range[i][0] && point.place[i] <= range[i][1])) {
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

	public long getSize() {
		return this.pointCounter;
	} // end of getSize()

	/**
	 * @param points2
	 */
	public void getAll(ArrayList<Point> points2) {
		for (int i = 0; i < points.length; i++) {
			if (points[i] != null) {
				points2.add(points[i]);
			}
		}
		if (this.divided==true) {
			for (int i=0 ; i<child.length ; i++ ) {
				child[i].getAll(points2);
			}
		}
		return;
	}
} // end of class KTree
