package gre.svman4;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import gre.svman4.morfeas.EnemyState;
import gre.svman4.morfeas.EnemyWaveBullet;
import gre.svman4.morfeas.GuessFactorTargetingGun;
import gre.svman4.morfeas.Gun;
import gre.svman4.morfeas.LinearTargetingGun;
import gre.svman4.morfeas.MineWaveBullet;
import gre.svman4.morfeas.MinimumRiskMovement;
import gre.svman4.morfeas.Movement;
import gre.svman4.morfeas.OneVsOneMovementStrategy;
import gre.svman4.morfeas.RamMovement;
import gre.svman4.morfeas.VirtualBullet;
import gre.svman4.morfeas.WaveSurfer;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.RobotState;
import robocode.AdvancedRobot;
import robocode.BattleEndedEvent;
import robocode.BulletHitBulletEvent;
import robocode.BulletHitEvent;
import robocode.DeathEvent;
import robocode.HitByBulletEvent;
import robocode.RobotDeathEvent;
import robocode.RoundEndedEvent;
import robocode.Rules;
import robocode.ScannedRobotEvent;
import robocode.StatusEvent;
import robocode.util.Utils;

/**
 * 
 * <ol>
 * <li>26/12/2018
 * <ul>
 * <li>Εισαγωγή relativePosition segmentation στο Wave surfer</li>
 * <li>Διόρθωση σφαλμάτων στό κώδικα για την αποφύγη των κυμάτων επίθεσης (Wave
 * surfer).</li>
 * </ul>
 * </li>
 * <li>25/12/2018 - <b>Εισαγωγή relativePosition segmentation στο όπλο Guess
 * factor gun</b> <br>
 * Ανάλυση του profile κίνησης του αντιπάλου με βάση τη σχετική του θέση στο
 * πεδίο μάχης.
 * <li>22/12/2018 - <b>Εισαγωγή moveTime segmentation στο όπλο GuessFactor gun
 * </b><br>
 * Ανάλυση του profile κίνησης του αντιπάλου ανάλογα με το χρόνο που έχει
 * περάσει από την τελευταία στάση του.</li>
 * <li>19/12/2018 - <b>Αφαίρεση κώδικα για Virtual bullet</b><br>
 * Πλέον χρησιμοποιεί μόνο το Guess Factor Gun και δε χρειάζεται η αξιολόγηση
 * των όπλων.</li>
 * </ol>
 *
 * <h1>Βελτιώσεις</h1>
 *
 * <ol>
 * <li>Εισαγωγή νέων segmentation στο Guess factor Gun</li>
 * <li>Αποθήκευση των στοιχείων στόχευσης και αποφυγής που ξέρουμε για κάθε
 * αντίπαλο σε αρχείο.</li>
 * <li><b>Βελτίωση κίνησης</b><br>
 * <ol>
 *
 * <li>Έλεγχος απόστασης από τον αντίπαλο</li>
 *
 * </ol>
 * </ol>
 * 
 * @version 1.4.2
 *          <ul>
 * 
 *          <li><b>Κίνηση</b><br>
 *          <ul>
 *          <li>Wave surfer<br>
 *          <ol>
 *          <li><b>Distance</b><br>
 *          Η απόσταση του αντιπάλου από το robot</li>
 *          <li><b>Mine Velocity</b><br>
 *          Η ταχύτητα του robot μας όταν πυροβόλησε ο αντίπαλος.</li>
 *          <li><b> relative position on battleField</b><br>
 *          Η σχετική θέση του robot μας στο πεδίο μάχης την ώρα που πυροβόλησε
 *          ο αντίπαλος.</li>
 *          </ol>
 *          </li>
 *          </ul>
 *
 *          </li>
 *          <li><b>Στόχευση</b><br>
 *          <ul>
 *          <li>Guess Factor gun
 *          <ol>
 *          <li><b>Distance</b><br>
 *          Η απόσταση του αντιπάλου</li>
 *          <li><b>enemyVelocity</b><br>
 *          Η ταχύτητα του αντιπάλου</li>
 *          <li><b>moveTime</b><br>
 *          Ο χρόνος απο την τελευταία στάση του αντιπάλου</li>
 *          <li><b>relativePositionOnBattleField</b><br>
 *          Η σχετική θέση του αντιπάλου στο πεδίο μάχης.<br>
 *          <i>onCenter=1</i>,<i>nearWall=2</i>,<i>nearCorner</i></li>
 *          </ol>
 *          </li>
 *          </ul>
 *
 *
 *          </li>
 * 
 *          </ul>
 * @version 1.4.1
 *
 *          <h1>Βελτίωση στη κίνηση του robot.</h1>
 *
 *          <ol>
 *          <li><b>Βελτίωση κώδικα για την κίνηση του morfea.</b></li>
 *          <li><b>Βελτίωση ανάλυσης και αξιολόγησης της κίνησης του αντιπάλου.
 *          </b></li>
 *          <li>Το <b> literalDirection </b> να αποθηκεύεται σε buffer ώστε στην
 *          ανίχνευση νέας επίθεσης να βρίσκουμε το σωστό(Η επίθεση ανιχνεύεται
 *          1 γύρω μετά που θα εκδηλωθεί).</li>
 *          <li><b>Προσπάθεια βελτίωσης κώδικα</b></li>
 *          <li>Βελτίωση κώδικα αποφυγή περιττών γραμμών κώδικα, και σμίκρυνση
 *          του μεγέθους του κώδικα.</li>
 *          </ol>
 *
 *          <p>
 * @version 1.5
 *          </p>
 *
 *          <ol>
 *          <li>Προσπάθεια υλοποίησης όπλου GuessFactorTargetingGun</li>
 *          <li>Διόρθωση μερικών σφαλμάτων που υπήρχαν στο guessFactorGun.</li>
 *          <li>Βελτίωση στόχευσης.</li>
 *          <li>Βελτίωση του <b>literalDirection</b>.</li>
 *          <li>Έτσι έχουμε καλύτερη ανάγνωση της κίνησης του αντιπάλου με
 *          αποτέλεσμα την καλύτερη στόχευση και την καλύτερη αποφυγή των
 *          επιθέσεων του.</li>
 *          </ol>
 *
 *          <p>
 *          <br>
 *          @version 1.4
 *          </p>
 *
 *          <ul style="list-style-type:square">
 *          <li>Create segmentation on EnemyWave</li>
 *          <li>Ανάλυση επιθέσεων ανά ταχύτητα του robot όχι του αντιπάλου) και
 *          την γωνία μεταξύ του αντιπάλου και του robot.</li>
 *          </ul>
 *
 *          <p>
 *          Morfeas - a robot by (Manos Gerakianakis , svman4)
 *          </p>
 */
