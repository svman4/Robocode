package gre.svman4.useful.tree.binaryTree;

public class Node<T> {
	private T data;
	private double value;
	private Node<T> left;
	private Node<T> right;

	public Node<T> contains(double com) {
		if (value == com)
			return this;
		else if (com < value) {
			if (left == null) {
				return null;
			}
			return left.contains(com);
		} else {
			if (right == null)
				return null;
			return right.contains(com);
		}
	} // end of contains(double)

	public void insert(double value, T data) {
		if (this.data == null) {
			this.value = value;
			this.data = data;
			return;
		}

		if (value < this.value) {
			if (left == null) {
				left = new Node<T>();
			}
			left.insert(value, data);
		} else {
			if (right == null) {
				right = new Node<T>();
			}
			right.insert(value, data);
		}
	} // end of insert(double,UserData)

	public T getData() {
		return data;
	} // end of getData()

	private Node<T> findSmallestValue() {
		if (left == null) {
			return this;
		} else
			return left.findSmallestValue();
	}

	public Node<T> delete( double value) {
//		if (current == null) {
//			return null;
//		}
		if (value < this.value) {
			this.left = left.delete( value);// deleteRecursive(this.left, value);
			return this;
		}
		if (value > this.value) {
			this.right = right.delete( value);// deleteRecursive(this.right, value);
			return this;
		}
		// Αν η τιμή που δίνεται είναι η τιμή του this τότε.....
		if (this.left == null && this.right == null) {
			// Αν δεν έχει παιδιά.
			return null;
		}
		if (left == null) {
			// αν δεν υπάρχει αριστερό, τότε επιστρέφει το δεξί
			return right;
		}
		if (right == null) {
			// Αν δεν υπάρχει δεξί τότε επιστρέφει το αριστερό.
			return left;
		}
		// Μας απομένει η περίπτωση να υπάρχουν και τα δύο παιδιά.
		Node<T> smallestValue = right.findSmallestValue();
		this.value = smallestValue.value;
		this.data = smallestValue.data;
		this.right = right.delete( smallestValue.value);
		return this;
	}

} // end of class Binary Tree
