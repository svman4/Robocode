package gre.svman4.moves.MeleeMove;

import gre.svman4.moves.MovingOrder;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.RobotState;
import robocode.RoundEndedEvent;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;

/**
 * @date 9 Ιουλ 2015
 * @author Manos Gerakianakis
 */
public class MinimumRiskMovement extends MelleeMove {

    /**
     * Η απόσταση των σημείων που ελέγχει το robot απο τη θέση του robot.
     */ // end of private class EvaluationPoint
// end of private class EvaluationPoint
    private double _distanceForTestingPoint;
    /**
     * Το σύνολο των σημείων που ελέγχονται κάθε φορά.
     */
    protected int _numberOfTestingPoint;
    /**
     * Η τελευταία θέση που ήταν το robot.
     */
    Point2D.Double lastPosition = new Point2D.Double();
    EvaluationPoint points[];
    protected double enemyEvaluateFactor;

    public int getMinDistanceForSaveNewLastPosition() {
        return _minDistanceForSaveNewLastPosition;
    }

    public void setMinDistanceForSaveNewLastPosition(int _minDistanceForSaveNewLastPosition) {
        this._minDistanceForSaveNewLastPosition = _minDistanceForSaveNewLastPosition;
    }
    private int _minDistanceForSaveNewLastPosition;
    private double _lastPositionEvaluateFactor;

    public double getLastPositionEvaluateFactor() {
        return _lastPositionEvaluateFactor;
    }

    public void setLastPositionEvaluateFactor(double _lastPositionEvaluateFactor) {
        this._lastPositionEvaluateFactor = _lastPositionEvaluateFactor;
    }

    public double getEnemyEvaluateFactor() {
        return enemyEvaluateFactor;
    }

    public void setEnemyEvaluateFactor(double enemyEvaluateFactor) {
        this.enemyEvaluateFactor = enemyEvaluateFactor;
    }

    public MinimumRiskMovement(RobotState mineRobot) {
        this(mineRobot, DISTANCE_FOR_TESTING_POINT, NUMBER_OF_TESTING_POINT, ENEMY_EVALUATE_FACTOR, MIN_DISTANCE_FOR_SAVE_NEW_LAST_POSITION, LAST_POSITION_EVAL_FACTOR);
    } // end of constructor(RobotState)

    /**
     * Δημιουργεί το πίνακα με τα σημεία που ελέγχει κάθε φορά ο ελεγκτής
     */
    private void createEvaluationPointTable() {
        points = new EvaluationPoint[_numberOfTestingPoint];
        int i = 0;
        do {
            points[i] = new EvaluationPoint();
            i++;
        } while (i < _numberOfTestingPoint);
    } // end of createEvaluationPointTable()
// end of createEvaluationPointTable()

    public double getDistanceForTestingPoint() {
        return _distanceForTestingPoint;
    }

    public void setDistanceForTestingPoint(double distanceForTestingPoint) {
        this._distanceForTestingPoint = distanceForTestingPoint;
    }

    public int getNumberOfTestingPoint() {
        return _numberOfTestingPoint;
    }

    public void setNumberOfTestingPoint(int numberOfTestingPoint) {
        this._numberOfTestingPoint = numberOfTestingPoint;
    }

