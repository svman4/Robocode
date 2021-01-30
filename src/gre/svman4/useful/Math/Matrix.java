/**
 * 23 Ιαν 2021 - 8:33:30 μ.μ.
 * 
 */
package gre.svman4.useful.Math;

import java.util.ArrayList;

/**
 * @author Manos Gerakianakis
 *
 */
public class Matrix {
	/**
	 * @param inputs
	 * @return
	 */
	public static Matrix fromArray(double[] input) {
		Matrix temp = new Matrix(input.length, 1,false);
		for (int i = 0; i < input.length; i++) {
			temp.data[i][0] = input[i];
		}
		return temp;
	} // end of static fromArray(double[])

	/**
	 * @param weights_ih
	 * @param input
	 * @return
	 */
	public static Matrix multiply(Matrix a, Matrix b) {
		Matrix temp = new Matrix(a.rows, b.cols,false);
		for (int i = 0; i < temp.rows; i++) {
			for (int j = 0; j < temp.cols; j++) {
				double sum = 0;
				for (int k = 0; k < a.cols; k++) {
					sum += a.data[i][k] * b.data[k][j];
				}
				temp.data[i][j] = sum;
			}
		}
		return temp;
	} // end of multiply(Matrix,Matrix)
	
	public static Matrix subtract(Matrix a, Matrix b) {
		Matrix temp = new Matrix(a.rows, a.cols,false);
		for (int i = 0; i < a.rows; i++) {
			for (int j = 0; j < a.cols; j++) {
				temp.data[i][j] = a.data[i][j] - b.data[i][j];
			}
		}
		return temp;
	}
	public static Matrix transpose(Matrix a) {
		Matrix temp = new Matrix(a.cols, a.rows,false);
		for (int i = 0; i < a.rows; i++) {
			for (int j = 0; j < a.cols; j++) {
				temp.data[j][i] = a.data[i][j];
			}
		}
		return temp;
	}

	double	data[][];

	int			rows ,cols;

	public Matrix(int rows, int cols, boolean insertRandomData ) {
		data = new double[rows][cols];
		this.rows = rows;
		this.cols = cols;
		if (insertRandomData) {
			for (int i = 0; i < rows; i++) {
				for (int j = 0; j < cols; j++) {
	data[i][j] = Math.random() * 2 - 1;
//					data[i][j] = 0.5;
			}
		}
		}
		return;
	} // end of constructor(int,int)

	/**
	 * @param bias_h
	 * @throws Exception
	 */
	public void add(Matrix a) {
		if (cols != a.cols || rows != a.rows) {
			System.out.println("Illegal format of two matrixes.");
			return;
		}
		for (int i = 0; i < rows; i++) {
			for (int j = 0; j < cols; j++) {
				data[i][j] += a.data[i][j];
			}
		}
	} // end of add(Matrix)

	public Matrix dsigmoid() {
		Matrix temp = new Matrix(rows, cols,false);
		for (int i = 0; i < rows; i++) {
			for (int j = 0; j < cols; j++)
				temp.data[i][j] = this.data[i][j] * (1 - this.data[i][j]);
		}
		return temp;

	}

	public void multiply(double a) {
		for (int i = 0; i < rows; i++) {
			for (int j = 0; j < cols; j++) {
				this.data[i][j] *= a;
			}
		}

	}
	
	public void add(int scaler)
	{
		for(int i=0;i<rows;i++)
		{
			for(int j=0;j<cols;j++)
			{
				this.data[i][j]+=scaler;
			}
			
		}
	}
	public void multiply(Matrix a) {
		for (int i = 0; i < a.rows; i++) {
			for (int j = 0; j < a.cols; j++) {
				this.data[i][j] *= a.data[i][j];
			}
		}

	}

	/**
	 * 
	 */
	public void sigmoid() {
		for(int i=0;i<rows;i++)
		{
			for(int j=0;j<cols;j++)
				this.data[i][j] = 1/(1+Math.exp(-this.data[i][j])); 
		}
		
	}

	/**
	 * @return
	 */
	public ArrayList<Double> toArray() {
		ArrayList<Double> temp = new ArrayList<Double>();
		for (int i = 0; i < rows; i++) {
			for (int j = 0; j < cols; j++) {
				temp.add(data[i][j]);
			}
		}
		return temp;
	}

	@Override
	public String toString() {
		StringBuffer buf=new StringBuffer();
		for (int i= 0 ; i <rows ; i++ ) {
			for (int j=0 ; j<cols ; j++ ) {
				buf.append(data[i][j]+" ");
			}
		}
		return buf.toString();
	}
} // end of class
