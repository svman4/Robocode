package gre.svman4.morfeas;

import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.RobotState;
import java.awt.geom.Rectangle2D;

/**
 * @date 27 Αυγ 2014
 * @author Manos Gerakianakis
 */
public abstract class OneVsOneMovementStrategy extends Movement {

    protected Rectangle2D _movingArea;
    protected EnemyState _target;
    public int WALL_MARGIN = 60;

    public OneVsOneMovementStrategy(RobotState me, Rectangle2D movingArea,
       EnemyState target) {
        super(me);
        _movingArea = movingArea;
        _target = target;
    } // end of constructor(RobotState,Rectangle2D,EnemyState)

    @Override
    public void setMovingArea(Rectangle2D area) {
        _movingArea = area;
    } // end of setMovingArea(Rectangle2D)

    public void setTarget(EnemyState target) {
        this._target = target;
    } // end of setTarget(EnemyState)

    public double wallSmoothing(FieldPoint botLocation, double angle,
       int orientation) {
        while (!_movingArea
           .contains(botLocation.project(5 * WALL_MARGIN, angle))) {
            angle += orientation * 0.05;
        }
        return angle;
    } // end of wallSmoothing(FieldPoint,double,int)
} // end of class OneVsOneMovementStrategy
