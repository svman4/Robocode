
package gre.svman4.guns.LearningGuns;

import java.awt.Color;
import java.awt.Graphics2D;
import gre.svman4.INewLearningAttackFoundListener;
import gre.svman4.guns.Gun;
import gre.svman4.guns.INewTargetListener;
import gre.svman4.guns.NewTargetEvent;
import gre.svman4.useful.RobotState;

/**
 * Κλάσση για όλα τα όπλα που μπορούν να προσαρμοστούν στην άμυνα του αντιπάλου.
 *
 * @author Manos Gerakianakis
 * @date 21/12/2016
 */
public abstract class LearningGun extends Gun implements INewTargetListener,INewLearningAttackFoundListener {

	@Override
	public void onNewTargetEvent(NewTargetEvent newTargetEvent) {
		_target=newTargetEvent.getTarget();		
	} // end of onNewTargetEvent(NewTargetEvent)

	@Override
	public void onPaint(Graphics2D paint) {
		/* Σχεδιάζει μια βούλα για να δείξει τον στόχο. */
		paint.setColor(Color.RED);
		paint.fillOval((int) _target.x - 9, (int) _target.y - 9, 18, 18);
	}
	/**
	 * Ο αντίπαλος που στοχεύουμε.
	 */
	protected RobotState	_target;
	/**
	 * Το όνομα του στόχου.
	 */
	protected String			targetName;

	/**
	 * @param mineRobot
	 */
	public LearningGun(RobotState mineRobot ) {
		super(mineRobot);
	}
	

} // end of class LearningGun
