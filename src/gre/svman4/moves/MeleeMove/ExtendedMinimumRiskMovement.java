package gre.svman4.moves.MeleeMove;

import gre.svman4.enemies.Enemy;
import gre.svman4.moves.MovingOrder;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.RobotState;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
/**
 * <ul>
 * <li><b> 4/12/2018</b> 
 * <ol> <li>Εισαγωγή κώδικα για να κρατάει μακριά το robot από την γωνία.</li>
 * 
 * <li> Αλλαγή κώδικα, ώστε μερικοι παράμετροι του να ελέγχονται εξωτερικά.
 * </ol>
 * </ul>
 * @author svman4
 */
public class ExtendedMinimumRiskMovement extends MinimumRiskMovement {

    public static final double CLOSEST_CORNER_EVAL_FACTOR = 0.5;

    public static final int BETTER_DISTANCE_FROM_CLOSEST_CORNER = 250;
    private FieldPoint _corners[];
    private FieldPoint _closestCorner;
    private double _distanceFromClosestCorners;

    private double _closestCornerEvaluateFactor;
    private int _preferredDistanceFromClosestCorner = BETTER_DISTANCE_FROM_CLOSEST_CORNER;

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
     * @param lastPositionEvalFactor
     *
     */
    public ExtendedMinimumRiskMovement(RobotState mineRobot, double minDistanceForTestingPoint, int numberOfTestingPoint, double enemyEvaluateFactor, int minDistanceForSaveNewLastPosition, double lastPositionEvalFactor) {
        super(mineRobot, minDistanceForTestingPoint, numberOfTestingPoint, enemyEvaluateFactor, minDistanceForSaveNewLastPosition, lastPositionEvalFactor);

    }

    public ExtendedMinimumRiskMovement(RobotState mineRobot) {
        super(mineRobot);
        this._closestCornerEvaluateFactor = CLOSEST_CORNER_EVAL_FACTOR;
    } // end of constructor(HashMap<String,Enemy>,RobotState)

    @Override
    public String getName() {
        return "ExtendedMinimunRisk";
    } // end of getName()

    @Override
    public void setMovingArea(Rectangle2D movingArea) {
        super.setMovingArea(movingArea); //To change body of generated methods, choose Tools | Templates.
        // Υπολογίζει τις θέσεις των γωνιών
        _corners = new FieldPoint[4];
        _corners[0] = new FieldPoint(0, 0); // Η γωνία κάτω αριστερά
        _corners[1] = new FieldPoint(movingArea.getWidth(), 0);// κάτω δεξιά
        _corners[2] = new FieldPoint(0, movingArea.getHeight());// πάνω αριστερά
        _corners[3] = new FieldPoint(movingArea.getWidth(), movingArea.getHeight()); //πάνω δεξιά
    } // end of setMovingArea(Rectangle2D)

    @Override
    public MovingOrder getMovingInfo() {
        // Βρίσκει την καλύτερη γωνία
        findBetterCornerToBe();

        int enemiesAliveCounter = 0;
        // Βρίσκει τον αριθμό των ζωντανών αντιπάλων
        enemiesAliveCounter = _enemies.values()
           .stream()
           .filter((enemy) -> (enemy.alive))
           .map((_item) -> 1).
           reduce(enemiesAliveCounter, Integer::sum);
        // Αξιολογεί τα σημεία.
        evaluateTestingPoints(enemiesAliveCounter);
        
        // Σύμφωνα με την αξιόλογηση, βρίσκει το καλύτερο
        findBetterPointForGo();
        
        refreshLastPosition();
        
        return getMovingOrder(nextPoint);
    } // end of getMovingInfo()

