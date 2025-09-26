package gre.svman4.moves;

/**
 * Περιέχει τις εντολές κινήσεις προς το robot.
 *
 * @date 9 Ιουλ 2015
 * @author Manos Gerakianakis
 */
public class MovingOrder {

    /**
     * Η απόσταση που πρέπει να διανύσει το robot.
     */
    public double distance=50;
    /**
     * Η επιθυμητή γωνία κίνησης σε rad.
     */
    public double movingAngle;
    /**
     * Η επιθυμητή ταχύτητα του robot μας.
     */
    public double speed;

    public MovingOrder() {
    } // end of constructor()

    /**
     *
     * @param angle Η γωνία κίνησης σε rad
     * @param speed Η ταχύτητα κίνησης του robot.
     */
    public MovingOrder(double angle, double speed) {
        this.movingAngle = angle;
        this.speed = speed;
    } // end of MovingOrder(double,double)

    /**
     *
     * @param angle Η επιθυμητή γωνία κίνησης σε rad.
     * @param speed H επιθυμητή ταχύτητα.
     * @param distance Η απόσταση που θέλουμε να κινηθεί το robot.
     */
    public MovingOrder(double angle, double speed, double distance) {
        movingAngle = angle;
        this.speed = speed;
        this.distance = distance;
    } // end of constructor(double,double,double)

	
} // end of class MovingOrder
