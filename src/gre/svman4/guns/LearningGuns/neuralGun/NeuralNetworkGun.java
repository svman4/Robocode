package gre.svman4.guns.LearningGuns.neuralGun;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import gre.svman4.attack.Attack;
import gre.svman4.guns.CalculateBulletPower;
import gre.svman4.guns.GunInformation;
import gre.svman4.guns.ICalculateBulletPower;
import gre.svman4.guns.LearningGuns.LearningGun;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.NeuralNetwork;
import gre.svman4.useful.RobotState;
import robocode.Rules;
import robocode.util.Utils;

/**
 * <p>
 * Όπλο που κρατάει στοιχεία σχετικά με την κίνηση του αντιπάλου ώστε να έχει
 * καλύτερη πιθανότητα επιτυχής στόχευσης του.<br>
 * Χρησιμοποίει&nbsp; neural network για την επιλογή της γωνίας βολής.<br>
 * Μπορεί να εκπαιδευτεί μέσω της learn(Attack) και να προσαρμόζει την επίθεση
 * του στο συγκεκριμμένο αντίπαλο.
 * </p>
 *
 * <ul>
 * <li>11/5/2017 - <b>Αρχή σχεδίασης όπλου.</b><br>
 * Δημιουργία της δομής του όπλου</li>
 * </ul>
 * <p>
 * <strong>Βελτιώσεις</strong>
 * </p>
 * <ol>
 * <li>Χρήση της EnemyInfo για να αλλάζει το αποτέλεσμα στόχευσης ανάλογα με τον
 * αντίπαλο.</li>
 * <li>Οι είσοδοι του όπλου (από τους οποίους θα παίρνει πληροφορίες)&nbsp;<br>
 * Οι παράμετροι θα πρέπει να κανονικοποιούνται (normalize) για την σωστή
 * λειτουργία του αλγορίθμου.
 * <ol>
 * <li>Απόσταση του αντιπάλου από το robot μας</li>
 * <li>Ταχύτητα αντιπάλου αν κινούνταν παράλληλα σε εμάς</li>
 * <li>Ταχύτητα αντιπάλου αν κινούνταν κάθετα σε εμάς</li>
 * <li>Σχετική θέση του αντιπάλου (OnCenter, NearWall, NearCenter)</li>
 * <li>Ταχύτητα ή δύναμη σφαίρας που θα χρησιμοποιηθεί.</li>
 * </ol>
 * </li>
 * <li>Έξοδοι<br>
 * Σαν έξοδο το νευρωνικό δίκτυο θα έχει ένα σύνολο εξοδών που θα περιγράφουν το
 * βαθμό της πιθανότητας ο στόχος να είναι σε αυτό.&nbsp;</li>
 * <li>Δημιουργία όπλου σε νέο thread, ειδικά την εκπαίδευση</li>
 * </ol>
 *
 * @date 27 Ιουν 2015
 *
 * @author svman4
 */
public class NeuralNetworkGun extends LearningGun {
	/**
	 * 
	 */
	private static final int			HIDDEN_LAYER_NUMBER					= 3;

	private static final int			HIDDEN_LAYER_NEURON_NUMBER	= 20;

	private static final int			INPUT_NUMBER								= 8;

	private static final int			OUTPUT_NUMBER								= 61;

	private static final double		NEURAL_NETWORK_ERROR_RATE		= 2;
	@SuppressWarnings("unused")
	private Rectangle2D.Double		_battlefield;
	private ICalculateBulletPower	bulletPowerCalculator;
	private static NeuralNetwork	network;
	double												paintAngle									= 0;
	public NeuralNetworkGun(RobotState me ) {
		super(me);
		network = new NeuralNetwork(INPUT_NUMBER, HIDDEN_LAYER_NEURON_NUMBER,
				HIDDEN_LAYER_NUMBER, OUTPUT_NUMBER, NEURAL_NETWORK_ERROR_RATE);
		bulletPowerCalculator = new CalculateBulletPower();
	} // end of NeuralNetworkGun

