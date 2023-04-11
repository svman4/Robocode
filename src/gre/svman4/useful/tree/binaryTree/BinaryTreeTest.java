package gre.svman4.useful.tree.binaryTree;

import static org.junit.jupiter.api.Assertions.*;

class BinaryTreeTest {

	@org.junit.jupiter.api.Test
	void testFind() {
		BinaryTree<String> temp = createTestTree();
		assertTrue(temp.find(2).equalsIgnoreCase("Sofia"));
	} // end of testFind

	@org.junit.jupiter.api.Test
	void testDelete() {

		BinaryTree<String> temp = createTestTree();
		temp.delete(3);
		String answer = temp.find(3);
		assert (answer == null);
	}

	private BinaryTree<String> createTestTree() {
		BinaryTree<String> temp = new BinaryTree<String>();
		temp.insert(1, "manos");
		temp.insert(2, "Sofia");
		temp.insert(3, "Giorgos");
		temp.insert(4, "Xristos");
		temp.insert(2.9, "2.9");
		temp.insert(1.3, "Antonis");
		return temp;
	}

}
