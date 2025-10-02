package gre.svman4.guns.LearningGuns.nn;

import java.io.IOException;

public class NeuralNetworkExample {
    public static void main(String[] args) {
        // Create network
        NeuralNetwork nn = new NeuralNetwork(2, 4, 1);
        
        // Training data (XOR problem)
        double[][] inputs = {{0, 0}, {0, 1}, {1, 0}, {1, 1}};
        double[][] targets = {{0}, {1}, {1}, {0}};
        System.out.println("Before training");
        // Test
        for (double[] input : inputs) {
            double[] output = nn.feedForward(input);
            System.out.printf("%.1f XOR %.1f = %.4f\n", input[0], input[1], output[0]);
        }
        // Train
        for (int epoch = 0; epoch < 10000; epoch++) {
            for (int i = 0; i < inputs.length; i++) {
                nn.backpropagate(inputs[i], targets[i]);
            }
        }
        System.out.println("____________\n After training");
        // Test
        for (double[] input : inputs) {
            double[] output = nn.feedForward(input);
            System.out.printf("%.1f XOR %.1f = %.4f\n", input[0], input[1], output[0]);
        }
        
        // Save model
        try {
            nn.save("xor_model.nn");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}