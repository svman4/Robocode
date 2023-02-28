package gre.svman4.useful.kTree;

import java.util.ArrayList;

public class KTree {
    private KTreeNode rootNode;

    /**
     *
     * @param limit
     * @param sizePerNode
     */
    public KTree(double[][] limit, int sizePerNode) {
        int depthOfTreeHere = 0;
        int divideSegmentCount = 4;
        rootNode = new KTreeNode(limit, sizePerNode, depthOfTreeHere, divideSegmentCount);
    } // end of constructor)

    public boolean insert(Point point) {
        if (rootNode != null) {
            return rootNode.insert(point);
        }
        return false;
    } // end of insert(Point)

    public void query(double[][] place, ArrayList<Point> points) {
        rootNode.query(place, points);
    }

    public long getSize() {
        return rootNode.getSize();
    }

		/**
		 * @param points
		 */
		public void getAll(ArrayList<Point> points) {
			rootNode.getAll(points);
		}

} // end of class KTree