	public NeuralNetworkGun(RobotState me,
			ICalculateBulletPower bulletPowerCalculator ) {
		this(me);
		this.bulletPowerCalculator = bulletPowerCalculator;
	} // end of constructor(RobotState,ICalculateBulletPower)

	@Override
	public GunInformation getFiringInformation() {
		if (_target == null || _target.alive == false) {
			// Αν ο στόχος είναι νεκρός ή δεν έχει ορισθεί ακόμη επιστρέφει χωρίς
			// αποτέλεσμα.
			return null;
		}
		double mapMineX = map(0, 600, _mineRobot.x, -1, 1);
		double mapMineY = map(0, 600, _mineRobot.y, -1, 1);
		double mapTargetX = map(0, 600, _target.x, -1, 1);
		double mapTargetY = map(0, 600, _target.y, -1, 1);

		double distanceToTarget = _mineRobot.distance(_target);
		@SuppressWarnings("unused")
		double mapDistance = map(0, 1000, distanceToTarget, NeuralNetwork.MIN_VALUE,
				NeuralNetwork.MAX_VALUE);

		double targetEnergy = map(0, 150, _target.energy, NeuralNetwork.MIN_VALUE,
				NeuralNetwork.MAX_VALUE);

		double literalSpeed = _mineRobot.getLateralVelocity(_target);
		double targetLiteralSpeed = map(0, 8, literalSpeed, NeuralNetwork.MIN_VALUE,
				NeuralNetwork.MAX_VALUE);

		double advanceSpeed = _mineRobot.getAdvancingVelocity(_target);
		double targetAdvanceSpeed = map(0, 8, advanceSpeed, NeuralNetwork.MIN_VALUE,
				NeuralNetwork.MAX_VALUE);
		double targetVelocity = map(0, 8, _target.velocity, NeuralNetwork.MIN_VALUE,
				NeuralNetwork.MAX_VALUE);
		// double inputs[] = { mapDistance, targetVelocity, targetEnergy,
		// targetLiteralSpeed, targetAdvanceSpeed };
		double inputs[] = { mapMineX, mapMineY, mapTargetX, mapTargetY,
			targetEnergy, targetVelocity, targetLiteralSpeed, targetAdvanceSpeed };
		ArrayList<Double> output = network.predict(inputs);

		// Θεωρούμε το μεσαίο πιο σημαντικό, μέχρι να βρεθεί το σημαντικότερο.
		// Σημαντικότερο είναι αυτό με την μεγαλύτερη αξία, μιας και σε αυτή τη
		// γωνία έχει εμφανιστεί περισσότερες φορές ο στόχος.
		int mostVisitedBin = ((OUTPUT_NUMBER - 1) / 2);

		double bestValue = output.get(mostVisitedBin);
		for (int i = 0; i < OUTPUT_NUMBER; i++) {

			if (output.get(i) > bestValue) {
				bestValue = output.get(i);
				mostVisitedBin = i;
			}
		}

		GunInformation answer = new GunInformation();
		answer.bulletPower = bulletPowerCalculator.calculate(_mineRobot, _target);

		answer.shootingAngle = getShootingAngle(mostVisitedBin, answer.bulletPower);
		paintAngle = answer.shootingAngle;
		return answer;
	} // end of getFiringInformation()

	@Override
	public String getName() {
		return "Neural Network Gun";
	} // end of getName()

	/**
	 * Επιστρέφει τη γωνία στόχευσης.
	 * 
	 * @param mostVisitedBin
	 * @return Η γωνία στόχευσης σε rad.
	 */
	private double getShootingAngle(int mostVisitedBin, double bulletPower) {
		double directAngle = _mineRobot.getAngleTo(_target);

		double binWidth = _target.getMaxEscapeAngle(Rules.getBulletSpeed(1))
				/ (double) ((OUTPUT_NUMBER - 1) / 2);

		double angle = _mineRobot.getLateralDirection(_target) * binWidth
				* (mostVisitedBin - ((OUTPUT_NUMBER - 1) / 2));

		double shootingAngle = directAngle + angle;
		return shootingAngle;
	}

