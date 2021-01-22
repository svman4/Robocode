/**
 * 24 Δεκ 2020 - 5:44:06 μ.μ.
 * 
 */
package gre.svman4.moves;

import gre.svman4.useful.FieldPoint;

/**
 * @author Manos Gerakianakis
 *
 */
public class LastPosition extends FieldPoint {

	/**
	 * 
	 */
	private static final long	serialVersionUID	= 1L;
	private long							updateTime				= 0;

	/**
	 * @param i
	 * @param j
	 */
	public LastPosition() {
		this.updateTime = 0;
	}

	/**
	 * @param i
	 * @param j
	 */
	public LastPosition(int i, int j ) {
		// TODO Auto-generated constructor stub
	}

	/**
	 * @param updateTime
	 */
	public void setLastUpdate(long updateTime) {
		this.updateTime = updateTime;
	} // end of setLastUpdate(long)

	/**
	 * @return
	 */
	public long getLastUpdate() {
		return updateTime;
	} // end of getLastUpdate()

} // end of class LastPosition
