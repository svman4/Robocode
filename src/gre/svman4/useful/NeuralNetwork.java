/**
 * 23 Ιαν 2021 - 4:27:30 μ.μ.
 * 
 */
package gre.svman4.useful;

import java.util.ArrayList;
import gre.svman4.useful.Math.Matrix;

/**
 * @author Manos Gerakianakis
 *
 */
public class NeuralNetwork {
	public static final double	MAX_VALUE	= 1.0;
	public static final double	MIN_VALUE	= -1.0;
	private double							rate			= 0.50;
	private Matrix							weights_ih;
	private Matrix							weights_ho;
	private Matrix							bias_h;
	private Matrix							bias_o;

	/**
	 * @param inputNumber
	 * @param hiddenLayerNumber
	 * @param outputNumber
	 */
	public NeuralNetwork(int inputNumber, int hiddenLayerNumber,
			int outputNumber ) {
		weights_ih = new Matrix(hiddenLayerNumber, inputNumber);
		weights_ho = new Matrix(outputNumber, hiddenLayerNumber);
		bias_h = new Matrix(hiddenLayerNumber, 1);
		bias_o = new Matrix(outputNumber, 1);
	}

	public NeuralNetwork(int inputNumber, int hiddenLayerNumber, int outputNumber,
			double errorRate ) {
		this(inputNumber, hiddenLayerNumber, outputNumber);
		rate = errorRate;
	}

	/**
	 * @param inputs
	 * @return
	 */
	public ArrayList<Double> predict(double[] inputs) {
		Matrix input = Matrix.fromArray(inputs);
		Matrix hidden = Matrix.multiply(weights_ih, input);
		hidden.add(bias_h);
		hidden.sigmoid();
		
		Matrix output = Matrix.multiply(weights_ho,hidden);
		output.add(bias_o);
		output.sigmoid();
		
		return output.toArray();
	} // end of predict(double[])

	/**
	 * @param inputs
	 * @param outputs
	 */
	public void train(double[] inputs, double[] outputs) {
		Matrix input = Matrix.fromArray(inputs);
		Matrix hidden = Matrix.multiply(weights_ih, input);
		hidden.add(bias_h);
		hidden.sigmoid();
		
		Matrix output = Matrix.multiply(weights_ho,hidden);
		output.add(bias_o);
		output.sigmoid();
		
		Matrix target = Matrix.fromArray(outputs);
		
		Matrix error = Matrix.subtract(target, output);
		Matrix gradient = output.dsigmoid();
		gradient.multiply(error);
		gradient.multiply(this.rate);
		
		Matrix hidden_T = Matrix.transpose(hidden);
		Matrix who_delta =  Matrix.multiply(gradient, hidden_T);
		
		weights_ho.add(who_delta);
		bias_o.add(gradient);
		
		Matrix who_T = Matrix.transpose(weights_ho);
		Matrix hidden_errors = Matrix.multiply(who_T, error);
		
		Matrix h_gradient = hidden.dsigmoid();
		h_gradient.multiply(hidden_errors);
		h_gradient.multiply(this.rate);
		
		Matrix i_T = Matrix.transpose(input);
		Matrix wih_delta = Matrix.multiply(h_gradient, i_T);
		
		weights_ih.add(wih_delta);
		bias_h.add(h_gradient);
	}

} // end of class NeuralNetwork