	private double map(	double min, double max, double value, double mapMin,
											double mapMax) {
		double answer = (value - min) / (max - min) * (mapMax - mapMin) + mapMin;
		if (answer > mapMax) {
			answer = mapMax;
		} else if (answer < mapMin) {
			answer = mapMin;
		}
		return answer;
	} // end of map(double,double,double,double,double)

	@Override
	public void onNewLearningAttackFound(Attack attack) {
		double mineRobotX = attack.shooterLog.robotPoint.x;
		double mapMineX = map(0, 600, mineRobotX, -1, 1);
		double mineRobotY = attack.shooterLog.robotPoint.y;
		double mapMineY = map(0, 600, mineRobotY, -1, 1);
		double targetRobotX = attack.targetLog.robotPoint.x;
		double mapTargetX = map(0, 600, targetRobotX, -1, 1);
		double targetRobotY = attack.targetLog.robotPoint.y;
		double mapTargetY = map(0, 600, targetRobotY, -1, 1);
		double targetEn = attack.targetLog.robotEnergy;
		// double mineEn = attack._shooterLog.robotEnergy;
		double targetVelocity = attack.targetLog.robotPoint.velocity;

		double distanceToTarget = attack.shooterLog.robotPoint
				.distance(attack.targetLog.robotPoint);

		@SuppressWarnings("unused")
		double mapDistance = map(0, 1000, distanceToTarget, NeuralNetwork.MIN_VALUE,
				NeuralNetwork.MAX_VALUE);

		double targetEnergy = map(0, 150, targetEn, NeuralNetwork.MIN_VALUE,
				NeuralNetwork.MAX_VALUE);

		double literalSpeed = attack.shooterLog.literalVelocity;
		double targetLiteralSpeed = map(0, 8, literalSpeed, NeuralNetwork.MIN_VALUE,
				NeuralNetwork.MAX_VALUE);

		double advanceSpeed = attack.shooterLog.advancingVelocity;
		double targetAdvanceSpeed = map(0, 8, advanceSpeed, NeuralNetwork.MIN_VALUE,
				NeuralNetwork.MAX_VALUE);
		double inputs[] = { mapMineX, mapMineY, mapTargetX, mapTargetY,
			targetEnergy, targetVelocity, targetLiteralSpeed, targetAdvanceSpeed };
		// double inputs[] = { mapDistance, targetVelocity, targetEnergy,
		// targetLiteralSpeed, targetAdvanceSpeed };

		// Υπολογισμός των εξόδων που θα πρέπει να έχει το νευρωνικό
		final double directAngle = attack.shooterLog.robotPoint
				.getAngleTo(attack.targetLog.robotPoint);

		final double offsetAngle = attack.shooterLog.robotPoint
				.getAngleTo(attack.hitTargetLog.robotPoint) - directAngle;

		final double factor = Utils.normalRelativeAngle(offsetAngle)
				/ attack.shooterLog.robotPoint.getMaxEscapeAngle(attack.velocity)
				* attack.shooterLog.robotPoint
						.getLateralDirection(attack.targetLog.robotPoint);

		int factorIndex = (int) limit(0,
				factor * ((OUTPUT_NUMBER - 1) / 2) + ((OUTPUT_NUMBER - 1) / 2),
				OUTPUT_NUMBER - 1);

		double outputs[] = new double[OUTPUT_NUMBER];
		 for (int offsetCount = 0; offsetCount < OUTPUT_NUMBER; offsetCount++) {
		 double value = rollingAvg(outputs[offsetCount],
		 1 / ((Math.pow(factorIndex - offsetCount, 2)) + 1), 100, 1);
		 outputs[offsetCount] = value;
		 }
		//outputs[factorIndex] = 1;
		network.train(inputs, outputs);

	}