public class Morfeas extends AdvancedRobot {

	private static final double												WALL_MARGIN											= 60;

	private static boolean														_showBattleField								= true;

	public static Rectangle2D													_battleField;
	/**
	 * Περιέχει όλους τους αντιπάλους που υπάρχουν στο χώρο. Σε λειτουργία ή όχι.
	 */
	private static final HashMap<String, EnemyState>	_enemies												= new HashMap<String, EnemyState>();
	// -----------------Συγκεντρωτικά στοιχεία για την βελτίωση του robot.
	/**
	 * Περιέχει όλες τις ενεργές επιθέσεις που έχουν καταγραφεί απο τον ή τους
	 * αντιπάλους.
	 */
	static ArrayList<EnemyWaveBullet>									_enemyWaves											= new ArrayList<EnemyWaveBullet>();

	/**
	 * Περιέχει τα όπλα που μπορούν να χρησιμοποιηθούν απο το robot.
	 */
	private static ArrayList<Gun>											_guns;
	// private static Vector<Gun> _guns;
	/**
	 * Το όπλο που χρησιμοποίειται απο το robot.
	 */
	private static Gun																_mainGun												= new LinearTargetingGun();
	/**
	 * Περιέχει την τρέχον θέση του robot.
	 */
	static RobotState																	_me															= new RobotState();
	/**
	 * Περιέχει όλες τις ενεργές επιθέσεις που έχουν γίνει προς τον ή προς τους
	 * αντίπαλους.
	 */
	static ArrayList<MineWaveBullet>									_mineWaves											= new ArrayList<MineWaveBullet>();

	/**
	 * Περιέχει όλες τις στρατηγικές κίνησης που μπορεί να επιλέξει το robot.
	 */
	static HashMap<String, Movement>									_movement												= new HashMap<String, Movement>();
	/**
	 * Περιγράφει τα χώρο που μπορεί να κινηθεί το robot.
	 */
	static Rectangle2D.Double													_movingPlace;
	/**
	 * Δείχνει αν πρέπει να εμφανίζονται οι πληροφορίες στόχευσης στο πεδίο μάχης.
	 */
	private static boolean														_showGun												= true;
	/**
	 * Δείχνει αν πρέπει να εμφανίζονται οι πληροφορίες κίνησης στο πεδίο μάχης.
	 */
	private static boolean														_showMovement										= true;
	/**
	 * Δείχνει αν πρέπει να εμφανίζονται οι πληροφορίες εντοπισμού στο πεδίο
	 * μάχης.
	 */
	private static boolean														_showRadar											= true;
	/**
	 * Δείχνει την μέγιστη ενέργεια που μπορεί να έχει ο αντίπαλος για να μπορεί
	 * να ξεκινήσει επίθεση RAM.
	 */
	public static double															TARGET_ENERGY_LIMIT_RAM					= 3;
	/**
	 * Περιγράφει τον αντίπαλο που σημαδεύουμε.
	 */
	private static EnemyState													_target													= new EnemyState(
			"", 0);
	// TODO Ti einai auto?
	public int																				DISTANCE_FOR_RELATIVE_POSITION	= 80;

