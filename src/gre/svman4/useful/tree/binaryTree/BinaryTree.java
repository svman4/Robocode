package gre.svman4.useful.tree.binaryTree;

public class BinaryTree<T> {
	private Node<T> root;

	public BinaryTree() {
		root = new Node<T>();
	} // end of constructor()

	public T find(double value) {
		Node<T> node = root.contains(value);
		if (node!=null)
			return node.getData();
		return null;
	} // end of find(double)

	/**
	 * τροποποιεί το δέντρο ώστε να είναι ισόποσα ισορρόπημενο.
	 */
	public void balance() {
		return;
	}

	public void delete(double value) {
		root=root.delete( value);
		return ;
		
	}

	public void insert(double value, T data) {
		root.insert(value, data);
	} // end of insert(double,T)
} // end of class BinaryTreee
