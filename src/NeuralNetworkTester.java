import java.util.List;
import gre.svman4.useful.NeuralNetwork;

/**
 * 25 Ιαν 2021 - 5:26:28 μ.μ.
 * 
 */

/**
 * @author Manos Gerakianakis
 *
 */
class NeuralNetworkTester {

	/**
	 * @throws java.lang.Exception
	 */
	static double[][]	X	= { { 0, 0 }, { 1, 0 }, { 0, 1 }, { 1, 1 } };
	static double[][]	Y	= { { 0 },    { 1 },    { 1 },    { 0 } };

	public static void main(String arg[]) {
		NeuralNetwork network = new NeuralNetwork(2, 10, 1,0.5);
		double[][] input1 = { { 0, 0 }, { 0, 1 }, { 1, 0 }, { 1, 1 } };
		List<Double> output;
		for (double d[] : input1) {
			output = network.predict(d);
			System.out.println(output.toString());
		}

		for (int i = 0; i < 5000; i++) {
			for (int j = 0; j < X.length; j++) {
				network.train(X[j], Y[j]);
			}
			
			for (double d[] : input1) {
				output = network.predict(d);
				System.out.println((i+1)+"--> " +output.toString());
			}
		}
		double[][] input = { { 0, 0 }, { 0, 1 }, { 1, 0 }, { 1, 1 } };
		for (double d[] : input) {
			output = network.predict(d);
			System.out.println(output.toString());
		}
	}

}