	/**
	 * Το όριο κάτω απο το οποίο απαγορεύεται το robot να πυροβολήσει.
	 */
	private final float																_shootingEnergyLimit						= 3;
	/**
	 * Το όριο απόκλισης απο τις ακριβείς μοίρες που πρέπει να έχει γυρίσει το
	 * όπλο.
	 */
	private final double															_gunTurningRemainingLimit				= 2;

	/**
	 * Η στρατηγική κίνησης που χρησιμοποιεί το robot.
	 */
	private Movement																	_mainMovement;

	/**
	 * Η στρατηγική που ακολουθεί το robot
	 */
	private Strategy																	_strategy;
	private final ArrayList<VirtualBullet>						_virtualBullets									= new ArrayList<>();

	private void doJobsOnStart() {
	
		// TODO Read and set all attribute to robot.
		// Εισάγει τα όρια κίνησης του robot.
		_battleField = new Rectangle2D.Double(0, 0, getBattleFieldWidth(),
				getBattleFieldHeight());
		_movingPlace = new Rectangle2D.Double(WALL_MARGIN, WALL_MARGIN,
				getBattleFieldWidth() - 2 * WALL_MARGIN,
				getBattleFieldHeight() - 2 * WALL_MARGIN);
		// Ανεξάρτητη κίνηση του όπλου απο το σώμα του robot.
		setAdjustGunForRobotTurn(true);
		// Ανεξάρτητη κίνηση του radar απο το όπλο.
		setAdjustRadarForGunTurn(true);
		setMoves();

		/* Εισάγει στο robot τα όπλα που μπορεί να χρησιμοποιήσει. */
		setGuns();
	} // end of doJobsOnStart()

	private void setMoves() {

		MinimumRiskMovement minimumRiskMovement = new MinimumRiskMovement(_me,
				_movingPlace, _enemies);
		_movement.put(minimumRiskMovement.getName(), minimumRiskMovement);

		RamMovement ramMovement = new RamMovement(_me, _target);
		_movement.put(ramMovement.getName(), ramMovement);

		WaveSurfer waveSurfer = new WaveSurfer(_me, _battleField, _target,
				_enemyWaves);
		_movement.put(waveSurfer.getName(), waveSurfer);

	} // end of setMoves()

	private void setGuns() {
		_guns = new ArrayList<>();
		// Το robot έχει μόνο ένα όπλο.
		_guns.add(new GuessFactorTargetingGun());
		_mainGun = _guns.get(0);
	} // end of setGuns()

	/**
	 * Δημιουργεί μια νέα εικονική επίθεση προς τον επιλεγμένο στόχο (target)
	 *
	 * @param paint
	 *          Aν αυτή η επίθεση σχεδιαστεί.
	 */
	private void createNewMineWaveToTarget(boolean paint) {
		MineWaveBullet mWave = new MineWaveBullet();
		mWave.bulletVelocity = Rules.getBulletSpeed(calculateBulletPower(_target));
		mWave.directAngle = _me.getAngleTo(_target);
		mWave.distanceTraveled = 0;
		mWave.enemy = _target;
		mWave.fireTime = getTime();
		mWave.fireLocation = new FieldPoint(_me);
		mWave.distanceToEnemyPosition = _me.distance(_target);
		mWave.enemyVelocity = _target.velocity;
		mWave.lastEnemyVelocity = _target.lastVelocity;
		mWave.mineRobotVelocity = _me.velocity;
		mWave.lateralDirection = _target.lateralDirection;
		mWave.moveTime = _target.moveTime;
		mWave.relativePosition = _target.relativePosition;
		mWave.paint = paint;
		_mineWaves.add(mWave);
	} // end of createNewMineWave()

	@Override
	public void onBattleEnded(BattleEndedEvent event) {
		_enemies.values().forEach((enemy) -> {
			// H saveProfiles toFile δημιουργεί μεγάλο αρχείο και δε μπορούμε να
			// αποθηκεύουμε πολλούς αντιπάλους.
			// enemy.saveProfilesToFile(this);
		}); // TODO Save enemies data to separ ate file
	} // end of onBattleEnd(BattleEndedEvent)

	/**
	 * Δημιουργεί εικονικές σφαίρες για την αξιολόγηση κάθε όπλου. Κάθε φορά που
	 * καλείται στοχεύει και πυροβολεί το στόχο(<i>target</i>) με κάθε όπλο που
	 * έχει το robot στο πίνακα <i>_gun</i>.
	 *
	 * @param bulletPower
	 *          Η δύναμη της σφαίρας .
	 */
	@SuppressWarnings("unused")
	private void createNewVirtualBullets(double bulletPower) {
		// // εκτοξεύει εικονικές σφαίρες για την δοκιμή καλύτερου όπλου.
		Iterator<Gun> it = _guns.iterator();
		int gunNumber = 0;
		while (it.hasNext()) {
			VirtualBullet vBullet = new VirtualBullet(_me.x, _me.y);
			Gun tempGun = it.next();
			tempGun.gunShootingCounter++;
			vBullet.heading = tempGun.getFiringAngle(_me, _target, bulletPower);
			vBullet.velocity = Rules.getBulletSpeed(bulletPower);
			vBullet.target = _target;
			vBullet.gunNumber = gunNumber;
			_virtualBullets.add(vBullet);
			gunNumber++;
		}
	} // end of createNewVirtualBullets(double)

