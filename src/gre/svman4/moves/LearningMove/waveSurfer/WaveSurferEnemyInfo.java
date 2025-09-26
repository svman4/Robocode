package gre.svman4.moves.LearningMove.waveSurfer;

public class WaveSurferEnemyInfo {
	private double[][][] factors;
	long rollingAverageCounter=0;
	public WaveSurferEnemyInfo(IWaveSurferInfo info) {
		factors=new double[info.getWaveSurferDistanceBins()][info.getWaveSurferVeloctyBins()][info.getWaveSurferBins()];
	}
	public double[] getFactor(int distanceIndex, int velocityIndex) {
		return factors[distanceIndex][velocityIndex];
		
	} // end of getFactor
	public void increaseRollingAverageCounter() {
		rollingAverageCounter++;
		
	}
	public long getRollingAverageCounter() {
return rollingAverageCounter;
	}
	
	
} // end of class
