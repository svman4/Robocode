package gre.svman4.guns.LearningGuns.nn;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Random;

/**
 * A simple Multi-Layer Perceptron (MLP) implementation.
 * This neural network can have a variable number of hidden layers and uses the ReLU activation function for hidden layers.
 * It is designed for use in a Q-learning context, predicting Q-values for a given state.
 * The network is serializable, allowing its state to be saved and loaded.
 */
public class NeuralNetwork implements Serializable {
    private static final long serialVersionUID = 1L; // For serialization
    private final int inputSize;
    private final int[] hiddenSizes;
    private final int outputSize;
    private final int numLayers;

    // weights[layer][input_node_index][output_node_index]
    private final double[][][] weights;
    // biases[layer][output_node_index]
    private final double[][] biases;


    private static final double LEARNING_RATE = 0.01;
    private double learningRate = LEARNING_RATE;

    /**
     * Sets the learning rate for the backpropagation algorithm.
     * @param rate The new learning rate.
     */
    public void setLearningRate(double rate) {
        learningRate = rate;
    }

    /**
     * @return The number of input neurons.
     */
    public int getInputSize() {
        return inputSize;
    }

    /**
     * @return An array containing the size of each hidden layer.
     */
    public int[] getHiddenSizes() {
        return hiddenSizes;
    }

    /**
     * @return The number of output neurons.
     */
    public int getOutputSize() {
        return outputSize;
    }

    /**
     * Constructs a new Neural Network.
     *
     * @param inputSize   The number of neurons in the input layer.
     * @param outputSize  The number of neurons in the output layer.
     * @param hiddenSizes A varargs array specifying the number of neurons in each hidden layer.
     *                    For example, `new NeuralNetwork(10, 2, 15, 10)` creates a network with
     *                    one input layer of 10 neurons, two hidden layers of 15 and 10 neurons,
     *                    and one output layer of 2 neurons.
     */
    public NeuralNetwork(int inputSize, int outputSize, int... hiddenSizes) {
        this.inputSize = inputSize;
        this.hiddenSizes = hiddenSizes;
        this.outputSize = outputSize;
        this.numLayers = hiddenSizes.length + 1; // Number of hidden layers + the output layer

        this.weights = new double[numLayers][][];
        this.biases = new double[numLayers][];

        // Create an array to hold the size of each layer, from input to output
        int[] layerSizes = new int[numLayers + 1];
        layerSizes[0] = inputSize;
        System.arraycopy(hiddenSizes, 0, layerSizes, 1, hiddenSizes.length);
        layerSizes[numLayers] = outputSize;

        // Initialize the weights and biases arrays for each layer transition
        for (int i = 0; i < numLayers; i++) {
            weights[i] = new double[layerSizes[i]][layerSizes[i + 1]];
            biases[i] = new double[layerSizes[i + 1]];
        }

        initializeWeights();
    }

    @Override
	public boolean equals(Object secNN) {
    	NeuralNetwork sec=(NeuralNetwork) secNN;
    	if (this.getInputSize()!=sec.getInputSize()) 
    		return false;
    	if (this.getOutputSize()!=sec.getOutputSize())
    		return false;
    	if (this.getHiddenSizes().length!=sec.getHiddenSizes().length) 
    		return false;
    	return true;
	} // end of equals

	/**
     * Initializes the weights with small random values (Gaussian distribution) and biases to zero.
     * This helps break symmetry and prevents neurons from learning the same features.
     */
    private void initializeWeights() {
        Random r = new Random();
        for (int i = 0; i < numLayers; i++) {
            // Initialize weights for the connection between layer i and i+1
            for (int j = 0; j < weights[i].length; j++) {
                for (int k = 0; k < weights[i][j].length; k++) {
                    weights[i][j][k] = r.nextGaussian() * 0.1; // Small random values
                }
            }
            // Initialize biases for layer i+1
            for (int j = 0; j < biases[i].length; j++) {
                biases[i][j] = 0; // Biases start at 0
            }
        }
    }

    /**
     * Performs a forward pass through the network to compute the output for a given input state.
     *
     * @param state The input vector (e.g., game state).
     * @return The output vector (e.g., Q-values for each action).
     */
    public double[] feedForward(double[] state) {
        double[] currentActivations = state;
        // Iterate through each layer, from input to output
        for (int i = 0; i < numLayers; i++) {
            int currentInputSize = weights[i].length;
            int currentOutputSize = weights[i][0].length;
            double[] nextRaw = new double[currentOutputSize];

            // Calculate the weighted sum for each neuron in the next layer
            for (int j = 0; j < currentOutputSize; j++) {
                double sum = 0;
                for (int k = 0; k < currentInputSize; k++) {
                    sum += currentActivations[k] * weights[i][k][j];
                }
                nextRaw[j] = sum + biases[i][j];
            }

            // Apply activation function
            if (i < numLayers - 1) { // Apply ReLU to hidden layers
                currentActivations = relu(nextRaw);
            } else { // No activation on the output layer (linear output for Q-values)
                currentActivations = nextRaw;
            }
        }
        return currentActivations;
    }

