package gre.svman4.leonidas;

public class TimeKeeper {
	long start;
	long end;
	private double averageDiff = 0;
	long counter = 1;

	public void start() {
		start = System.nanoTime();

	}

	public void stop(boolean saveflag) {
		end = System.nanoTime();
		if (saveflag) {
			save();
		}
	}

	public void save() {
		if (start == 0 || end == 0) {
			return;
		}
		double diff = (end - start) / 1_000_000.0;
		averageDiff = rollingAvg(averageDiff, diff, counter, 1);
		if (counter < 200) {
			counter++;

		}
	}

	private double rollingAvg(double currentValue, double newValue, double n, double weighting) {
		return (currentValue * n + newValue * weighting) / (n + weighting);
	}

	public void show() {
		System.out.printf("Run need %.3fms\n",averageDiff); 

	}

}
