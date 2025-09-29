package gre.svman4.moves.LearningMove.waveSurfer;

/**
 * Αυτή η κλάση αποθηκεύει τις στατιστικές πληροφορίες κινδύνου (surfing stats) για έναν συγκεκριμένο εχθρό,
 * τις οποίες χρησιμοποιεί η στρατηγική {@link WaveSurfer} για να αποφύγει τις σφαίρες του.
 * Κάθε αντικείμενο αυτής της κλάσης αντιστοιχεί σε έναν μοναδικό εχθρό.
 */
public class WaveSurferEnemyInfo {

    /**
     * Ένας τρισδιάστατος πίνακας που αποθηκεύει τα στατιστικά δεδομένα κινδύνου.
     * Η δομή του είναι: [απόσταση][ταχύτητα][guess factor bins].
     * Κάθε κελί του πίνακα περιέχει έναν "βαθμό κινδύνου" που αντιπροσωπεύει πόσο
     * πιθανό είναι μια βολή να είναι επικίνδυνη για ένα συγκεκριμένο σημείο (guess factor)
     * υπό συγκεκριμένες συνθήκες (απόσταση και ταχύτητα).
     */
    private double[][][] factors;

    /**
     * Ένας μετρητής που χρησιμοποιείται για τη διαχείριση των "κυλιόμενων μέσων όρων" (rolling averages).
     * Βοηθά στο να δίνεται μεγαλύτερη βαρύτητα στα πιο πρόσφατα δεδομένα (χτυπήματα),
     * κάνοντας την κίνηση να προσαρμόζεται πιο γρήγορα στις αλλαγές τακτικής του εχθρού.
     */
    long rollingAverageCounter = 0;

    /**
     * Κατασκευαστής της κλάσης.
     * Αρχικοποιεί τον πίνακα 'factors' με τις διαστάσεις που καθορίζονται από το
     * αντικείμενο πληροφοριών 'info'.
     *
     * @param info Ένα αντικείμενο που υλοποιεί το IWaveSurferInfo και παρέχει τις
     *             ρυθμίσεις για τις διαστάσεις του πίνακα στατιστικών.
     */
    public WaveSurferEnemyInfo(IWaveSurferInfo info) {
        factors = new double[info.getWaveSurferDistanceBins()][info.getWaveSurferVeloctyBins()][info.getWaveSurferBins()];
    }

    /**
     * Επιστρέφει τον μονοδιάστατο πίνακα με τις βαθμολογίες κινδύνου (bins) για μια
     * συγκεκριμένη συνθήκη απόστασης και ταχύτητας.
     *
     * @param distanceIndex Ο δείκτης για τη διάσταση της απόστασης.
     * @param velocityIndex Ο δείκτης για τη διάσταση της ταχύτητας.
     * @return Ένας πίνακας double που περιέχει τις τιμές κινδύνου για κάθε bin.
     */
    public double[] getFactor(int distanceIndex, int velocityIndex) {
        return factors[distanceIndex][velocityIndex];
    } // end of getFactor

    /**
     * Αυξάνει τον μετρητή του κυλιόμενου μέσου όρου κατά ένα.
     */
    public void increaseRollingAverageCounter() {
        rollingAverageCounter++;
    }

    /**
     * @return Την τρέχουσα τιμή του μετρητή του κυλιόμενου μέσου όρου.
     */
    public long getRollingAverageCounter() {
        return rollingAverageCounter;
    }

} // end of class