	/**
	 * Βρίσκει το καλύτερο(στατιστικά) όπλο που θα χρησιμοποιηθεί γι αυτό τον
	 * αντίπαλο. Για να λειτουργήσει θα πρέπει να καλείται η
	 * <b>createNewVirtualBullets</b> σε κάθε νέα επίθεση, και η
	 * <b>updateVirtualBullets</b> στο onStatus για την ανανέωση.
	 */
	@SuppressWarnings("unused")
	private void findBetterGunForThisTarget() {
		long bestScore = -1;
		int gunNumber = 0;

		Iterator<Gun> i = _guns.iterator();
		// Morfeas.mainGun = guns.get(0);
		while (i.hasNext()) {
			Gun gun = i.next();
			if (_target.hits[gunNumber] > bestScore) {
				bestScore = _target.hits[gunNumber];
				Morfeas._mainGun = gun;
			}
			gunNumber++;
		}
	} // end of findBetterGunForThisTarget.

	/**
	 * Σχεδιάζει τις εικονικές σφαίρες.
	 */
	@SuppressWarnings("unused")
	private void drawVirtualBullets(Graphics2D g) {
		_virtualBullets.stream().map((virtualBullet) -> {
			g.setColor(_guns.get(virtualBullet.gunNumber).getColor());
			return virtualBullet;
		}).forEachOrdered((virtualBullet) -> {
			g.fillOval((int) virtualBullet.x - 3, (int) virtualBullet.y - 3, 6, 6);
		});
	}

	/**
	 * Καταχωρεί μια καινούργια επίθεση του αντιπάλου, μαζί με τα απαραίτητα
	 * στοιχεία που χρειάζονται για την ενημέρωση του συστήματος.
	 *
	 * @param enemy
	 *          Ο αντίπαλος που ξεκίνησε την επίθεση
	 * @param looseEnergy
	 *          Η ενέργεια που έχασε ο αντίπαλος όταν ξεκίνησε την επίθεση.
	 */
	private void createNewEnemyWave(EnemyState enemy, double looseEnergy) {
		EnemyWaveBullet ew = new EnemyWaveBullet();
		ew.fireTime = getTime() - 1;
		ew.enemy = enemy;
		ew.bulletVelocity = Rules.getBulletSpeed(looseEnergy);
		ew.distanceTraveled = Rules.getBulletSpeed(looseEnergy);
		ew.lateralDirection = ((int) enemy.surfDirections.getBeforeLastValue());
		ew.directAngle = ((double) enemy.surfAbsBearing.getBeforeLastValue());
		ew.fireLocation = (FieldPoint) enemy.clone(); // last tick
		ew.mineRobotVelocity = Math.abs(_me.velocity);
		ew.distanceToEnemyPosition = _me.distance(enemy);
		ew.relativePosition = _me.relativePosition;
		_enemyWaves.add(ew);
	} // end of createNewEnemyWave

	/**
	 * Υπολογίζει και επιστρέφει τη σχετική θέση του σημείου που δίνεται στο πεδίο
	 * μάχης.
	 *
	 * @param point
	 *          Το σήμειο που μας ενδιαφέρει.
	 * @return ON_CENTER = 0, αν βρίσκεται στο κέντρο<br>
	 *         NEAR_WALL = 1, αν βρίσκεται κοντά σε τοίχο<br>
	 *         NEAR_CORNER = 2, αν βρίσκεται σε γωνία
	 */
	private int getRelativePosition(FieldPoint point) {
		int temp = 0;

		if (point.x < DISTANCE_FOR_RELATIVE_POSITION
				|| point.x > (getBattleFieldWidth() - DISTANCE_FOR_RELATIVE_POSITION)) {
			// Το σημείο βρίσκεται κοντά στον ένα από τους δύο οριζόντιούς τοίχους.
			temp += 1;
		}
		if (point.y < DISTANCE_FOR_RELATIVE_POSITION
				|| point.y > (getBattleFieldHeight()
						- DISTANCE_FOR_RELATIVE_POSITION)) {
			// Το σημείο βρίσκεται κοντά στον ένα πό τους δύο κάθετους τοίχους.
			temp += 1;
		}
		return temp;
	} // end of getPointRelativePosition(FieldPoint)