    /**
     *
     * @param mineRobot Το robot μας
     * @param minDistanceForTestingPoint Η απόσταση απο το robot μας μέχρι τα
     * σημεία που ελέγχονται
     * @param numberOfTestingPoint Το πλήθος των σημείων που ελέγχονται
     * @param enemyEvaluateFactor Ο συντελεστής εξάρτησης κάθε αντιπάλου στην
     * κίνηση του robot.
     * @param minDistanceForSaveNewLastPosition Η απόσταση μετά από την οποία θα
     * αποθηκεύεται η καινούργια θέση του robot μας στη θέση της προηγούμενης
     * αποθηκευμένης
     * @param lastPositionFactor Ο συντελεστής εξάρτησης της τελευταίας θέσης
     * του robot για την κίνηση.
     */
    public MinimumRiskMovement(RobotState mineRobot, double minDistanceForTestingPoint, int numberOfTestingPoint, double enemyEvaluateFactor, int minDistanceForSaveNewLastPosition, double lastPositionFactor) {
        super(mineRobot);
        this._distanceForTestingPoint = minDistanceForTestingPoint;
        this._numberOfTestingPoint = numberOfTestingPoint;
        this.enemyEvaluateFactor = enemyEvaluateFactor;
        this._minDistanceForSaveNewLastPosition = minDistanceForSaveNewLastPosition;
        this._lastPositionEvaluateFactor = lastPositionFactor;
        createEvaluationPointTable();
    }
    public static final int DISTANCE_FOR_TESTING_POINT = 80;
    public static final int NUMBER_OF_TESTING_POINT = 100;
    public static final double ENEMY_EVALUATE_FACTOR = 0.3;
    public static final int MIN_DISTANCE_FOR_SAVE_NEW_LAST_POSITION = 50;
    public static final double LAST_POSITION_EVAL_FACTOR = 0.5;

    /**
     * Αξιολογεί το σημείο point. Όσο μικρότερη είναι η αξιολόγηση τόσο καλύτερο
     * είναι το σημείο.
     *
     * @param point Το σημείο που ελέγχεται.
     * @param addLast
     * @return Η τιμή της αξιολόγησης.
     */
    protected double evaluate(FieldPoint point, double addLast) {
        /* Αξιολογεί το σημείο σε σχέση με την προηγούμενη θεση του robot. */

        double evalPointFromLastPosition = _lastPositionEvaluateFactor * evaluatePointFromLastPosition(point, addLast);

        /* Αξιολογεί το σημειο για καθε αντιπαλο. */
        double evalPointFromEnemies = evaluatePointFromEnemies(point);

        return evalPointFromEnemies + evalPointFromLastPosition;
    } // end of evaluate(Evaluation,double)

    @Override
    public String getName() {
        return "MinimumRiskMovement";
    } // end of getName()

    @Override
    public void onPaint(Graphics2D paint) {
        super.onPaint(paint);
        {
            paint.fillOval((int) (lastPosition.x - 1.5), (int) (lastPosition.y - 1.5),
               3, 3);
            double biggestEval = Double.MIN_VALUE;
            double lowerEval = Double.MAX_VALUE;
            // Υπολογίζει την μικρότερη και μεγαλύτερη αξία των σημείων
            for (int i = 0; i < _numberOfTestingPoint; i++) {
                if (points[i].evaluate > biggestEval) {
                    biggestEval = points[i].evaluate;
                } else if (points[i].evaluate < lowerEval) {
                    lowerEval = points[i].evaluate;
                }
            }
            // Σχεδιάζει με το κατάλληλο χρώμα τα σημεία που έλεγξε.
            for (int i = 0; i < _numberOfTestingPoint; i++) {
                if (points[i].isEnable) {
                    paint.setColor(getColor(lowerEval, points[i].evaluate, biggestEval));
                    paint.fillOval((int) (points[i].x - 2), (int) (points[i].y - 2), 4,
                       4);
                }
            }
        }
        paintNextPosition(paint);
    } // end of onPaint

