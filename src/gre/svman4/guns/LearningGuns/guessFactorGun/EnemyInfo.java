package gre.svman4.guns.LearningGuns.guessFactorGun;

/**
 * Αυτή η κλάση αποθηκεύει τις στατιστικές πληροφορίες για έναν συγκεκριμένο εχθρό,
 * τις οποίες χρησιμοποιεί το GuessFactorGun για να στοχεύσει.
 * Κάθε αντικείμενο αυτής της κλάσης αντιστοιχεί σε έναν μοναδικό εχθρό.
 * <br>
 * 21-12-2016 - Create date.
 *
 * @author Manos Gerakianakis
 *
 */
class EnemyInfo {

    /**
     * Ένας πολυδιάστατος πίνακας που αποθηκεύει τα στατιστικά δεδομένα (factors) για τη στόχευση.
     * Η δομή του είναι: [ταχύτητα σφαίρας][ταχύτητα][Ρυθμός περιστροφής][απόσταση][guess factor bins].
     * Κάθε κελί του πίνακα περιέχει έναν "βαθμό" που αντιπροσωπεύει πόσο πιθανό είναι
     * ο εχθρός να κινηθεί σε ένα συγκεκριμένο σημείο (guess factor) υπό συγκεκριμένες συνθήκες.
     */
    public double factors[][][][][][];

    /**
     * Ένας μετρητής που χρησιμοποιείται για τη διαχείριση των "κυλιόμενων μέσων όρων" (rolling averages).
     * Βοηθά στο να δίνεται μεγαλύτερη βαρύτητα στα πιο πρόσφατα δεδομένα, κάνοντας το όπλο
     * να προσαρμόζεται πιο γρήγορα στις αλλαγές συμπεριφοράς του εχθρού.
     */
    public long rollingAverageCounter = 0;

    /**
     * Κατασκευαστής της κλάσης EnemyInfo.
     * Αρχικοποιεί τον πίνακα 'factors' με τις διαστάσεις που καθορίζονται από το
     * αντικείμενο πληροφοριών 'info'.
     *
     * @param info Ένα αντικείμενο που υλοποιεί το IGuessFactorGunInfo και παρέχει τις
     *             ρυθμίσεις για τις διαστάσεις του πίνακα στατιστικών.
     */
    public EnemyInfo(IGuessFactorGunInfo info) {
        factors = new double[info.getGuessFactorMovingTimeBins()][info.getGuessFactorAttackSpeedBins()][info.getGuessFactorVelocityBins()][info.getGuessFactorTurningRatioBins()][info.getGuessFactorDistanceBins()][info.getGuessFactorBins()];
    } // end of constructor()

} // end of EnemyInfo