	/**
	 * Υπολογίζει την δύναμη της σφαίρας για την επίθεση. Η δύναμη της σφαίρας
	 * είναι συνάρτηση της απόστασης απο τον αντιπάλο που στοχεύουμε ή την
	 * ενέργεια του αντιπάλου.
	 *
	 * @param enemy
	 *          Ο αντίπαλος στον οποίο θα επιτεθούμε.
	 * @return Η δύναμη της σφαίρας (και όχι η ταχύτητα).
	 */
	private double calculateBulletPower(EnemyState enemy) {
		if (enemy == null) {
			return 0;
		}
		double distance;
		double answer;

		distance = enemy.distance(_me);
		answer = Math.min(2 * (300 / distance), enemy.energy / 3);
		return answer;
	} // end of calculateBulletPower(EnemyState)

	/**
	 * Χειρίζεται το όπλο του robot. Σημαδεύει και πυροβολεί.
	 */
	private void gun() {
		if (_target.isAlive == false) {
			return;
		}

		double bulletPower = calculateBulletPower(_target);
		// το robot έχει μόνο ένα όπλο οπότε δε χρειάζεται να βρεθεί το καλύτερο.
		// findBetterGunForThisTarget();

		// Γυρίζει το όπλο ώστε να σημαδεύει το στόχο.
		// H γωνία βολής.
		final double firingAngle = _mainGun.getFiringAngle(_me, _target,
				bulletPower);
		setTurnGunRightRadians(
				Utils.normalRelativeAngle(firingAngle - getGunHeadingRadians()));
		// Η περιστροφή του όπλου γίνεται και ας μην είναι έτοιμο να ρίξει ακόμα.
		if (getGunHeat() == 0.00 && getEnergy() > _shootingEnergyLimit
				&& Math.abs(getGunTurnRemaining()) < _gunTurningRemainingLimit) {
			setFire(bulletPower);

			createNewMineWaveToTarget(true);

			/* Το robot έχει μόνο ένα όπλο, οπότε δεν υπάρχει λόγος αξιολόγησης. Αν
			 * ενεργοποιηθεί θα πρέπει να προστεθεί και η updateVirtualBullet στο
			 * onStatus */
			// createNewVirtualBullets(bulletPower);
		}
	} // end of gun()

	/**
	 * Ελέγχει την κίνηση του robot.
	 */
	void movement() {
		if (null == _strategy) {
			_mainMovement = _movement.get("MinimumRiskMovement");
		} else {
			switch (_strategy) {
				case OneVsOne:
					_mainMovement = _movement.get("Wave surfer");
					((OneVsOneMovementStrategy) _mainMovement).setTarget(_target);
					break;
				case RAM:
					_mainMovement = _movement.get("Ram");
					((RamMovement) _mainMovement).setTarget(_target);
					break;
				default:
					_mainMovement = _movement.get("MinimumRiskMovement");
					break;
			}
		}
		_mainMovement.run(this);
	} // end of movement()

	@Override
	public void onBulletHit(BulletHitEvent evnt) {
		EnemyState enemy = _enemies.get(evnt.getName());
		if (enemy == null) {
			// Αν ο αντίπαλος δεν υπαρχει στην λιστα τοτε τον εισάγει.
			enemy = new EnemyState(this, evnt.getName());
			_enemies.put(evnt.getName(), enemy);
		}
		enemy.energy = evnt.getEnergy();
		// Η αποθήκευση των στατιστικών για την στόχευση του όπλου γίνεται απο το
		// onStatus, μέσω εικονικών επιθέσεων
	} // end of onbulletHit(BulletHitEvent)

	@Override
	public void onBulletHitBullet(BulletHitBulletEvent evnt) {
		if (_enemyWaves.isEmpty() == true) {
			/* Αφού δεν έχουν καταγραφεί επιθέσεις απο τους αντιπάλους τότε απλά
			 * φεύγουμε απο το συμβάν. */
			return;
		}
		FieldPoint hitBulletLocation = new FieldPoint(evnt.getBullet().getX(),
				evnt.getBullet().getY());
		EnemyWaveBullet hitWave = null;

		// look through the EnemyWaves, and find one that could've hit us.
		/* Ελέγχει ανάμεσα σε όλες τις ενεργές επιθέσεις που έχουν καταγραφεί απο
		 * τους αντιπάλους αυτήν που μας χτύπησε. */
		for (EnemyWaveBullet enemyWaveBullet : _enemyWaves) {
			double distanceDiff = Math.abs(enemyWaveBullet.distanceTraveled
					- hitBulletLocation.distance(enemyWaveBullet.fireLocation));
			if (distanceDiff < 20) {
				hitWave = enemyWaveBullet;
				break;
			}
		}
		if (hitWave != null) {
			/* Εφόσον βρέθηκε το κύμα επίθεσης του αντιπάλου ενημερώνει τα στατιστικά
			 * για τον τρόπο επίθεσης του αντιπάλου που ξεκίνησε αυτήν την επίθεση και
			 * στην συνέχεια αφαιρεί την επίθεση, μιας και δεν χρειάζεται πλέον. */
			hitWave.logEnemyHit(hitBulletLocation);
			_enemyWaves.remove(hitWave);
			// enemyWaves.remove(enemyWaves.lastIndexOf(hitWave));
		}
	} // end of OnBulletHitBullet(BulletHitBulletEvent)

