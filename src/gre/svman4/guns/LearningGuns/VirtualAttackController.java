/**
 * 2 Ιαν 2021 - 9:53:49 μ.μ.
 * 
 */
package gre.svman4.guns.LearningGuns;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import gre.svman4.attack.Attack;
import gre.svman4.enemies.Enemy;
import gre.svman4.guns.CalculateBulletPower;
import gre.svman4.guns.ICalculateBulletPower;
import gre.svman4.guns.ICalculateBulletPowerInfo;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.IBattleStatusListener;
import gre.svman4.useful.RobotState;
import robocode.BattleEndedEvent;
import robocode.RoundEndedEvent;
import robocode.Rules;
import robocode.StatusEvent;

/**
 * @author Manos Gerakianakis
 *
 */

public class VirtualAttackController implements IBattleStatusListener {
	/**
	 * Defines the probability (e.g., 0.01 for 1%) that a "virtual" (non-real) attack
	 * will be rendered on screen. This is useful for visualizing and debugging the gun's
	 * learning process without cluttering the view with every single virtual attack.
	 */
	private static final double VIRTUAL_ATTACK_PAINT_CHANCE = 0.01;
	private ICalculateBulletPower bulletPowerCalculator;
	/**
	 * Περιέχει όλες τις επιθέσεις απο το robot μας προς τους αντιπάλους.
	 */
	private ArrayList<Attack> _mineVirtualattacks = new ArrayList<>();

	public VirtualAttackController(ICalculateBulletPower bulletPowerCalc) {
		this.bulletPowerCalculator = bulletPowerCalc;
	} // end of constructor(ICalculateBulletPower)

	public VirtualAttackController() {
		this(new CalculateBulletPower(ICalculateBulletPowerInfo.DISTANCE_PARAMETER_FOR_BULLET_POWER));
	} // end of constructor()

	public void createNewVirtualAttack(long time, RobotState me, Enemy target, boolean realAttack) {
		final Attack attack = new Attack(time, me, target);
		double bulletPower = bulletPowerCalculator.calculate(me, target);
		attack.velocity = Rules.getBulletSpeed(bulletPower);
		attack.isReal(realAttack);
		if (realAttack || new Random().nextDouble() <= VIRTUAL_ATTACK_PAINT_CHANCE) {
			attack._isPainted = true;
		}
		_mineVirtualattacks.add(attack);
	} // end of createNewVirtualAttack(long,Robotstate,Enemy)

	public void onBattleEnded(BattleEndedEvent event) {
		_mineVirtualattacks.clear();
		return;
	} // end of onBattleEnded(BattleEndedEvent)

	public void onPaint(Graphics2D paint) {
		/*
		 * Εμφανίζει στο γραφικό περιβάλλον τις εικονικές επιθέσεις(για την εκπαιδεύση
		 * των όπλων).
		 */
		for (Attack attack : _mineVirtualattacks) {
			attack.onPaint(paint);
		}
		drawCompleteAttackGraphics(paint);

	} // end of onPaint(Graphics2D)

	private void drawCompleteAttackGraphics(Graphics2D paint) {

		for (Attack attack : paintAttack) {
			paint.setColor(Color.RED);
			// Tο σημείο εκκίνησης της επίθεσης
			FieldPoint startPoint = attack.shooterLog.robotPoint;
			// Το σημείο που βρισκόταν ο αντίπαλος
			FieldPoint expectedPoint = attack.targetLog.robotPoint;
			// Το σημείο που βρίσκεται τώρα ο αντίπαλος.
			FieldPoint hitTargetPoint = attack.hitTargetLog.robotPoint;

			// Σχεδιάζει το σημείο απ όπου ξεκίνησε η επίθεση
			paint.fillOval((int) (startPoint.x - 4), (int) (startPoint.y - 4), 8, 8);
			// Σχεδιάζει το σημείο που βρίσκεται τώρα ο αντίπαλος
			// paint.fillOval((int) (hitTargetPoint.x - 6), (int) (hitTargetPoint.y
			// -6), 12, 12);

			// Σχεδιάζει το σημείο που ήταν ο αντίπαλος κατά την επίθεση.
			paint.fillOval((int) (expectedPoint.x - 4), (int) (expectedPoint.y - 4), 8, 8);

			paint.setColor(Color.gray);
			// Σχεδιάζει μια γραμμή από το σημείο εκκίνησης μέχρι το σημείο που ήταν ο
			// αντίπαλος
			paint.drawLine((int) startPoint.x, (int) startPoint.y, (int) expectedPoint.x, (int) expectedPoint.y);
			// Σχεδιάζει μια γραμμή από την αρχή μέχρι το σημείο που βρέθηκε ο
			// αντίπαλος.
			paint.setColor(Color.ORANGE);
			paint.drawLine((int) startPoint.x, (int) startPoint.y, (int) hitTargetPoint.x, (int) hitTargetPoint.y);
		}
		paintAttack.clear();

	} // end of drawCompleteAttackGraphics(Graphics2D)

	private final List<Attack> paintAttack = new ArrayList<>();

	public void onRoundEnded(RoundEndedEvent event) {
		// Σβήνει όλες τις εικονικές επιθέσεις προς τους αντιπάλους.
		_mineVirtualattacks.clear();

	} // end of onRoundEnded(roundEndedEvent)

	private void virtualAttackUpdate(long timeNow) {
		Iterator<Attack> it = _mineVirtualattacks.iterator();
		while (it.hasNext()) {
			Attack attack = it.next();

			if (attack.goesToTarget()) {
				// Αν η εικονική επίθεση έχει φτάσει στο στόχο της, τότε την αφαιρεί από
				// το σύστημα και ενημερώνει τα όπλα που την χρειάζονται για την
				// εκπαίδευση τους.
				attack.saveTargetInfo(timeNow);

				if (attack._isPainted) {
					paintAttack.clear();
					// υπάρχει πάντα μόνο μια επίθεση προς εμφάνιση.
					paintAttack.add(attack);
				}
				sendAttackToListeners(attack);
				it.remove();
			}

		}
	} // end of virtualAttackUpdate(long time)

	public void onNewTurnEvent(StatusEvent event) {
		// Ενημερώνει τις εικονικές επιθέσεις από το robot μας προς τους αντιπάλους.
		virtualAttackUpdate(event.getTime());
		_mineVirtualattacks.forEach((attack) -> {
			attack.onStatus(event);
		});

	} // end of onStatus(StatusEvent)

	public void addNewLearningAttackListener(INewLearningAttackFoundListener listener) {
		iNewLearningAttackFoundListeners.add(listener);
	} // end of addNewLearningAttackFoundListener(INewLearningAttackFoundListener
		// )

	public void removeNewLearningAttackListener(INewLearningAttackFoundListener listener) {
		iNewLearningAttackFoundListeners.remove(listener);
	} // end of addNewLearningAttackFoundListener(INewLearningAttackFoundListener)

	private ArrayList<INewLearningAttackFoundListener> iNewLearningAttackFoundListeners = new ArrayList<INewLearningAttackFoundListener>();

	/**
	 * Στέλνει τις ολοκληρωμένες επιθέσεις προς εκπαίδευση.
	 * 
	 * @param attack
	 */
	private void sendAttackToListeners(Attack attack) {
		for (INewLearningAttackFoundListener listener : iNewLearningAttackFoundListeners) {
			listener.onNewLearningAttackFound(attack);
		}

	} // end of sendAttackToGunForLearn(Attack)

	public void clearPaintBuffer() {
		paintAttack.clear();

	}
} // end of VirtualAttackController
