package gre.svman4.useful;

import robocode.Rules;

/**
 * Περιγράφει ένα κινούμενο αντικείμενο στο πεδίο.
 *
 * @date 26 Ιουλ 2014
 * @author Manos Gerakianakis
 */
public class MotionState extends FieldPoint {

    public static final int LATERAL_DIRECTION_RIGHT = -1;

	public static final int LATERAL_DIRECTION_LEFT = 1;

	/**
     * Επιστρέφει την σχετική ταχύτητα του αντιπάλου αν κινούνταν μόνο
     * παράλληλα.
     *
     * @param target Ο αντίπαλος που μας ενδιάφερει.
     * @return 
     */
    public double getLateralVelocity(MotionState target) {
        double enemyLateralVelocity = target.velocity * Math.sin(getAngleTo(target) - target.heading);
        return enemyLateralVelocity;
    } // end of getLateralVelocity(RobotState)

    /**
     * Επιστρέφει την ταχύτητα του αντιπάλου αν αυτό κινούνταν κάθετα προς εμάς.
     *
     * @param target Ο αντίπαλος που μας ενδιαφέρει.
     * @return
     */
    public double getAdvancingVelocity(MotionState target) {
        double advancingVelocity;
        advancingVelocity = -Math.cos(this.getAngleTo(target) - target.heading)
           * target.velocity;
        return advancingVelocity;
    } // end of getAdvancingVelocity(RobotState)

    /**
     * Επιστρέφει την μέγιστη απόκλιση του αντιπάλου όταν κινούμαστε καταπάνω
     * του με ταχύτητα velocity.
     * <p>
     * Χρησιμοποιείται σε όπλα ή σε ελέγχους κίνησης του robot για αν υπολογίσει
     * την μέγιστη αλλαγής γωνίας.
     * <p>
     *
     * @param velocity Η ταχύτητα με την οποία κινούμαστε προς αυτόν.
     * @return
     */
    public double getMaxEscapeAngle(double velocity) {
        double temp = MaxEscapeAngle.getMaxEscapeAngle(Rules.MAX_VELOCITY, velocity);
        return temp;
    } // end of maxEscapeAngle(double)
    /**
     * Επιστρέφει την πλευρική κατεύθυνση κίνησης του αντίπαλου ως προς εμάς.
     * <p>
     * Η πλευρική κατεύθυνση καθορίζεται από το πρόσημο της πλευρικής ταχύτητας.
     * Επιστρέφει 1 αν η πλευρική ταχύτητα είναι μη αρνητική (κίνηση προς μία πλευρά),
     * και -1 αν είναι αρνητική (κίνηση προς την αντίθετη πλευρά).
     *
     * @param target Ο αντίπαλος που μας ενδιαφέρει.
     * @return Ένας ακέραιος (1 ή -1) που αναπαριστά την πλευρική κατεύθsυνση.
     */
    public int getLateralDirection(MotionState target) {
        return (((getLateralVelocity(target)) >= 0) ? LATERAL_DIRECTION_LEFT : LATERAL_DIRECTION_RIGHT);
    } // end of getLateralDirection(MotionState)
    private static final long serialVersionUID = -6910411238440391069L;

    /**
     * Η γωνία κίνησης σε radians.
     */
    public double heading;

    /**
     * Η ταχύτητα κίνησης.
     */
    public double velocity;

	public double deltaVelocity;

	public double deltaHeading;

    public MotionState() {

    } // end of constructor()

    public MotionState(MotionState motionState) {
        super(motionState.x, motionState.y);
        this.deltaHeading=motionState.heading-heading;
        this.heading = motionState.heading;        
        this.deltaVelocity=motionState.velocity-velocity;
        this.velocity = motionState.velocity;
        return;
    } // end of constructor(MotionState)

    public MotionState(double x, double y) {
        super(x, y);
    } // end of constructor(double,double)
} // end of class MotionState
