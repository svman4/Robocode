package gre.svman4.morfeas;

import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.RobotState;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import robocode.AdvancedRobot;
import robocode.util.Utils;

/**
 * Η λειτουργία κίνησης του robot.
 *
 * @date 24 Αυγ 2014
 * @author Manos Gerakianakis
 */
public abstract class Movement {

    /**
     * Η μέγιστη απόσταση μέσα στην οποία ψάχνεται σημείο με κατάλληλες συνθήκες
     * για να πάει το robot.
     */
    public static double MAX_DISTANCE = 150;
    /**
     * Η ελάχιστη γωνία πάνω απο την οποία ελαχιστοποιείται η ταχύτητα του robot
     * για την αποφυγή συγκρούσεων.
     */
    public static double MIN_ANGLE_TO_LOW_SPEED = 25;

    /**
     * Η ταχύτητα όταν το robot στρίβει.
     */
    public static double SPEED_ON_ROBOT_TURN = 2.5;

    protected RobotState _mineRobot = new RobotState();

    protected double _movingAngle;

    protected Rectangle2D _movingPlace;
    protected FieldPoint _nextPosition = new FieldPoint();

    public Movement(RobotState me) {
        _mineRobot=me;
        
    } // end of constructor(RobotState)

    public abstract Color getColor();

    /**
     * Επιστρέφει ένα χρώμα ανάλογα με την αξία του σημείου. Όσο πιο πρασινό
     * είναι το χρώμα που επιστρέφει τόσο καλύτερο είναι το σημείο.
     *
     * @param lower
     * @param val
     * @param higher
     * @return
     */
    public Color getColor(double lower, double val, double higher) {
        double range = higher - lower;
        double value = Math.min(range, Math.max(val - lower, 0));
        double H = (range - value) / (range) * 0.4; // Hue (note 0.4 = Green,
        // see
        // huge
        double S = 0.9; // Saturation
        double B = 0.9; // Brightness
        return Color.getHSBColor((float) H, (float) S, (float) B);
    } // end of getColor(double,double,double)

    public abstract String getName();

    public FieldPoint getNextPosition() {
        return this._nextPosition;
    } // end of getNextPosition()

    /**
     * Μετακινεί το robot κατά απόσταση <b>distance</b> σε μια γωνία
     * <b>goAngle</b>.
     *
     * @param goAngle Η γωνία στην οποία θέλουμε να κινηθεί το robot. Ως προς
     * την αρχή των αξόνων. Σε radians.
     * @param distance Η απόσταση που θέλουμε να καλύψει το robot.
     * @param robot Το robot που θέλουμε να κινηθεί.
     */
    public void goTo(double goAngle, double distance, AdvancedRobot robot) {
        double angle = Utils
           .normalRelativeAngle(goAngle - robot.getHeadingRadians());
        if (Math.abs(angle) > (Math.PI / 2)) {
            if (angle < 0) {
                robot.setTurnRightRadians(Math.PI + angle);
            } else {
                robot.setTurnLeftRadians(Math.PI - angle);
            }
            robot.setBack(distance);
        } else {
            if (angle < 0) {
                robot.setTurnLeftRadians(-1 * angle);
            } else {
                robot.setTurnRightRadians(angle);
            }
            robot.setAhead(distance);
        }
        speedLimit(robot); // Περιορίζει την ταχύτητα του robot.
    } // end of setBackAsFront(AdvancedRobot,double)

    /**
     * Οδηγεί το robot προς ένα σημείο που δίνεται.
     *
     * @param destination ΤΟ σημείο που θα κατευθυνθεί το robot.
     * @param robot Το robot Που θέλουμε να ελεγχθεί.
     */
    protected void goTo(FieldPoint destination, AdvancedRobot robot) {
        double distance = _mineRobot.distance(destination);
        _movingAngle = Math.toRadians(normalRelativeAngle(Math.toDegrees(_mineRobot.getAngleTo(destination))
              - robot.getHeading()));
        _movingAngle = _mineRobot.getAngleTo(destination);
        goTo(_movingAngle, distance, robot);
    } // end of goTo(FieldPoint,AdvancedRobot)

    private double normalRelativeAngle(double angle) {
        angle = Math.toRadians(angle);
        return Math.toDegrees(Math.atan2(Math.sin(angle), Math.cos(angle)));
    } // end of normalRelativeAngle(double)

    public void onPaint(Graphics2D g) {
        // Σχεδιάζει βέλος της ταχύτητας.
        g.setColor(getColor(0, 8 - Math.abs(_mineRobot.velocity), 8));
        double temp = (Math.abs(_mineRobot.velocity / 8) * 50);
        FieldPoint tempPoint = _mineRobot.project(15 + temp, _movingAngle);
        g.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) tempPoint.x,
           (int) tempPoint.y);
        g.fillOval((int) (tempPoint.x - 1.5), (int) (tempPoint.y - 1.5), 3, 3);
    }

    public abstract void run(AdvancedRobot robot);

    public void setMe(RobotState me) {
        _mineRobot = me;
    } // end of setMe(RobotState)

    protected void setMovingArea(Rectangle2D movingArea) {
        this._movingPlace = movingArea;
    } // end of setMovingArea(Rectangle2D)

    /**
     * Περιορίζει την ταχύτητα του robot ανάλογα με την γωνία στροφής του.
     *
     * @param robot Το robot Που ελέγχεται.
     */
    public void speedLimit(AdvancedRobot robot) {
        robot.setMaxVelocity(
           Math.abs(robot.getTurnRemainingRadians()) > MIN_ANGLE_TO_LOW_SPEED
           ? SPEED_ON_ROBOT_TURN : 8);
    } // end of speedLimit(AdvancedRobot)

} // end of class Movement