	@Override
	public void onDeath(DeathEvent event) {
		_virtualBullets.clear();
	} // end of onDeat(DeathEvent)

	@Override
	public void onHitByBullet(HitByBulletEvent evnt) {
		if (_enemyWaves.isEmpty() == true) {
			return;
		}
		// Το σημείο που η σφαίρα του αντιπάλου μας μας χτύπησε.

		FieldPoint hitBulletLocation = new FieldPoint(_me);// new
																												// FieldPoint(evnt.getBullet().getX(),evnt.getBullet().getY());
		EnemyWaveBullet hitWave = null;

		// look through the EnemyWaves, and find one that could've hit us.
		for (int x = 0; x < _enemyWaves.size(); x++) {
			EnemyWaveBullet ew = (EnemyWaveBullet) _enemyWaves.get(x);
			if (Math.abs(ew.distanceTraveled - _me.distance(ew.fireLocation)) < 50
					&& Math.abs(
							evnt.getBullet().getVelocity() - ew.bulletVelocity) < 0.001) {
				hitWave = ew;
				break;
			}
		}
		if (hitWave != null) {
			hitWave.logEnemyHit(hitBulletLocation);
			_enemyWaves.remove(_enemyWaves.lastIndexOf(hitWave));
		}

	} // onHitByBullet(HitByBulletEvent)

	@Override
	public void onKeyPressed(KeyEvent e) {
		switch (e.getKeyCode()) {
			case KeyEvent.VK_G:
				_showGun = _showGun == false;
				break;
			case KeyEvent.VK_F:
				_showBattleField = _showBattleField == false;
				break;
			case KeyEvent.VK_M:
				_showMovement = _showMovement == false;
				break;
			case KeyEvent.VK_R:
				_showRadar = _showRadar == false;
				break;
		}
	} // end of onKeyPressed(KeyEvent)

	/**
	 * Σχεδιάζει στο πεδίο διάφορες πληροφορίες σχετικές με την στρατηγική και την
	 * τακτική του robot.
	 *
	 * @param g
	 */
	@Override
	public void onPaint(Graphics2D g) {
		// long timeStart=System.currentTimeMillis();
		if (_showBattleField == false) {
			/**
			 * βάζει ένα μαύρο τετράγωνο για να κρύψει το πεδίο της μάχης. Εμφανίζει
			 * μόνο τις πληροφορίες που έχει ανακτήσει το robot μας.
			 */
			g.setColor(Color.black);
			g.fill(Morfeas._battleField);
		}
		g.setColor(Color.WHITE);
		g.setFont(new Font("TimesRoman", Font.PLAIN, 18));
		
		// Εμφανίζει την στρατηγική που χρησιμοποιείται.
		g.drawString("Strategy=" + _strategy, 5, 4);
		
		// Εμφανίζει το όπλο που χρησιμοποιείται.
		g.setColor(_mainGun.getColor());
		g.drawString("OneVsOneGun= " + _mainGun.getName(), 5, 20);
		g.setColor(_mainMovement.getColor());

		g.drawString("Movemement= " + _mainMovement.getName(), 5, 36);
		g.setColor(Color.MAGENTA);

		if (_showRadar == true) {
			// Δείχνει τους αντιπάλους.
			g.setColor(Color.WHITE);
			_enemies.values().forEach((en) -> {
				en.onPaint(g);
			});
		}
		// Δειχνει το στόχο.
		g.setColor(Color.RED);
		g.fillOval((int) _target.x - 9, (int) _target.y - 9, 18, 18);

		if (_showMovement == true) {
			// Εμφανίζει στην οθόνη τα στοιχεία για την κίνηση.
			_mainMovement.onPaint(g);
		}
		if (_showGun == true) {
			_mainGun.onPaint(g);

			// Σχεδιάζει τις εικονικές σφαίρες στο πεδίο.
			// Αυτή τη στιγμή το robot δε χρησιμοποιεί εικονικές σφαίρες.
			// drawVirtualBullets(g);
			// Σχεδιάζει τα κύματα των εικονικών επιθέσεων από το robot μας προ τον
			// αντίπαλο.
			_mineWaves.forEach((mineWaveBullet) -> {
				mineWaveBullet.onPaint(g);
			});
		}
		// long timeDelay=System.currentTimeMillis()-timeStart;
		// if (timeDelay>onPaintMaxDelay) {
		// onPaintMaxDelay=timeDelay;
		// }
	} // end of onPaint(Graphics2D)
	// private static long onPaintMaxDelay;