    /**
     * Predicts the Q-values for a given state. This is an alias for feedForward.
     *
     * @param state The input state.
     * @return The predicted Q-values.
     */
    public double[] predict(double[] state) {
        return feedForward(state);
    }

    /**
     * Selects the best action by finding the index of the maximum Q-value.
     *
     * @param state The current state.
     * @return The index of the best action to take.
     */
    public int getBestAction(double[] state) {
        double[] qValues = predict(state);
        int bestAction = 0;
        for (int i = 1; i < qValues.length; i++) {
            if (qValues[i] > qValues[bestAction]) {
                bestAction = i;
            }
        }
        return bestAction;
    }

    /**
     * Trains the network using backpropagation.
     * It adjusts weights and biases to minimize the difference between the predicted Q-values and the target Q-values.
     *
     * @param state         The input state for which the prediction was made.
     * @param targetQValues The target Q-values (usually calculated from the Bellman equation).
     */
    public void backpropagate(double[] state, double[] targetQValues) {
        // --- 1. Forward pass: Execute a forward pass to store intermediate values (activations and raw outputs) ---
        double[][] raw_outputs = new double[numLayers][]; // z values (before activation)
        double[][] activations = new double[numLayers + 1][]; // a values (after activation)
        activations[0] = state; // Activations of layer 0 are the input state

        double[] currentActivations = state;
        for (int i = 0; i < numLayers; i++) {
            int currentInputSize = weights[i].length;
            int currentOutputSize = weights[i][0].length;
            double[] nextRaw = new double[currentOutputSize];
            for (int j = 0; j < currentOutputSize; j++) {
                double sum = 0;
                for (int k = 0; k < currentInputSize; k++) {
                    sum += currentActivations[k] * weights[i][k][j];
                }
                nextRaw[j] = sum + biases[i][j];
            }
            raw_outputs[i] = nextRaw;

            if (i < numLayers - 1) { // Hidden layer
                currentActivations = relu(nextRaw);
            } else { // Output layer
                currentActivations = nextRaw;
            }
            activations[i + 1] = currentActivations;
        }
        double[] predictedQValues = activations[numLayers];

        // --- 2. Backward pass: Calculate the error (delta) for each layer, starting from the output ---
        double[][] deltas = new double[numLayers][];

        // Calculate output layer error (delta_L). For MSE loss, it's (prediction - target).
        double[] delta_L = new double[outputSize];
        for (int i = 0; i < outputSize; i++) {
            delta_L[i] = predictedQValues[i] - targetQValues[i];
        }
        deltas[numLayers - 1] = delta_L;

        // Calculate hidden layer errors by propagating the error backward (from layer L-1 to 1)
        for (int i = numLayers - 2; i >= 0; i--) {
            int fromSize = weights[i + 1].length; // Size of current hidden layer (i+1)
            int toSize = weights[i + 1][0].length;   // Size of the next layer (i+2)
            deltas[i] = new double[fromSize];
            for (int j = 0; j < fromSize; j++) { // For each neuron in the current hidden layer
                double error = 0;
                // Sum the weighted errors from the next layer
                for (int k = 0; k < toSize; k++) {
                    error += deltas[i + 1][k] * weights[i + 1][j][k];
                }
                // The delta for this neuron is error * g'(z) where g is the activation function
                deltas[i][j] = error * reluDerivative(raw_outputs[i][j]);
            }
        }

        // --- 3. Update weights and biases using the calculated deltas ---
        for (int i = 0; i < numLayers; i++) {
            int fromSize = weights[i].length; // Input size to this layer
            int toSize = weights[i][0].length;   // Output size from this layer
            for (int j = 0; j < toSize; j++) { // For each output neuron
                for (int k = 0; k < fromSize; k++) { // For each input neuron
                    // Gradient for weight w_kj is delta_j * activation_k
                    weights[i][k][j] -= learningRate * deltas[i][j] * activations[i][k];
                }
                // Gradient for bias b_j is just delta_j
                biases[i][j] -= learningRate * deltas[i][j];
            }
        }
    }

    /**
     * The Rectified Linear Unit (ReLU) activation function.
     * @param x The input vector.
     * @return A new vector with ReLU applied element-wise. Returns max(0, x_i) for each element.
     */
    private double[] relu(double[] x) {
        double[] result = new double[x.length];
        for (int i = 0; i < x.length; i++) result[i] = Math.max(0, x[i]);
        return result;
    }

    /**
     * The derivative of the ReLU function.
     * @param x The input value.
     * @return 1 if x > 0, and 0 otherwise.
     */
    private double reluDerivative(double x) {
        return x > 0 ? 1 : 0;
    }

    /**
     * Saves the current state of the neural network to a file.
     * @param filename The name of the file to save to.
     * @throws IOException If an I/O error occurs during writing.
     */
    public void save(String filename) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(this);
        }
    }

    /**
     * Loads a neural network from a file.
     * @param filename The name of the file to load from.
     * @return A new NeuralNetwork instance loaded from the file.
     * @throws IOException If an I/O error occurs during reading.
     * @throws ClassNotFoundException If the class of the serialized object cannot be found.
     */
    public static NeuralNetwork load(String filename) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return (NeuralNetwork) ois.readObject();
        }
    } 
} // end of class
