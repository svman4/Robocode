/**
 * 31 Δεκ 2020 - 1:54:26 π.μ.
 * 
 */
package gre.svman4.strategy;

/**
 * @author Manos Gerakianakis
 *
 */
public class StrategyChangeEvent {
	private Strategy strategy;
	/**
	 * @param strat
	 */
	public StrategyChangeEvent(Strategy strat ) {
		setStrategy(strat);
	} // end of constructor(Strategy)

	public Strategy getStrategy() {
		return strategy;
	}

	protected void setStrategy(Strategy strategy) {
		this.strategy = strategy;
	}

} // end of class StrategyChangeEvent
