package gre.svman4.guns.LearningGuns.neuralGun;

import gre.svman4.attack.Attack;
import gre.svman4.guns.GunInformation;
import gre.svman4.guns.NewTargetEvent;
import gre.svman4.guns.LearningGuns.LearningGun;
import gre.svman4.useful.RobotState;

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

	public NeuralNetworkGun(RobotState me ) {
		super(me);
		throw new RuntimeException("Uncomplete function");
		// Πρέπει να σχεδιάζεται η δομή.
	} // end of NeuralNetworkGun

	@Override
	public String getName() {
		return "Neural Network Gun";
	} // end of getName()

	@Override
	public GunInformation getFiringInformation() {
		GunInformation answer = new GunInformation();
		answer.bulletPower = 1;
		answer.shootingAngle = _mineRobot.getAngleTo(_target);
		return answer;
	} // end of getFiringInformation()

	@Override
	public void onNewTargetEvent(NewTargetEvent newTargetEvent) {
		throw new RuntimeException("Uncomplete function");
		// TODO Auto-generated method stub

	}

	@Override
	public void onNewLearningAttackFound(Attack attack) {
		throw new RuntimeException("Uncomplete function");
		// TODO Auto-generated method stub

	}

} // end of class NeuralNetworkGun
