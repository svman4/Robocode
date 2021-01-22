package gre.svman4.strategy;

public enum Strategy {
	/**
	 * Χρησιμοποιείται όταν υπάρχουν περισσότεροι απο ένας αντίπαλος.
	 */
	Melee(StrategyType.Melee),
	/** Χρησιμοποιείται όταν υπάρχουν πάρα πολύ αντιπάλοι στο πεδίο*/
	TooManyEnemies(StrategyType.Melee),
	/** Χρησιμοποιείται όταν υπάρχει μόνος ένας αντίπαλος. */
	OneVsOne(StrategyType.OneVsOne),
	/**
	 * Χρησιμοποιείται στην ειδική περίπτωση που υπάρχει μόνος ένας αντίπαλος και
	 * έχει πολύ λίγη ενέργεια.
	 */
	RAM(StrategyType.OneVsOne),
	/**
	 * Χρησιμοποιείται όταν δεν υπάρχει αντίπαλος (αρχή ή τέλος του γύρου) για
	 * διάφορες λειτουργίες.
	 */
	Nothing(StrategyType.Melee);
	private final StrategyType type;
	private Strategy(StrategyType type) {
		this.type=type;
	} // end of construcor(StrategyType)

	public StrategyType getType() {
		return type;
	}  // end of getType()
} // end of enum Strategy
