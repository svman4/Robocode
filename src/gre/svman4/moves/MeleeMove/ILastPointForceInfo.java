package gre.svman4.moves.MeleeMove;

import gre.svman4.moves.IMoveInfo;

public interface ILastPointForceInfo extends IMoveInfo {
	/**
	 * Η επίδραση των σημείων απ όπου πέρασε το robot στη κίνηση του.</br>
	 * Η επίδραση είναι δυσανάλογο του τετραγώνου της απόστασης και ανάλογο με τον
	 * τύπο <code>(1) / (Math.pow(LeonidasInfo.LAST_POINT_FORCE_DAMPING_FACTOR,
	 * (index)));</code> (ώπου index η αρχαιότητα του σημείου).
	 */
	static double LAST_POINT_FORCE_DAMPING_FACTOR = 15;

	double getLastPointForceDampingFactor();


}
