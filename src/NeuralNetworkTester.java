import java.util.List;
import gre.svman4.useful.NeuralNetwork;

/**
 * This class tests the NeuralNetwork implementation by training it to solve the XOR problem.
 * It initializes a network, trains it over a number of epochs, and prints its progress
 * and final predictions.
 *
 * @author Manos Gerakianakis
 */
class NeuralNetworkTester {

	// --- Constants for Neural Network Configuration ---
	private static final int INPUT_NODES = 2;
	private static final int HIDDEN_LAYER_NEURONS = 20;
	private static final int HIDDEN_LAYERS = 3;
	private static final int OUTPUT_NODES = 1;
	private static final double LEARNING_RATE = 0.75;

	// --- Constants for Training ---
	private static final int TRAINING_EPOCHS = 5_000_000;
	private static final int REPORTING_INTERVAL = 10_000;

	// --- Training Data for XOR problem ---
	private static final double[][] INPUT_DATA = { { 0, 0 }, { 1, 0 }, { 0, 1 }, { 1, 1 } };
	private static final double[][] EXPECTED_OUTPUTS = { { 0 }, { 1 }, { 1 }, { 0 } };

	public static void main(String arg[]) {
		NeuralNetwork network = new NeuralNetwork(
				INPUT_NODES,
				HIDDEN_LAYER_NEURONS,
				HIDDEN_LAYERS,
				OUTPUT_NODES,
				LEARNING_RATE);

		System.out.println("--- Predictions Before Training ---");
		printPredictions(network, INPUT_DATA);

		// --- Training Loop ---
		for (int i = 0; i < TRAINING_EPOCHS; i++) {
			for (int j = 0; j < INPUT_DATA.length; j++) {
				network.train(INPUT_DATA[j], EXPECTED_OUTPUTS[j]);
			}

			// Report progress at specified intervals
			if ((i + 1) % REPORTING_INTERVAL == 0) {
				System.out.printf("---------- Epoch %9d ------------------------\n", i + 1);
				printPredictions(network, INPUT_DATA);
			}
		}

		System.out.println("--- Predictions After Training ---");
		printPredictions(network, INPUT_DATA);
	}

	/**
	 * Helper method to print the network's predictions for a given set of inputs.
	 */
	private static void printPredictions(NeuralNetwork network, double[][] inputs) {
		for (double[] inputVector : inputs) {
			List<Double> output = network.predict(inputVector);
			System.out.printf("%.0f, %.0f ---> %s\n", inputVector[0], inputVector[1], output.toString());
		}
		System.out.println("----------------------------------");
	}
}
