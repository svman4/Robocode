package gre.svman4.moves.LearningMove.waveSurfer;

public class WaveSurferEnemyInfo {
	private double[][][] factors;
	public WaveSurferEnemyInfo(IWaveSurferInfo info) {
		factors=new double[info.getWaveSurferDistanceBins()][info.getWaveSurferVeloctyBins()][info.getWaveSurferBins()];
	}
	public double[] getFactor(int distanceIndex, int velocityIndex) {
		return factors[distanceIndex][velocityIndex];
		
	} // end of getFactor
	
	
} // end of class
