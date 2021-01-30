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
	private Matrix							bias_o;
	private Matrix[]						hiddenBias;
	private Matrix[]						hiddenWeight;
	private double							rate			= 0.50;
	private Matrix							weights_ho;

	/**
	 * @param inputNumber
	 * @param hiddenLayerNumber
	 * @param outputNumber
	 */
	public NeuralNetwork(int inputNumber, int hiddenLayerSynapses,
			int outputNumber ) {
		hiddenBias = new Matrix[1];
		hiddenWeight = new Matrix[1];
		hiddenWeight[0] = new Matrix(hiddenLayerSynapses, inputNumber,true);
		hiddenBias[0] = new Matrix(hiddenLayerSynapses, 1,true);
		weights_ho = new Matrix(outputNumber, hiddenLayerSynapses,true);
		// bias_hi = new Matrix(hiddenLayerNumber, 1);
		bias_o = new Matrix(outputNumber, 1,true);
	}

	public NeuralNetwork(int inputNumber, int hiddenLayerNumber, int outputNumber,
			double errorRate ) {
		this(inputNumber, hiddenLayerNumber, outputNumber);
		rate = errorRate;
	}

	public NeuralNetwork(int inputsNnumber, int hiddenLayerSynapses,
			int hiddenLayerNumber, int outputNumber, double errorRate ) {

		// bias_hi = new Matrix(hiddenLayerSynapses, 1);

		hiddenBias = new Matrix[hiddenLayerNumber];
		hiddenWeight = new Matrix[hiddenLayerNumber];
		hiddenBias[0] = new Matrix(hiddenLayerSynapses, 1,true);
		hiddenWeight[0] = new Matrix(hiddenLayerSynapses, inputsNnumber,true);

		for (int i = 1; i < hiddenLayerNumber; i++) {
			hiddenBias[i] = new Matrix(hiddenLayerSynapses, 1,true);
			hiddenWeight[i] = new Matrix(hiddenLayerSynapses, hiddenLayerSynapses,true);
		}

		weights_ho = new Matrix(outputNumber, hiddenLayerSynapses,true);
		bias_o = new Matrix(outputNumber, 1,true);
		this.rate = errorRate;
		return;
	} // end of constructor(int,int,int,int,double)

	/**
	 * @param inputs
	 * @return
	 */
	public ArrayList<Double> predict(double[] inputs) {
		Matrix input = Matrix.fromArray(inputs);
		Matrix hiddenLayer[] = new Matrix[hiddenWeight.length];
		hiddenLayer[0] = Matrix.multiply(hiddenWeight[0], input);
		hiddenLayer[0].add(hiddenBias[0]);
		hiddenLayer[0].sigmoid();

		for (int i = 0 + 1; i < hiddenWeight.length; i++) {
			hiddenLayer[i] = Matrix.multiply(hiddenWeight[i], hiddenLayer[i - 1]);
			hiddenLayer[i].add(hiddenBias[i]);
			hiddenLayer[i].sigmoid();
		}
		Matrix output = Matrix.multiply(weights_ho,
				hiddenLayer[hiddenWeight.length - 1]);
		output.add(bias_o);
		output.sigmoid();

		return output.toArray();
	} // end of predict(double[])

	public void train(double[] inputs, double[] outputs) {
		Matrix input = Matrix.fromArray(inputs);
		Matrix hiddenLayer[] = new Matrix[hiddenWeight.length];
		hiddenLayer[0] = Matrix.multiply(hiddenWeight[0], input);
		hiddenLayer[0].add(hiddenBias[0]);
		hiddenLayer[0].sigmoid();

		for (int i = 0 + 1; i < hiddenWeight.length; i++) {
			hiddenLayer[i] = Matrix.multiply(hiddenWeight[i], hiddenLayer[i - 1]);
			hiddenLayer[i].add(hiddenBias[i]);
			hiddenLayer[i].sigmoid();
		}
		Matrix output = Matrix.multiply(weights_ho,
				hiddenLayer[hiddenWeight.length - 1]);
		output.add(bias_o);
		output.sigmoid();

		// Ρύθμιση των weights_ho και bias_o
		Matrix target = Matrix.fromArray(outputs);
		Matrix error = Matrix.subtract(target, output);
		
		Matrix gradient = output.dsigmoid();
		gradient.multiply(error);
		gradient.multiply(this.rate);

		Matrix hidden_T = Matrix.transpose(hiddenLayer[hiddenLayer.length - 1]);
		Matrix who_delta = Matrix.multiply(gradient, hidden_T);

		weights_ho.add(who_delta);
		bias_o.add(gradient);

		int index = hiddenLayer.length - 1;
		Matrix who_T = Matrix.transpose(weights_ho);
		Matrix hidden_errors = Matrix.multiply(who_T, error);

		Matrix h_gradient = hiddenLayer[index].dsigmoid();
		h_gradient.multiply(hidden_errors);
		h_gradient.multiply(this.rate);

		Matrix i_T = Matrix.transpose(hiddenLayer[index - 1]);
		Matrix wih_delta = Matrix.multiply(h_gradient, i_T);

		hiddenWeight[index].add(wih_delta);
		hiddenBias[index].add(h_gradient);
		// -----------------------------------------
		for (index = hiddenLayer.length - 2; index > 0; index--) {
			
			
			
			who_T = Matrix.transpose(hiddenWeight[index + 1]);
			hidden_errors = Matrix.multiply(who_T, hidden_errors);
			
			h_gradient = hiddenLayer[index].dsigmoid();
			h_gradient.multiply(hidden_errors);
			h_gradient.multiply(rate);

			i_T = Matrix.transpose(hiddenLayer[index - 1]);
			wih_delta = Matrix.multiply(h_gradient, i_T);

			hiddenWeight[index].add(wih_delta);
			hiddenBias[index].add(h_gradient);
		}
		// -------------------------------------------
		// index--;
		who_T = Matrix.transpose(hiddenWeight[index + 1]);
		hidden_errors = Matrix.multiply(who_T, hidden_errors);
		h_gradient = hiddenLayer[index].dsigmoid();
		h_gradient.multiply(hidden_errors);
		h_gradient.multiply(rate);

		i_T = Matrix.transpose(input);
		wih_delta = Matrix.multiply(h_gradient, i_T);

		hiddenWeight[index].add(wih_delta);
		hiddenBias[index].add(h_gradient);
	}

} // end of class NeuralNetwork
