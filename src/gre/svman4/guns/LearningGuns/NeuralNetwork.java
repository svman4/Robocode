package gre.svman4.guns.LearningGuns;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Random;

/**
 * A simple Multi-Layer Perceptron (MLP) implementation for Q-learning.
 * It has one hidden layer and uses the ReLU activation function.
 */
public class NeuralNetwork implements Serializable {
    private static final long serialVersionUID = 1L; // For serialization
    private final int inputSize;
    private final int hiddenSize;
    private final int outputSize;

    private final double[][] weights_ih; // Input -> Hidden
    private final double[][] weights_ho; // Hidden -> Output
    private final double[] bias_h;       // Hidden layer bias
    private final double[] bias_o;       // Output layer bias


    private static final double LEARNING_RATE = 0.01;
    private double learningRate=LEARNING_RATE;
    public void setLearningRate(double rate) { 
    	learningRate=rate;
    }
    public int getInputSize() {
    	return inputSize;
    }
    public int getHiddenSize() {
    	return hiddenSize;
    }
    public int getOutputSize() {
    	return outputSize;
    }
    
    public NeuralNetwork(int inputSize, int hiddenSize, int outputSize) {
        this.inputSize = inputSize;
        this.hiddenSize = hiddenSize;
        this.outputSize = outputSize;

        this.weights_ih = new double[inputSize][hiddenSize];
        this.weights_ho = new double[hiddenSize][outputSize];
        this.bias_h = new double[hiddenSize];
        this.bias_o = new double[outputSize];
        

        initializeWeights();
    }
  
    private void initializeWeights() {
        Random r = new Random();
        for (int i = 0; i < inputSize; i++) for (int j = 0; j < hiddenSize; j++) weights_ih[i][j] = r.nextGaussian() * 0.1;
        for (int i = 0; i < hiddenSize; i++) for (int j = 0; j < outputSize; j++) weights_ho[i][j] = r.nextGaussian() * 0.1;
        for (int i = 0; i < hiddenSize; i++) bias_h[i] = 0;
        for (int i = 0; i < outputSize; i++) bias_o[i] = 0;
    }

    public double[] feedForward(double[] state) {
        double[] hidden_raw = new double[hiddenSize];
        for (int j = 0; j < hiddenSize; j++) {
            double sum = 0;
            for (int i = 0; i < inputSize; i++) {
                sum += state[i] * weights_ih[i][j];
            }
            hidden_raw[j] = sum + bias_h[j];
        }
        double[] hidden_activated = relu(hidden_raw);

        double[] output_raw = new double[outputSize];
        for (int j = 0; j < outputSize; j++) {
            double sum = 0;
            for (int i = 0; i < hiddenSize; i++) {
                sum += hidden_activated[i] * weights_ho[i][j];
            }
            output_raw[j] = sum + bias_o[j];
        }
        return output_raw;
    }
    public double[] predict(double[] state) {
        return feedForward(state); // Απλά επιστρέφει τα Q-values
    }
    public int getBestAction(double[] state) {
        double[] qValues = feedForward(state);
        int bestAction = 0;
        for (int i = 1; i < qValues.length; i++) {
            if (qValues[i] > qValues[bestAction]) {
                bestAction = i;
            }
        }
        return bestAction;
    }

    public void backpropagate(double[] state, double[] targetQValues) {
        // --- Forward pass (to get intermediate values) ---
        double[] hidden_raw = new double[hiddenSize];
        for (int j = 0; j < hiddenSize; j++) {
            double sum = 0;
            for (int i = 0; i < inputSize; i++) {
                sum += state[i] * weights_ih[i][j];
            }
            hidden_raw[j] = sum + bias_h[j];
        }
        double[] hidden_activated = relu(hidden_raw);
        double[] predictedQValues = feedForward(state);

        // --- Backward pass ---
        // 1. Calculate output layer error (delta_o)
        double[] delta_o = new double[outputSize];
        for (int i = 0; i < outputSize; i++) {
            delta_o[i] = predictedQValues[i] - targetQValues[i];
//            System.out.printf("%1.3f ",delta_o[i]);
        }
  //      System.out.println();
        // 2. Calculate hidden layer error (delta_h)
        double[] delta_h = new double[hiddenSize];
        for (int i = 0; i < hiddenSize; i++) {
            double error = 0;
            for (int j = 0; j < outputSize; j++) {
                error += delta_o[j] * weights_ho[i][j];
            }
            delta_h[i] = error * reluDerivative(hidden_raw[i]);
        }

        // 3. Update weights and biases
        for (int j = 0; j < outputSize; j++) {
            for (int i = 0; i < hiddenSize; i++) {
            	weights_ho[i][j] -= learningRate * delta_o[j] * hidden_activated[i];
            	
            }
            bias_o[j] -= learningRate * delta_o[j];
        }
        for (int j = 0; j < hiddenSize; j++) {
            for (int i = 0; i < inputSize; i++) {
                weights_ih[i][j] -= learningRate * delta_h[j] * state[i];
            }
            bias_h[j] -= learningRate * delta_h[j];
        }
    }

    private double[] relu(double[] x) {
        double[] result = new double[x.length];
        for (int i = 0; i < x.length; i++) result[i] = Math.max(0, x[i]);
        return result;
    }

    private double reluDerivative(double x) {
        return x > 0 ? 1 : 0;
    }
 // Προσθήκη μεθόδων save/load
    public void save(String filename) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(this);
        }
    }

    public static NeuralNetwork load(String filename) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return (NeuralNetwork) ois.readObject();
        }
    } // end of load

	@Override
	public boolean equals(Object otherNN) {
		NeuralNetwork nn=(NeuralNetwork) otherNN;
		if (getInputSize()!=nn.getInputSize()) {
			return false;
		}
		if (getHiddenSize()!=nn.getHiddenSize()) {
			return false;
		}
		if (getOutputSize()!=nn.getOutputSize()) {
			return false;
		}
		return true;
	} // end of equals
  
} // end of class NeuralNetwork