	@Override
	public void onPaint(Graphics2D paint) {
		if (_target == null || _target.alive == false) {
			return;
		}

		double mapMineX = map(0, 600, _mineRobot.x, -1, 1);
		double mapMineY = map(0, 600, _mineRobot.y, -1, 1);
		double mapTargetX = map(0, 600, _target.x, -1, 1);
		double mapTargetY = map(0, 600, _target.y, -1, 1);

		double distanceToTarget = _mineRobot.distance(_target);
		@SuppressWarnings("unused")
		double mapDistance = map(0, 1000, distanceToTarget, NeuralNetwork.MIN_VALUE,
				NeuralNetwork.MAX_VALUE);

		double targetEnergy = map(0, 150, _target.energy, NeuralNetwork.MIN_VALUE,
				NeuralNetwork.MAX_VALUE);

		double literalSpeed = _mineRobot.getLateralVelocity(_target);
		double targetLiteralSpeed = map(0, 8, literalSpeed, NeuralNetwork.MIN_VALUE,
				NeuralNetwork.MAX_VALUE);

		double advanceSpeed = _mineRobot.getAdvancingVelocity(_target);
		double targetAdvanceSpeed = map(0, 8, advanceSpeed, NeuralNetwork.MIN_VALUE,
				NeuralNetwork.MAX_VALUE);
		double targetVelocity = map(0, 8, _target.velocity, NeuralNetwork.MIN_VALUE,
				NeuralNetwork.MAX_VALUE);
		// double inputs[] = { mapDistance, targetVelocity, targetEnergy,
		// targetLiteralSpeed, targetAdvanceSpeed };
		double inputs[] = { mapMineX, mapMineY, mapTargetX, mapTargetY,
			targetEnergy, targetVelocity, targetLiteralSpeed, targetAdvanceSpeed };
		ArrayList<Double> bins = network.predict(inputs);
		assert bins != null;
		assert bins.size() > 0;

		// Υπολογίζει την μικρότερη και μεγαλύτερη τιμή που έχει ο πίνακας.
		// Χρησιμοποιείται για την επιλογή του χρώματος.
		double maxValueBins = bins.get(0);
		double minValueBins = bins.get(0);
		for (int j = 1; j < bins.size(); j++) {
			if (bins.get(j) < minValueBins) {
				minValueBins = bins.get(j);
			} else if (bins.get(j) > maxValueBins) {
				maxValueBins = bins.get(j);
			}
		}

		FieldPoint temp1 = new FieldPoint();
		for (int j = 0; j < bins.size(); j++) {
			// Για κάθε κελί που υπάρχει στο φάκελο σχεδιάζει μια κουκκίδα. Όσο πιο
			// πράσινη τόσο πιο πιθανό να είναι εκεί ο αντίπαλος.
			double angle = getShootingAngle(j, 3);
			temp1.setLocation(_mineRobot.project(distanceToTarget - 10, angle));
			paint.setStroke(getStroke(minValueBins, bins.get(j), maxValueBins));
			paint.setColor(getColor(minValueBins, bins.get(j), maxValueBins));
			paint.fillOval((int) temp1.x - 2, (int) temp1.y - 2, 4, 4);
		}
		paint.setColor(Color.YELLOW);
		temp1.setLocation(_mineRobot.project(distanceToTarget - 18, paintAngle));

		paint.fillOval((int) temp1.x - 3, (int) temp1.y - 3, 6, 6);
		// paint.drawLine((int) temp1.x, (int) temp1.y, (int) temp0.x, (int)
		// temp0.y);
		// Σχεδιάζει μια γραμμή για να δείξει που υπέδειξε να γίνει η στόχευση την
		// τελευταία φορά που ζητήθηκε.
	}

	/**
	 * Ενημερώνει το όπλο για τις διαστάσεις του πεδίου μάχης.
	 *
	 * @param _battleField
	 */
	public void setBattleField(Rectangle2D.Double _battleField) {
		this._battlefield = _battleField;
	} // end of setBattleField(Rectangle2D.Double)

	public void setBulletPowerCalculator(ICalculateBulletPower bulletPowerCalculator) {
		this.bulletPowerCalculator = bulletPowerCalculator;
	}

} // end of class NeuralNetworkGun