    private void paintNextPosition(Graphics2D paint) {
        // Δείχνει την επόμενη θέση.
        paint.setColor(Color.GREEN);
        // Σχεδιάζει μια γραμμή απο την τελευταία θέση του robot έως την τρέχων θέση
//        paint.drawLine((int) lastPosition.x, (int) lastPosition.y,
//           (int) _mineRobot.x, (int) _mineRobot.y);
        // Σχεδιάζει μια γραμμή από τρέχων θέση του robot μέχρι αυτή που βρέθηκε καλύτερη.
        paint.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) nextPoint.x,
           (int) nextPoint.y);
    } // end of paintNextPosition(Graphics2D)

    @Override
    public MovingOrder getMovingInfo() {

        // Βαθμολογεί τα σημεία.
        evaluateTestingPoints();
        findBetterPointForGo();

        refreshLastPosition();

        MovingOrder order = getMovingOrder(nextPoint);
        return order;
    } // end of run(RobotState)

    protected void refreshLastPosition() {
        // Ανανεώνει την προηγούμενη θέση.
        if (lastPosition.distance(_mineRobot) > _minDistanceForSaveNewLastPosition) {
            lastPosition.setLocation(_mineRobot);
        }
    } // end of refreshLastPosition

    protected void evaluateTestingPoints() {
        double addLast = 1 - Math.rint(Math.pow(enemyEvaluateFactor, _enemies.size()));
        for (int i = 0; i < _numberOfTestingPoint; i++) {
            // Για κάθε σημείο που πρέπει να ελεγθεί
            evaluatePoint(i, addLast);
        } 
    } // end of evaluateTestingPoints()

    /**
     * Αξιολογεί το σημείο
     *
     * @param i Το σημείο που θέλουμε να αξιολογηθεί.
     */
    private void evaluatePoint(int i, double addLast) {
        double angle;
        // Υπολογίζει τη καινούργια του θέση
        angle = (double) i / _numberOfTestingPoint * 2 * Math.PI;
        points[i].setLocation(_mineRobot.project(_distanceForTestingPoint, angle));

        // Ελέγχει αν περιέχεται στο πεδίο μάχης.
        if (!_movingArea.contains(points[i])) {
            // Το σημείο που ελέγχεται δεν ανήκει στο πεδίο (είναι εκτός ορίων)

            // Εφόσον το σημείο δε περιέχεται στο πεδίο μάχης δε το σχεδιάζει
            points[i].isEnable = false;
            return;
        }
        points[i].isEnable = true;
        points[i].evaluate = evaluate(points[i], addLast);
    }

    protected double evaluatePointFromLastPosition(FieldPoint point, double addLast) {
        return addLast * 0.8 / point.distanceSq(lastPosition);
    }

    /**
     * Βαθμολογεί το σημείο που δίνεται ως προς την θέση των αντιπάλων.
     *
     * @param point Το σμηείο που μας ενδιαφέρει
     * @return Όσο μικρότερος αριθμός τόσο καλύτερο το σημείο.
     */
    protected double evaluatePointFromEnemies(FieldPoint point) {
        double temp = 0;
        temp = _enemies.values().
           stream().
           filter(
              (enemyRobot) -> (enemyRobot.alive == true)).
           map(
              (enemyRobot) -> Math.min(enemyRobot.energy / _mineRobot.energy, 2)
              * (1 + Math.abs(
                 Math.cos(_mineRobot.getAngleTo(point) - enemyRobot.getAngleTo(point))))
              / (point.distanceSq(enemyRobot)))
           .reduce(temp, (accumulator, _item) -> accumulator + _item);
        return temp;
    }

    /**
     * Βρίσκει από τα testingPoint το καλύτερο και αποθηκεύει το καλύτερο
     * σημείο.
     */
    protected void findBetterPointForGo() {
        double betterEval = Double.MAX_VALUE;
        for (int i = 0; i < _numberOfTestingPoint; i++) {
            if (points[i].isEnable == false) {
                // Αν το σημείο είναι disable, τοτε δε χρειάζεται να αξιολογηθεί.
                continue;
            }
            if (points[i].evaluate < betterEval) {
                // Βρίσκει αν το τρέχον σημείο είναι το καλύτερο μέχρι τώρα. Αν είναι το αποθηκεύει
                nextPoint.setLocation(points[i]);
                betterEval = points[i].evaluate;
            }
        }
    } // end of findBetterPointToGo()

    protected class EvaluationPoint extends FieldPoint {

        private static final long serialVersionUID = 8250946989375401570L;
        /**
         * Ο βαθμός αξιολόγησης του σημείου.
         */
        public double evaluate;
        /**
         * Δείχνει αν το σημείο θα σχεδιαστεί.
         *
         * <p>
         */
        public boolean isEnable;
    }

	@Override
	public void onRoundEnded(RoundEndedEvent event) {
		// TODO Auto-generated method stub
		
	}
} // end of class MinimumRiskMovement