    private void evaluateTestingPoints(int enemiesAliveCounter) {
        @SuppressWarnings("unused")
				double addLast = 1 - Math.rint(Math.pow(enemyEvaluateFactor, enemiesAliveCounter));
        double angle;
        for (int i = 0; i < _numberOfTestingPoint; i++) {
            // Υπολογίζει τη καινούργια του θέση
            angle = (double) i / _numberOfTestingPoint * 2 * Math.PI;
            points[i].setLocation(_mineRobot.project(getDistanceForTestingPoint(), angle));
            // Ελέγχει αν περιέχεται στο πεδίο μάχης.
            if (!_movingArea.contains(points[i])) {
                // Το σημείο που ελέγχεται δεν ανήκει στο πεδίο (είναι εκτός ορίων)

                // Εφόσον το σημείο δε περιέχεται στο πεδίο μάχης δε το σχεδιάζει
                points[i].isEnable = false;
                continue;
            }
            //TODO: Η προηγούμενη θέση του robot μας να επηρεάζει περισσότερο την κίνηση, όσο η ώρα περνά και το robot δεν απομακρύνεται.
            double lastPositionEval = getLastPositionEvaluateFactor() * evaluatePointFromLastPosition(points[i]);
            double enemiesEval = getEnemyEvaluateFactor() * evaluatePointFromEnemies(points[i]);
            double closestCornerEval = getClosestCornerEvaluateFactor() * evaluatePointFromClosestCorner(points[i]);

            points[i].evaluate = lastPositionEval + enemiesEval + closestCornerEval;
            points[i].isEnable = true;
        }

    } // end of evaluateTestingPoints(int)

    protected double evaluatePointFromLastPosition(FieldPoint point) {
        return 0.8 / point.distanceSq(lastPosition);
    } // end of evaluateFromLastPosition(FieldPoint)    

    /**
     * Βαθμολογεί το σημείο που δίνεται ως προς την θέση των αντιπάλων.
     *
     * @param point Το σμηείο που μας ενδιαφέρει
     * @return Όσο μικρότερος αριθμός τόσο καλύτερο το σημείο.
     */
    @Override
    protected double evaluatePointFromEnemies(FieldPoint point) {
        double val = 0;
        int aliveEnemies = 0;
        for (Enemy enemy : _enemies.values()) {
            if (!enemy.alive) {
                continue;
            }
            aliveEnemies++;
            double enemyValue = 0;
            enemyValue += 1 / (enemy.distanceSq(point));
            enemyValue *= (Math.abs(Math.cos(_mineRobot.getAngleTo(point) - enemy.getAngleTo(point))));

            val += enemyValue;
        }
        return val / aliveEnemies;
    } // end of evaluatPointFromEnemies(FieldPoint)

    public double getClosestCornerEvaluateFactor() {
        return _closestCornerEvaluateFactor;
    }

    public void setClosestCornerEvaluateFactor(double closestCornerEvalFactor) {
        this._closestCornerEvaluateFactor = closestCornerEvalFactor;
    }

    /**
     * Υπολογίζει την αξία του σημείου ως προς κοντινότερη στο robot γωνία.
     *
     * @param point Το σημείο που θέλουμε να αξιολογηθεί.
     * @return
     */
    private double evaluatePointFromClosestCorner(EvaluationPoint point) {
        double distance = point.distanceSq(_closestCorner);
        return 1 / Math.abs(distance);
    } // end of evaluatePointFromClosestCorner(EvaluationPoint)

    public int getPreferredDistanceFromClosestCorner() {
        return _preferredDistanceFromClosestCorner;
    } // end of getPreferredDistanceFromClosestCorner

    public void setPreferredDistanceFromClosestCorner(int preferredDistanceFromClosestCorner) {
        this._preferredDistanceFromClosestCorner = preferredDistanceFromClosestCorner;
    }

    @Override
    public void onPaint(Graphics2D paint) {
        super.onPaint(paint); //To change body of generated methods, choose Tools | Templates.
        // drawLineToClosestCorner(paint);
    } // end of onPaint(Graphics2D)

    @SuppressWarnings("unused")
		private void drawLineToClosestCorner(Graphics2D paint) {
        paint.setColor(Color.GREEN);
        paint.drawLine((int) _mineRobot.x, (int) _mineRobot.y, (int) _closestCorner.x, (int) _closestCorner.y);
    } // end of drawLineToClosestCorner(Graphics2D)

    private void findBetterCornerToBe() {
        _distanceFromClosestCorners = Double.MAX_VALUE;
        for (FieldPoint _corner : _corners) {
            if (_mineRobot.distance(_corner) < _distanceFromClosestCorners) {
                _distanceFromClosestCorners = _mineRobot.distance(_corner);
                _closestCorner = _corner;
            }
        }
    } // end of findBetterCornerToBe()

} // end of class ExtendedMinimumRiskMovement