	/**
	 * Επιστρέφει ένα χρώμα ανάλογα με την αξία του σημείου. Όσο πιο πρασινό είναι
	 * το χρώμα που επιστρέφει τόσο καλύτερο είναι το σημείο.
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

	@Override
	public void onRobotDeath(RobotDeathEvent evnt) {
		EnemyState en = _enemies.get(evnt.getName());
		if (en == null) {
			return;
		}
		en.isAlive = false;
	} // end of onRobotDeath(RobotDeathEvent)

	@Override
	public void onRoundEnded(RoundEndedEvent evnt) {
		_virtualBullets.clear();
		_enemyWaves.clear();
		_mineWaves.clear();
	} // end of onRoundEnded(RoundEndedEvent)

	@Override
	public void onScannedRobot(ScannedRobotEvent e) {
		// --- Έλεγχος radar.
		if (_strategy == Strategy.Melee) {
			// Ελέγχει το radar όταν υπάρχουν πολλοί αντίπαλοι στο πεδίο.
		}
		if (_strategy == Strategy.OneVsOne) {
			// υπάρχει μόνο ενας αντίπαλος και το radar κλειδώνει πανω του.
			double angleToEnemy = getHeadingRadians() + e.getBearingRadians();
			double moduleTurn = Utils
					.normalRelativeAngle(angleToEnemy - getRadarHeadingRadians());
			double extraTurn = Math.min(Math.atan(90.0 / e.getDistance()),
					Rules.RADAR_TURN_RATE_RADIANS);
			moduleTurn += (moduleTurn < 0 ? -extraTurn : extraTurn);
			setTurnRadarRightRadians(moduleTurn);
		}

		EnemyState enemy = _enemies.get(e.getName());
		if (enemy == null) {
			// Αν ο αντίπαλος δεν υπαρχει στην λιστα τοτε:
			// enemy = new EnemyState(this, e.getName());
			enemy = new EnemyState(e.getName(), _guns.size());

			_enemies.put(e.getName(), enemy);
		}
		// Υπολογίζει το σημείο που βρίσκεται ο εχθρός.
		enemy.setLocation(_me.project(e.getDistance(),
				getHeadingRadians() + e.getBearingRadians()));

		// Αποθηκεύει πληροφορίες για τον αντίπαλο.
		enemy.deltaHeading = enemy.heading - e.getHeadingRadians();
		enemy.heading = e.getHeadingRadians();
		enemy.lastVelocity = enemy.velocity;
		enemy.velocity = e.getVelocity();
		enemy.relativePosition = getRelativePosition(enemy);

		/* Αποθηκεύει το χρόνο που πέρασε απο την στιγμή που ο αντίπαλος σταμάτησε
		 * για τελευταία φορά. */
		if (enemy.velocity == 0) {
			enemy.moveTime = 0;
		} else {
			enemy.moveTime++;
		}

		// Υπολογισμός σχετικής κατεύθυνσης-------------
		if (e.getVelocity() != 0) {
			double enemyAbsoluteBearing = e.getBearingRadians() + _me.heading;
			double enemyLateralVelocity = e.getVelocity()
					* Math.sin(e.getHeadingRadians() - enemyAbsoluteBearing);
			if (enemyLateralVelocity >= 0) {
				enemy.lateralDirection = 1;
			} else {
				enemy.lateralDirection = -1;
			}
		}

		// ------------------------------------------------------
		enemy.surfDirections.insertValue(
				((getVelocity() * Math.sin(e.getBearingRadians())) >= 0) ? 1 : -1);
		enemy.surfAbsBearing
				.insertValue((e.getBearingRadians() + getHeadingRadians()) + Math.PI);

		// Η ενεργεια που έχασε ο αντιπάλος.
		double looseEnergy = enemy.energy - e.getEnergy();
		if (looseEnergy > 0 && looseEnergy < 3.01
				&& (looseEnergy != Math.abs(enemy.lastVelocity - enemy.velocity) * 0.5
						- 1)) {
			// Ο αντίπαλος ξεκίνησε νέα επίθεση.
			createNewEnemyWave(enemy, looseEnergy);
		}
		enemy.energy = e.getEnergy(); // Αποθηκευει την ενέργεια του αντιπάλου.
		// -----------------------------------------------------------------------

