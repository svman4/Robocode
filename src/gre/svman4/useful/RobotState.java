package gre.svman4.useful;

/**
 * Περιγράφει ένα robot στο πεδίο.
 *
 * @date 26 Ιουλ 2014
 * @author Manos Gerakianakis
 */
public class RobotState extends MotionState {

    private static final long serialVersionUID = -2132589243133044834L;
    /**
     *
     * Το μέγεθος του buffer στον οποίο αποθηκεύεται η σχετική κατεύθυνση του
     * αντιπάλου σε σχέση με του robot μας.
     */
    protected static final int LATERAL_DIRECTION_BUFFER_SIZE = 2;
    /**
     * Δείχνει την αλλαγή πορείας του robot.
     */
    public double deltaHeading;
    /**
     * Η αλλαγή ταχύτητας του robot (επιτάχυνση ή επιβράδυνση.
     */
    public double deltaVelocity;
    /**
     * Δείχνει τη σχετική θέση του αντιπάλου στο πεδίο μάχης. <br>
     * Οι τιμές που μπορεί να δεχτεί είναι <i>
     * ΟΝ_CENTER</i>,<i>NEAR_WALL</i>,<i>NEAR_CORNER</i>
     */
    public int relativePosition;
    // Δείχνει την ενέργεια που έχει το robot.
    public double energy = 100;
    /**
     * Η σχετική κατεύθυνση του αντιπάλου ανάλογα με την κατεύθυνση του robot.
     * Χρησιμοποιείται Buffer για να υπάρχει ιστορικό της σχετικής κατεύθυνσης
     * του αντιπάλου.
     */
    public Buffer lateralDirectionArray = new Buffer(
       LATERAL_DIRECTION_BUFFER_SIZE);
    /**
     * Δείχνει αν ο αντίπαλος είναι ζωντανός.
     */
    public boolean alive;
    /**
     * Το όνομα του αντιπάλου.
     */
    public String name;
    /**
     * Δείχνει πότε ανανεώθηκαν οι πληροφορίες για τον αντίπαλο τελευταία φορά.
     */
    public long updateTime = 0;
    /**
     * Αποθηκεύει το χρόνο που κινείται ο αντίπαλος.
     */
	public long movingTime;
    public RobotState(int x,int y) {
    	super(x,y);
    }
    public RobotState() {
    	
    }
} // end of class RobotState
