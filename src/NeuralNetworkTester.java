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
	static double[][]	Y	= { { 0 }, { 1 }, { 1 }, { 0 } };

	public static void main(String arg[]) {
		int inputsNumber = 2;
		int layerNeuron = 20;
		int layer =3;
		int outputs = 1;
		double rate = 0.75;
		NeuralNetwork network = new NeuralNetwork(inputsNumber, layerNeuron, layer,
				outputs, rate);
		
		List<Double> output;
		for (double d[] : X) {
			output = network.predict(d);
			System.out.println(d[0]+","+d[1]+"--->"+output.toString());
		}

		for (int i = 0; i < 5000000; i++) {
			for (int j = 0; j < X.length; j++) {
				network.train(X[j], Y[j]);
			}
			if (i % 10000 == 0) {


				System.out.printf("---------- %9d ------------------------\n",i);
				
				for (double d[] : X) {
					output = network.predict(d);
					System.out.println(d[0]+","+d[1]+"--->"+output.toString());
				}
			}

			// for (double d[] : input1) {
			// output = network.predict(d);
			// System.out.println((i+1)+"--> " +output.toString());
			// }
		}
		double[][] input = { { 0, 0 }, { 0, 1 }, { 1, 0 }, { 1, 1 } };
		System.out.println("----------------------------------");
		for (double d[] : input) {
			output = network.predict(d);
			System.out.println(output.toString());
		}
	}

}