		/* Εύρεση νέου αντιπάλου αν πέθανε ο προηγούμενος ή αν υπάρχει άλλως πιο
		 * κοντά. */
		if (_target.isAlive == false
				|| enemy.distance(_me) < _target.distance(_me)) {
			_target = enemy;
		}
	} // end of onScannedRobot(ScannedRobotEvent)

	@Override
	public void onStatus(StatusEvent evnt) {
		// Αποθηκεύει πληροφορίες σχετικές με το robot μας.
		_me.setLocation(getX(), getY());
		_me.heading = getHeadingRadians();
		_me.energy = getEnergy();
		_me.velocity = getVelocity();
		_me.relativePosition = getRelativePosition(_me);
		// To robot έχει μόνο ένα όπλο οπότε δε χρειάζεται πλέον σύγκριση μεταξύ
		// όπλων.
		// updateVirtualBullet();
		// long time=System.currentTimeMillis();
		updateEnemyWaves();
		updateMineWaves();

		// Δημιουργεί μια καινούργια εικονική επίθεση προς τον αντίπαλο.
		// createNewMineWaveToTarget(false);
		// long spendTimeTemp=System.currentTimeMillis()-time;
		// if (spendTimeTemp>onStatusMaxDelay) {
		// onStatusMaxDelay=spendTimeTemp;
		// }
	} // end of onStatus(StatusEvent)
	// private static long onStatusMaxDelay;

	@Override
	public void run() {
		try {
			// long timeStart;
			if (_movingPlace == null) {
				doJobsOnStart();
			}

			// Αρχικά ο εχθρος θεωρείται νεκρός για να επιλέξει αμέσως έναν άλλο.
			_target.isAlive = false;
			// Κάθε έχθρό που έχει λίστα τον θεωρεί ενεργό. Μπορεί να είχαν
			// απενεργοποιηθεί στο προηγούμενο γύρο.
			_enemies.values().forEach((en) -> {
				en.isAlive = true;
			});
			// long delayTemp;
			do {
				// timeStart=System.currentTimeMillis();
				if (getRadarTurnRemaining() == 0.0) {
					setTurnRadarRightRadians(Double.POSITIVE_INFINITY);
				}
				// Επιλέγει την στρατηγικη.
				if (getOthers() > 1) {
					_strategy = Strategy.Melee;
				} else if (getOthers() == 1 && _target.energy < 1) {
					_strategy = Strategy.RAM;
				} else {
					_strategy = Strategy.OneVsOne;
				}

				movement();
				gun();
				// delayTemp=System.currentTimeMillis()-timeStart;
				// if (delayTemp>runMaxDelay) {
				// runMaxDelay=delayTemp;
				// }
				execute();
			} while (true);
		} catch (Exception exp) {
			System.out.println("Run method exception");
		}
	} // end of run()
	// private static long runMaxDelay;

	/**
	 * Ενημερώνει και ελέγχει τις επιθέσεις των αντιπάλων προς το robot.
	 */
	public void updateEnemyWaves() {
		try {
			Iterator<EnemyWaveBullet> enemyWaveIterator = _enemyWaves.iterator();
			while (enemyWaveIterator.hasNext()) {
				EnemyWaveBullet ew = enemyWaveIterator.next();
				ew.distanceTraveled = (getTime() - ew.fireTime) * ew.bulletVelocity;
				if (ew.distanceTraveled > (_me.distance(ew.fireLocation) + 50)) {
					/* Αν η επίθεση του αντιπάλου έχει προσπεράσει το robot μας τότε
					 * αφαιρείται απο το σύστημα. Η επίθεση αποθηκεύεται στο σύστημα μόνο
					 * όταν είναι επιτυχής (που έχουμε και στοιχεία στόχευσης). Αυτό
					 * γίνεται στο onHitByBullet() */
					enemyWaveIterator.remove();
				}
			}
		} catch (Exception exp) {
			System.out.println("Update enemy Waves");
		}
	} // end of updateWaves()

	/**
	 * Ενημερώνει και ελέγχει τις επιθέσεις του robot προς τους αντιπάλους.
	 */
	private void updateMineWaves() {
		Iterator<MineWaveBullet> mWaveIterator = _mineWaves.iterator();
		while (mWaveIterator.hasNext()) {
			MineWaveBullet mWave = mWaveIterator.next();
			mWave.distanceTraveled = (getTime() - mWave.fireTime)
					* mWave.bulletVelocity;
			try {
				double distance = (mWave.enemy.distance(mWave.fireLocation) - 18);
				if (mWave.distanceTraveled > distance) {
					// Η εικόνικη επίθεση έχει φτάσει τον αντίπαλο.
					// Αποθηκεύονται τα στατιστικά.
					mWave.logGunHit();
					mWaveIterator.remove();
				}
			} catch (Exception exp) {
				// do Nothing
			}
		}
	} // end of updateMineWaves()

	/**
	 * Ενημερώνει και ελέγχει τις εικονικές σφαίρες του robot προς τους
	 * αντιπάλους.
	 */
	@SuppressWarnings("unused")
	private void updateVirtualBullet() {
		try {
			Iterator<VirtualBullet> ite = _virtualBullets.iterator();
			while (ite.hasNext()) {
				VirtualBullet temp = ite.next();
				temp.setLocation(temp.project(temp.velocity, temp.heading));
				if (_battleField.contains(temp) == false) {
					ite.remove();
				} else if (temp.distance(temp.target) < 15) {
					temp.target.hits[temp.gunNumber]++;
					_guns.get(temp.gunNumber).gunSuccessShootingCounter++;
					ite.remove();
				}
			}
		} catch (Exception exp) {
			System.out.println("UpdateVirtualBullet error");
		}
	} // end of updateVirtualBullet()

	/**
	 * Η στρατηγική που ακολουθείται.
	 */
	private static enum Strategy {
		Melee, OneVsOne, RAM
	}
} // end of Morfeas
