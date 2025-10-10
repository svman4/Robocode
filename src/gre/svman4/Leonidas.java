package gre.svman4;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.HashMap;

import gre.svman4.attack.IEnemyAttackListener;
import gre.svman4.enemies.Enemy;
import gre.svman4.geneticFitness.MetricsManager;
import gre.svman4.guns.CalculateBulletPower;
import gre.svman4.guns.Gun;
import gre.svman4.guns.GunInformation;
import gre.svman4.guns.INewAttackLaunchListener;
import gre.svman4.guns.INewTargetListener;
import gre.svman4.guns.NewTargetEvent;
import gre.svman4.guns.NoGun;
import gre.svman4.guns.TargetSelector;
import gre.svman4.guns.LearningGuns.VirtualAttackController;
import gre.svman4.guns.LearningGuns.guessFactorGun.GuessFactorGun;
import gre.svman4.guns.OneVsOne.LinearTargetingGun;
import gre.svman4.guns.mellee.AreaTargetingGun;
import gre.svman4.leonidas.EnemyAttack;
import gre.svman4.leonidas.LeonidasInfo;
import gre.svman4.leonidas.OnHitByBulletListener;
import gre.svman4.moves.Move;
import gre.svman4.moves.MovingOrder;
import gre.svman4.moves.NoMove;
import gre.svman4.moves.LearningMove.waveSurfer.WaveSurfer;
import gre.svman4.moves.MeleeMove.AntigravityMovement;
import gre.svman4.moves.oneVsOneMove.RamMove;
import gre.svman4.moves.segmentMovement.SegmentedMovement;
import gre.svman4.radars.MeleeRadar;
import gre.svman4.radars.OneVsOneRadar;
import gre.svman4.radars.Radar;
import gre.svman4.strategy.IStrategyChangeListener;
import gre.svman4.strategy.Strategy;
import gre.svman4.strategy.StrategyChangeEvent;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.IBattleStatusListener;
import gre.svman4.useful.LastPositionHolder;
import gre.svman4.useful.RobotState;
import gre.svman4.useful.SpeedLimitCalculator;
import robocode.AdvancedRobot;
import robocode.BattleEndedEvent;
import robocode.BulletHitBulletEvent;
import robocode.BulletHitEvent;
import robocode.HitByBulletEvent;
import robocode.HitRobotEvent;
import robocode.HitWallEvent;
import robocode.RobotDeathEvent;
import robocode.RoundEndedEvent;
import robocode.ScannedRobotEvent;
import robocode.SkippedTurnEvent;
import robocode.StatusEvent;
import robocode.WinEvent;
import robocode.util.Utils;

/**
 * <h1>Version 1.4.1 (10/10/2025)</h1>
 * <p>
 * Ο Leonidas είναι ένα εξελιγμένο robot που προσαρμόζει δυναμικά τη στρατηγική, την κίνηση και τη στόχευσή του ανάλογα με τις συνθήκες της μάχης. Ο πυρήνας της λειτουργίας του βασίζεται στην εναλλαγή μεταξύ διαφορετικών τακτικών, επιλέγοντας την καταλληλότερη προσέγγιση για κάθε σενάριο.
 * </p>
 * <h2>Δυναμική Επιλογή Στρατηγικής</h2>
 * <p>
 * Η καρδιά του Leonidas είναι η μέθοδος <code>selectStrategy()</code>, η οποία σε κάθε κύκλο εκτέλεσης αξιολογεί την κατάσταση και επιλέγει μία από τις παρακάτω στρατηγικές:
 * </p>
 * <ul>
 *  <li><b>OneVsOne:</b> Όταν απομένει μόνο ένας αντίπαλος.</li>
 *  <li><b>Melee:</b> Όταν αντιμετωπίζει έναν μικρό αριθμό αντιπάλων.</li>
 *  <li><b>TooManyEnemies:</b> Όταν ο αριθμός των αντιπάλων είναι μεγάλος, εστιάζοντας στον έλεγχο του πλήθους.</li>
 *  <li><b>RAM:</b> Μια επιθετική στρατηγική για να αποτελειώσει έναν αντίπαλο με πολύ χαμηλή ενέργεια.</li>
 *  <li><b>Nothing:</b> Όταν δεν υπάρχουν αντίπαλοι στο πεδίο.</li>
 * </ul>
 * <p>
 * Κάθε στρατηγική ενεργοποιεί έναν μοναδικό συνδυασμό συστημάτων κίνησης, στόχευσης και ραντάρ.
 * </p>
 *
 * <h2>Ανάλυση Τακτικών</h2>
 * <h3>Στρατηγική OneVsOne</h3>
 * <ul>
 *  <li><b>Κίνηση:</b> Χρησιμοποιεί <b>Wave Surfing</b> (μέσω της <code>WaveSurfer</code> και <code>SegmentedMovement</code>), μια προηγμένη τεχνική αποφυγής σφαιρών που αναλύει τα κύματα ενέργειας από τις βολές του αντιπάλου για να προβλέψει την πορεία τους και να κινηθεί αμυντικά. Συνδυάζεται με <b>Antigravity Movement</b> για τη διατήρηση βέλτιστης απόστασης.</li>
 *  <li><b>Στόχευση:</b> Ενεργοποιεί το <b>GuessFactorGun</b>, ένα "έξυπνο" όπλο που μαθαίνει τις συνήθειες κίνησης του αντιπάλου. Καταγράφει τις εικονικές και πραγματικές βολές (μέσω του <code>VirtualAttackController</code>) και προσαρμόζει τη στόχευσή του για να μεγιστοποιήσει την ευστοχία.</li>
 *  <li><b>Ραντάρ:</b> Χρησιμοποιεί το <code>OneVsOneRadar</code> για συνεχές και ακριβές κλείδωμα στον μοναδικό στόχο.</li>
 * </ul>
 *
 * <h3>Στρατηγική Melee & TooManyEnemies</h3>
 * <ul>
 *  <li><b>Κίνηση:</b> Βασίζεται στο <b>Antigravity Movement</b> (<code>AntigravityMovement</code>), το οποίο δημιουργεί απωστικές δυνάμεις γύρω από κάθε αντίπαλο, οδηγώντας το robot σε ασφαλέστερες περιοχές του πεδίου μάχης και αποφεύγοντας τις συγκρούσεις.</li>
 *  <li><b>Στόχευση (Melee):</b> Χρησιμοποιεί το <b>LinearTargetingGun</b>, ένα αξιόπιστο όπλο γραμμικής πρόβλεψης, ιδανικό για μάχες με πολλούς αντιπάλους όπου η περίπλοκη ανάλυση είναι δύσκολη.</li>
 *  <li><b>Στόχευση (TooManyEnemies):</b> Αλλάζει σε <b>AreaTargetingGun</b>, ένα όπλο που στοχεύει στην περιοχή με τη μεγαλύτερη πυκνότητα εχθρών, αυξάνοντας την πιθανότητα να προκαλέσει ζημιά σε πολλαπλούς στόχους ταυτόχρονα.</li>
 *  <li><b>Ραντάρ:</b> Ενεργοποιεί το <code>MeleeRadar</code>, το οποίο σαρώνει ευρέως για να παρακολουθεί τις θέσεις όλων των αντιπάλων.</li>
 * </ul>
 *
 * <h3>Στρατηγική RAM</h3>
 * <ul>
 *  <li><b>Κίνηση:</b> Ενεργοποιεί το <code>RamMove</code>, το οποίο κατευθύνει το robot να εμβολίσει τον αντίπαλο.</li>
 *  <li><b>Στόχευση:</b> Διατηρεί το <code>LinearTargetingGun</code> ενεργό, πυροβολώντας καθώς πλησιάζει για τον εμβολισμό.</li>
 *  <li><b>Ραντάρ:</b> Διατηρεί το <code>OneVsOneRadar</code> για να εστιάζει στον τελικό στόχο.</li>
 * </ul>
 
 * <h1>Version 1.3.2</h1>
 * <h1>Version 1.3.1</h1>
 *
 * <ul>
 * <li>Στρατηγική tooManyEnemies
 * <ul style="list-style-type: circle;">
 * <li>Όπλο<br>
 * Area targetingGun</li>
 * <li>​Κίνηση<br>
 * ExtendedMinimunRiskMovement</li>
 * </ul>
 * </li>
 * <li>Στρατηγική Melee
 * <ul>
 * <li>Όπλo<br>
 * LinearTargetingGun</li>
 * <li>Κίνηση<br>
 * AntigravityMovement</li>
 * </ul>
 * </li>
 * <li>Στρατηγική OneVsOne
 * <ul>
 * <li>Όπλo<br>
 * LinearTargetingGun</li>
 * <li>Κίνηση<br>
 * AntigravityMovement</li>
 * </ul>
 * </li>
 * <li>Στρατηγική RAM
 * <ul>
 * <li>Όπλο<br>
 * LinearTargetingGun</li>
 * <li>Κίνηση RamMove</li>
 * </ul>
 * </li>
 * </ul>
 *
 * <h1>Version 1.3</h1>
 *
 * <ul>
 * <li>
 * <h1>Στόχευση</h1>
 *
 * <ul>
 * <li>
 * <h2>LinearTargetingGun</h2> Χρησιμοποιείται όταν υπάρχει μόνος ένα
 * <span style="font-size: 13px;">ή λιγότερα από </span><i style="font-size:
 * 13px;">MINIMUM_ENEMIES_FOR_AREA_TARGETING_GUN&nbsp;</i><span style=
 * "font-size: 13px;">ένεργα</span><span style="font-size:
 * 13px;">&nbsp;robot</span></li>
 * <li>
 * <h2>AreaTargeting</h2> Χρησιμοποείται όταν τα ενεργά robot είναι περισσότερα
 * null από&nbsp;<i style="font-size:
 * 13px;">MINIMUM_ENEMIES_FOR_AREA_TARGETING_GUN</i></li>
 * </ul>
 * </li>
 * <li>
 * <h1>Κίνηση</h1>
 *
 * <ul>
 * <li>
 * <h2>ExtendedMinimumRiskMovement (Special thanks to rozu (HawkOnFire) )</h2>
 * Προσπάθεια απομάκρυνσης από όσο γίνεται περισσότερα και δυνατά robot.</li>
 * <li>
 * <h2>RamMove</h2> Όταν η ενέργεια του τελευταίου αντιπάλου robot είναι
 * λιγότερο από&nbsp;<em>ENEMY_ENERGY_TO_RAM</em></li>
 * </ul>
 * </li>
 * </ul>
 *
 * <h1>Version 1.2</h1>
 *
 * <ul>
 * <li>
 * <h2>Στόχευση</h2>
 *
 * <ul>
 * <li>GuessFactorGun με rollingAverages</li>
 * <li>AreaTargetingGun.<br>
 * Όταν τα αντίπαλα robot είναι πάνω από 7.</li>
 * </ul>
 * </li>
 * <li>Κίνηση
 * <ul>
 * <li>MinimumRiskMovement(Special thanks to rozu (HawkOnFire) )</li>
 * </ul>
 * </li>
 * </ul>
 *
 * <p style="text-align: center;">
 * <span style="font-size:36px;">Ιστορικό</span>
 * </p>
 *
 * <ul>
 * <li>
 * <p>
 * <strong>03/12/2018</strong>
 * </p>
 *
 * <ul>
 * <li>
 * <h2>fix bug</h2>
 *
 * <ul>
 * <li>on AreaTargetingGun
 * <ol>
 * <li><b>Μηδενισμός πίνακα.</b><br>
 * Δε μηδενίζονταν σε κάθε βολή με αποτέλεσμα μετά απο ορισμένες βολές με
 * αποτέλεσμα να υπάρχει λάθος στόχευση</li>
 * </ol>
 * </li>
 * <li>New thing
 * <ul>
 * <li>Βελτίωση κώδικα στην extendedMinimumRiskMovement
 * <ul>
 * <li>Εισαγωγή παράγοντα, απόσταση από την κοντινότερη γωνία</li>
 * <li>Βελτίωση μορφής κώδικα, ώστε να μπορεί να ελεχθεί&nbsp; απο εξωτερικό
 * κώδικα για μετέπειτα χρήση σε γενετικό αλγόριθμο.</li>
 * </ul>
 * </li>
 * </ul>
 * </li>
 * </ul>
 * </li>
 * </ul>
 * </li>
 * <li>
 * <p>
 * <b>19-12-2016 Τροποποίηση κώδικα</b>
 * </p>
 *
 * <ol>
 * <li>Δημιουργία κατηγορίας στην στρατηγική εκτέλεσης του robot.<br>
 * Τώρα οι στρατηγικές melee, TooManyEnemies και nothing ανήκουν στην κατηγορία
 * Melee ενώ οι στρατηγικές OneVsOne και RAM ανήκουν στη κατηγορία
 * OneVsOne.</li>
 * <li>Αλλαγή στην εύρεση στόχου.<br>
 * Δεν αναζητείται στόχος όταν η στρατηγική που ακολουθείται ανήκει στην
 * κατηγορία melee.</li>
 * <li>Δημιουργία κώδικα για την δημιουργία εικονικών επιθέσεων.<br>
 * Μπορούμε έτσι να εξαπολύσουμε μια εικονική επίθεση, και να καταγράψουμε την
 * αντίδραση του αντιπάλου. Αυτές οι πληροφορίες μπορούν να περαστούν στα όπλα
 * όσα υποστηρίζουν την δυνατότητα ώστε να προσαρμοστούν στο τρόπο άμυνας του
 * αντιπάλου.<br>
 * Ο ίδιος κώδικας μπορεί να χρησιμοποιηθεί για να καταγράψει και την επίθεση
 * ενός robot αντιπάλου προς εμάς ή σ ένα τρίτο μαζεύοντας έτσι στατιστικά ως
 * προς την στόχευση του αντιπάλου.</li>
 * </ol>
 * </li>
 * <li>
 * <p>
 * <b>05-12-2016 Δημιουργία όπλου Area Targeting Gun</b>
 * </p>
 *
 * <ul>
 * <li>Το νέο όπλο ψάχνει το σημείο με τους περισσότερους αντιπάλους αυξάνοντας
 * έτσι τις πιθανότητες επιτυχίας.</li>
 * </ul>
 * </li>
 * <li>
 * <p>
 * <strong>03-01-2016</strong> Δημιουργία κίνησης
 * <em>ExtendedMinimumRiskMovement</em><br>
 * <i>Πρόκειται για επέκταση της minimumRiskMovement και προσπαθεί να οδηγήσει
 * σε ασφαλή&nbsp;απόσταση το robot απο τα αντίπαλα robot στο βαθμό που αυτό
 * είναι εφικτό.</i>
 * </p>
 * </li>
 * </ul>
 *
 *
 *
 * @author Manos Gerakianakis
 *
 *
 */
public class Leonidas extends AdvancedRobot implements INewTargetListener {

	/**
	 * Το πεδίο δράσης
	 */
	private static Rectangle2D.Double _battleField;

	/**
	 * Περιέχει όλους τους αντιπάλους που υπάρχουν στο χώρο. Σε λειτουργία ή όχι.
	 */
	private static final HashMap<String, Enemy> _enemies = new HashMap<String, Enemy>();
	private static Gun _guns[];

	/**
	 * Περιέχει πληροφορίες σχετικές με το robot.
	 */

	private static final RobotState _me = new RobotState();

	public static final String ENEMY_ENERGY_TO_RAM = "EME_ENERGY_TO_RAM";

	public static final String GENNETIC_ALGORITHM_OPTIMIZING = "GENNETIC_ALGORITHM_OPTIMIZING";

	private static Move[] _moves;

	private static Radar[] _radars;

	/**
	 * Χρησιμοποιείται στα γραφικά, για να εμφανίζεται ή όχι το πεδίο μάχης.
	 */
	private static boolean _showBattleField = false;

	/**
	 * Δείχνει αν πρέπει να εμφανίζονται οι πληροφορίες στόχευσης στο πεδίο μάχης.
	 */
	private static boolean _showGun = true;

	/**
	 * Δείχνει αν πρέπει να εμφανίζονται οι πληροφορίες κίνησης στο πεδίο μάχης.
	 */
	private static boolean _showMovement = false;
	/**
	 * Δείχνει αν πρέπει να εμφανίζονται οι πληροφορίες εντοπισμού στο πεδίο μάχης.
	 */
	private static boolean _showRadar = true;
	/**
	 * Δείχνει αν πρέπει να εμφανίζονται πληροφορίες σχετικές με τον αντίπαλο-
	 * target.
	 */
	private static boolean _showTarget = false;

	private static boolean _showVirtualAttack = false;
	/** Ο στόχος του robot */
	private static Enemy _target = new Enemy("", _me);

	private static TargetSelector targetSelector;
	private static VirtualAttackController virtualAttackController = new VirtualAttackController();

	/**
	 * Το όπλο που χρησιμοποιεί τώρα το robot.
	 */
	private Gun _gun;

	/**
	 * Ο ελεγκτής κίνησης που χρησιμοποιείται τώρα.
	 */
	private Move _move;

	/**
	 * Ο ελεγκτής radar που χρησιμοποιείται τώρα.
	 */
	private Radar _radar;

	private Strategy _strategy = Strategy.Nothing;

	private boolean temporaryNoPaintGun = false;
	

	static ArrayList<IStrategyChangeListener> strategyChangeListener = new ArrayList<>();
	static ArrayList<IBattleStatusListener> battleStatusListener = new ArrayList<>();
	static ArrayList<IEnemyAttackListener> newEnemyAttackListeners = new ArrayList<IEnemyAttackListener>();
	static ArrayList<OnHitByBulletListener> hitByBulletListers = new ArrayList<>();
	static ArrayList<INewAttackLaunchListener> iNewAttackLaunchListener = new ArrayList<>();
	private static LeonidasInfo robotProps = null;

	private void doJobsOnBattleStart() {
		_me.name = this.getName();

		_battleField = new Rectangle2D.Double(0, 0, getBattleFieldWidth(), getBattleFieldHeight());
		robotProps = new LeonidasInfo(this);

		minimumEnemiesForAreaTargetingGun = robotProps.getMinimumEnemiesForAreaTargetingGun();
		maxEnemyEnergyToRam = robotProps.getEnemyEnergyToRam();
		// Ανεξάρτητη κίνηση του όπλου απο το σώμα του robot.
		setAdjustGunForRobotTurn(true);
		// Ανεξάρτητη κίνηση του radar απο το όπλο.
		setAdjustRadarForGunTurn(true);

		battleStatusListener.add(virtualAttackController);

		targetSelector = new TargetSelector(_enemies, Leonidas._me);
		targetSelector.addNewTargetListener(this);
		setRadars();
		setGuns();
		setMoves();
		if (robotProps.getOptimizingStatus()) {
			MetricsManager fitness = new MetricsManager(this);
			battleStatusListener.add(fitness);
			fitness.onBattleEnded(null);

		}
		gunTurnRemainingThreshold = robotProps.getGunTurnRemainingThreshold();

	} // end of doJobsOnBattleStart()

	/**
	 * Μετακινεί το robot κατά απόσταση <b>distance</b> σε μια γωνία <b>goAngle</b>.
	 *
	 * @param goAngle  Η γωνία στην οποία θέλουμε να κινηθεί το robot. Ως προς την
	 *                 αρχή των αξόνων. Σε radians.
	 * @param distance Η απόσταση που θέλουμε να καλύψει το robot.
	 */
	protected void goTo(double goAngle, double distance) {
		final double angle = Utils.normalRelativeAngle(goAngle - _me.heading);
		if (Math.abs(angle) > Math.PI / 2) {
			if (angle < 0) {
				this.setTurnRightRadians(Math.PI + angle);
			} else {
				setTurnLeftRadians(Math.PI - angle);
			}
			this.setBack(distance);
		} else {
			if (angle < 0) {
				this.setTurnLeftRadians(-1 * angle);
			} else {
				this.setTurnRightRadians(angle);
			}
			this.setAhead(distance);
		}

		// Περιορίζει την ταχύτητα του robot ανάλογα με την στροφή.
		double speed = SpeedLimitCalculator.calculate(robotProps, this);
		this.setMaxVelocity(speed);

	} // end of goTo(double,double)

	/**
	 * Εκτελεί λειτουργίες με το όπλο. Στόχευση
	 */
	private void gun() {
		if (getEnergy() <= robotProps.getEnergyLimitToPreventShooting()) {
			// Αν η ενέργεια του robot είναι μικρή τότε δεν πυροβολεί.
			temporaryNoPaintGun = true;
			return;
		}
		selectGun();
		if (getGunHeat() != 0.00) {
			return;
		}
		GunInformation info = _gun.getFiringInformation();
		if (info == null) {
			return;
		}
		/* περιστρέφει το όπλο προς το στόχο. */
		setTurnGunRightRadians(Utils.normalRelativeAngle(info.shootingAngle - getGunHeadingRadians()));

		if (Math.abs(getGunTurnRemaining()) < gunTurnRemainingThreshold) {
			// Αν το όπλο είναι στραμμένο εκεί που θέλουμε τότε πυροβολεί.
			setFire(info.bulletPower);
			virtualAttackController.createNewVirtualAttack(_me.updateTime, _me, _target, true);
			informNewAttackLaunchListeners(info);
		}
	} // end of gun()

	private double gunTurnRemainingThreshold = 3;

	

	/**
	 * @param info
	 */
	private void informNewAttackLaunchListeners(GunInformation info) {
		iNewAttackLaunchListener.forEach((listener) -> {
			listener.onNewAttack(_target, info);
		});
	}

	/**
	 * @param _strat
	 * 
	 */
	private void informListenerForStrategyChanger(Strategy strat) {
		StrategyChangeEvent event = new StrategyChangeEvent(strat);

		for (IStrategyChangeListener listener : strategyChangeListener) {
			listener.onStrategyChangeEvent(event);
		}

	} // end of informListenerForStrategyChanger(Strategy)

	private void move() {
		if (_move != _moves[_strategy.ordinal()]) {
			_move = _moves[_strategy.ordinal()];
			System.out.println("Change Move System to " + _move.getName());
		}
		MovingOrder order;

		order = _move.getMovingInfo();
		if (order != null) {
			this.setMaxVelocity(order.speed);
			goTo(order.movingAngle, order.distance);
		}

	} // end of move()

	@Override
	public void onBattleEnded(BattleEndedEvent event) {
		battleStatusListener.forEach((listener) -> {
			listener.onBattleEnded(event);
		});
		_enemies.clear();
		virtualAttackController.onBattleEnded(event);

	} // end of onBattleEnded(BattleEndedEvent)

	@Override
	public void onBulletHit(BulletHitEvent event) {
		// Εντοπίζει τον αντίπαλο που χτυπήθηκε από την σφαίρα μας.
		Enemy enemy = _enemies.get(event.getName());
		if (enemy == null) {
			// Αν ο αντίπαλος δεν υπαρχει στην λιστα τοτε τον εισάγει.
			enemy = new Enemy(event.getName(), _me);
			_enemies.put(enemy.name, enemy);
		}
		enemy.onBulletHit(event);

	} // end of onBulletHit(BulletHitEvent)

	@Override
	public void onBulletHitBullet(BulletHitBulletEvent event) {
		String ShooterName = event.getBullet().getName();
		if (ShooterName.equals(this.getName())) {
			return;
		}
		Enemy enemy = _enemies.get(ShooterName);
		if (enemy == null) {
			// Αν ο αντίπαλος δεν υπαρχει στην λιστα τοτε τον εισάγει.
			enemy = new Enemy(event.getBullet().getName(), _me);
			_enemies.put(enemy.name, enemy);
		}
		enemy.onBulletHitBullet(event);
		FieldPoint hitBulletLocation = new FieldPoint(event.getBullet().getX(), event.getBullet().getY());
		informBulletHitByBulletListeners(hitBulletLocation);
	} // end of onBulletHitBullet(BulletHitBulletEvent)

	

	@Override
	public void onHitByBullet(HitByBulletEvent event) {

		final Enemy enemy = _enemies.get(event.getName());
		if (enemy != null) {
			enemy.onHitByBullet(event, _me);
		}
		informHitByBulletListeners(event);
	} // end of onHitByBullet(HitByBulletEvent)

	@Override
	public void onHitRobot(HitRobotEvent event) {
		final RobotState enemy = _enemies.get(event.getName());
		enemy.energy = event.getEnergy();
		super.onHitRobot(event);
	} // end of onHitRobot(HitRobotEvent)

	@Override
	public void onHitWall(HitWallEvent event) {
	} // end of onHitWall(HitaWallEvent)

	@Override
	public void onKeyPressed(KeyEvent e) {
		switch (e.getKeyCode()) {
		case KeyEvent.VK_G:
			_showGun = _showGun == false;
			break;
		case KeyEvent.VK_F:
			_showBattleField = _showBattleField == false;
			break;
		case KeyEvent.VK_T:
			_showTarget = _showTarget == false;
			break;
		case KeyEvent.VK_M:
			_showMovement = _showMovement == false;
			break;
		case KeyEvent.VK_R:
			_showRadar = _showRadar == false;
			break;
		case KeyEvent.VK_A:
			_showVirtualAttack = _showVirtualAttack == false;
		}
	} // end of onKeyPressed(KeyEvent)

	@Override
	public void onNewTargetEvent(NewTargetEvent newTargetEvent) {
		Enemy target = newTargetEvent.getTarget();
		if (target != null) {
			_target = target;
		}

	} // end of onNewTargetEvent(NewTargetEvent)

	@Override
	public void onPaint(Graphics2D paint) {
		if (_showBattleField == true) {
			/**
			 * βάζει ένα μαύρο τετράγωνο για να κρύψει το πεδίο της μάχης. Εμφανίζει μόνο
			 * τις πληροφορίες που έχει ανακτήσει το robot μας.
			 */
			paint.setColor(Color.black);
			paint.fillRect(0, 0, (int) getBattleFieldWidth(), (int) getBattleFieldHeight());
		}

		if (_showTarget == true) {

		}
		if (_showRadar == true) {
			_radar.onPaint(paint);
			_enemies.values().forEach((enemy) -> {
				enemy.onPaint(paint);
			});
		}
		/* Σχεδιάζει πληροφορίες σχετικά με την κίνηση. */
		if (_showMovement == true) {
			_move.onPaint(paint);

		}
		if (_showVirtualAttack == true) {
			virtualAttackController.onPaint(paint);
		} else {
			virtualAttackController.clearPaintBuffer();
		}
		if (_showGun == true && temporaryNoPaintGun == false) {
			_gun.onPaint(paint);
			// Εμφανίζει το όπλο που χρησιμοποιείται.

		} // end of showGun

	} // end of onPaint(Graphics2D))

	@Override
	public void onRobotDeath(RobotDeathEvent evnt) {
		Enemy en = _enemies.get(evnt.getName());
		if (en == null) {
			return;
		}
		en.alive = false;
	} // end of onRobotDeath(RobotDeathEvent)

	@Override
	public void onRoundEnded(RoundEndedEvent event) {
		_enemies.values().forEach((enemy) -> {
			enemy.onRoundEnd(event); // Ανανεώνει τις πληροφορίες του αντιπάλου.
		});

		virtualAttackController.onRoundEnded(event);

		battleStatusListener.forEach((listener) -> {
			listener.onRoundEnded(event);
		});
	} // end of onRoundEnded(RoundEndedEvent)

	@Override
	public void onScannedRobot(ScannedRobotEvent event) {
		Enemy enemy = _enemies.get(event.getName());
		if (enemy == null) {
			// Αν ο αντίπαλος δεν υπαρχει στην λιστα τοτε τον εισάγει.
			enemy = new Enemy(event.getName(), _me);

			_enemies.put(enemy.name, enemy);
		}
		double looseEnergy = enemy.energy - event.getEnergy();

		// Ενημερώνει τις πληροφορίες του αντιπάλου.
		enemy.onScannedRobot(event, _me);

		_radar.onScannedRobot(event);

		// Ελέγχει και επιλέγει νέο στόχο.
		targetSelector.onScannedRobot(event);

		/* Δημιουργεί μια νέα εικονική επίθεση. */
		virtualAttackController.createNewVirtualAttack(_me.updateTime, _me, _target, false);
		// Δημιουργεί νέα επίθεση από τον αντίπαλο.
		if (looseEnergy > 0 && looseEnergy < 3.01 && (looseEnergy != Math.abs(enemy.deltaVelocity) * 0.5 - 1)) {
			EnemyAttack attack = new EnemyAttack(enemy, _me, event.getTime());

			informListenerForNewEnemyAttack(attack);
		}

	} // end of onScannedRobot(ScannedRobotEvent)

	private void informListenerForNewEnemyAttack(EnemyAttack attack) {
		newEnemyAttackListeners.forEach(listener -> {
			listener.onNewEnemyAttack(attack);
		});

	} // end of informListenetForNEwEnemyAttack

	private void informHitByBulletListeners(HitByBulletEvent event) {
		hitByBulletListers.forEach(listener -> {
			listener.onHitByBullet();
		});

	}
	private void informBulletHitByBulletListeners( FieldPoint hitBulletLocation) {
		hitByBulletListers.forEach(listener->listener.onBulletHitBullet(hitBulletLocation));
		
	}

	@Override
	public void onSkippedTurn(SkippedTurnEvent event) {

		super.onSkippedTurn(event);
		System.out.println("Lost a turn");
	}

	@Override
	public void onStatus(StatusEvent event) {
		// Αποθηκεύει τη θέση του robot και άλλες πληροφορίες
		_me.setLocation(getX(), getY());
		_me.heading = getHeadingRadians();
		_me.energy = getEnergy();
		_me.velocity = getVelocity();
		_me.updateTime = getTime();

		battleStatusListener.forEach((listener) -> {
			listener.onNewTurnEvent(event);
		});

		
	} // onStatus(StatusEvent)

	@Override
	public void onWin(WinEvent evnt) {
		setMaxVelocity(0);
		setTurnRight(30 - getHeading());
		setTurnGunRight(50 - getGunHeading());
		setTurnRadarRight(65 - getRadarHeading());
		execute();
	} // end of onWin(WinEvent)

	/**
	 * Εκτελεί όλες τις απαραίτητες λειτουργίες για την λειτουργία του radar.
	 */
	private void radar() {
		if (_radar != _radars[_strategy.ordinal()]) {
			_radar = _radars[_strategy.ordinal()];
			// System.out.println("Change radar type: " + _radar.getName());
		}
		_radar.run();
	} // end of radar()

	@Override
	public void run() {

		if (getRoundNum() == 0) {
			/**
			 * Εκτελούνται μόνο στο πρώτο γύρο του παιχνιδιού για την αρχικοποίηση του
			 * συστήματος.
			 */
			doJobsOnBattleStart();

		}

		targetSelector.resetTarget();

		_enemies.values().forEach((enemy) -> {
			enemy.alive = true;
		});
		//TimeKeeper timeKeeper=new TimeKeeper();
		while (true) {
			try {
				//timeKeeper.start();
				/* Επιλέγει την στρατηγική που ακολουθεί το robot. */
				selectStrategy();
				/* Ελέγχει για την κατάσταση του radar */
				radar();
				/* Ελέγχει την κίνηση του robot */
				move();
				/* Ελέγχει το όπλο του robot */
				gun();
			} catch (Exception exp) {
				System.out.println(exp.getMessage());
			}
			//timeKeeper.stop(true);
			
			//timeKeeper.show();
			
			execute();
			
		}
	} // end of run()

	/**
	 * Επιλέγει το όπλο που θα χρησιμοποιηθεί.
	 * 
	 */
	private void selectGun() {
		if (_gun != _guns[_strategy.ordinal()]) {
			_gun = _guns[_strategy.ordinal()];
			System.out.println("Change Gun to " + _gun.getName());
		}
	}// end of selectGun

	/**
	 * Επιλέγει την κατάλληλη στρατηγική.
	 */
	private void selectStrategy() {
		Strategy tempStrategy;
		if (getOthers() == 0) {
			/* Εάν δεν έχουν βρεθεί αντίπαλοι τότε δεν κάνει τίποτα. */
			tempStrategy = Strategy.Nothing;
		} else if (getOthers() == 1) {
			if (_target.energy <= maxEnemyEnergyToRam) {

				/*
				 * Εάν υπάρχει ένας αντίπαλος και η ενέργεια του είναι πολύ χαμήλη τότε
				 * εκτελείται η στρατηγική RAM.
				 */
				tempStrategy = Strategy.RAM;
			} else {
				/*
				 * Εάν υπάρχει μόνο ένας αντίπαλος τότε εκτελείται η στρατηγική OneVsOne.
				 */
				tempStrategy = Strategy.OneVsOne;
			}
		} else if (getOthers() >= minimumEnemiesForAreaTargetingGun) {
			// Εάν οι αντίπαλοι είναι πάνω απο MINIMUM_ENEMIES_FOR_AREA_TARGETING_GUN
			// τότε εκτελείται η στρατηγική TooManyEnemies
			tempStrategy = Strategy.TooManyEnemies;
		} else {
			// Εάν οι αντίπαλοι είναι περισσότεροι απο ένας αλλά όχι πάνω από
			// MINIMUM_ENEMIES_FOR_AREA_TARGETING_GUN τότε εκτελείται η στρατηγική
			// Melee.
			tempStrategy = Strategy.Melee;
		}
		if (tempStrategy != _strategy) {
			_strategy = tempStrategy;
			System.out.println("Αλλαγή τακτικής σε " + _strategy);
			informListenerForStrategyChanger(_strategy);

		}

	} // end of selectStrategy()

	private int minimumEnemiesForAreaTargetingGun = 0;

	private double maxEnemyEnergyToRam = 0;

	/**
	 * Τοποθετεί τα διαθέσιμα όπλα του robot.
	 */
	private void setGuns() {
		_guns = new Gun[5];

		// Το όπλο για την στρατηγική toManyEnemies
		_guns[Strategy.TooManyEnemies.ordinal()] = new AreaTargetingGun(_me, _enemies);
		// guns[Strategy.TooManyEnemies.ordinal()] = new LinearTargetingGun(me);

		// Ρύθμιση όπλου για την στρατηγική Melee.
		LinearTargetingGun linearTargetingGun = new LinearTargetingGun(_me);
		targetSelector.addNewTargetListener(linearTargetingGun);
		_guns[Strategy.Melee.ordinal()] = linearTargetingGun;

		// Ρύθμιση όπλου για την στρατηγική Nothing
		_guns[Strategy.Nothing.ordinal()] = new NoGun(_me);

		// Ρύθμιση όπλου για την στρατηγική OneVsOne
		GuessFactorGun guessFactorGun = new GuessFactorGun(robotProps, _me, new CalculateBulletPower(robotProps));
		targetSelector.addNewTargetListener(guessFactorGun);
		virtualAttackController.addNewLearningAttackListener(guessFactorGun);
		_guns[Strategy.OneVsOne.ordinal()] = guessFactorGun;
		
//		NNGun nngun=new NNGun(_me, new CalculateBulletPower(),this);
//		targetSelector.addNewTargetListener(nngun);
//		virtualAttackController.addNewLearningAttackListener(nngun);
//		battleStatusListener.add(nngun);
//		_guns[Strategy.OneVsOne.ordinal()] = nngun;	
		

		// Ρύθμιση όπλου για την στρατηγική RAM
		// guns[Strategy.RAM.ordinal()] = guns[Strategy.Nothing.ordinal()];
		_guns[Strategy.RAM.ordinal()] = linearTargetingGun;

		_gun = _guns[Strategy.Nothing.ordinal()];
	}

	LastPositionHolder lastPositionHolder = null;

	/**
	 * Τοποθετεί τους ελεγκτές κίνησης του συστήματος.
	 */
	private void setMoves() {
		lastPositionHolder = new LastPositionHolder(robotProps, _me);
		battleStatusListener.add(lastPositionHolder);
		_moves = new Move[5];
		// Set move for melee
		// ExtendedMinimumRiskMovement extendedMinimumRiskMovement = new
		// ExtendedMinimumRiskMovement(
		// _me);
		// extendedMinimumRiskMovement.setEnemies(_enemies);
		// extendedMinimumRiskMovement.setMovingArea(_battleField);
		//
		// extendedMinimumRiskMovement.setEnemyEvaluateFactor(
		// LeonidasInfo.ExtendedMinimumRiskMovenent_EnemyEvaluateFactor);
		// extendedMinimumRiskMovement.setClosestCornerEvaluateFactor(
		// LeonidasInfo.ExtendedMinimumRiskMovement_ClosestCornerEvaluateFactor);
		// extendedMinimumRiskMovement.setLastPositionEvaluateFactor(
		// LeonidasInfo.ExtendedMinimumRiskMovement_lastPositionEvaluateFactor);
		//
		// _moves[Strategy.Melee.ordinal()] = extendedMinimumRiskMovement;

		AntigravityMovement antigravity = new AntigravityMovement(_me, robotProps);
		antigravity.setMovingArea(_battleField, robotProps.getWallMargin());
		antigravity.setLastPositionHolder(lastPositionHolder);
		antigravity.setEnemies(_enemies);
		targetSelector.addNewTargetListener(antigravity);

		_moves[Strategy.Melee.ordinal()] = antigravity;

		// set move for melee with
		// LeonidasInfo.MINIMUM_ENEMIES_FOR_AREA_TARGETING_GUN enemies or higher.

		_moves[Strategy.TooManyEnemies.ordinal()] = _moves[Strategy.Melee.ordinal()];

		// Set move for OneVsOne Strategy
		WaveSurfer surfer = new WaveSurfer(_me, robotProps);
		battleStatusListener.add(surfer);
		newEnemyAttackListeners.add(surfer);
		hitByBulletListers.add(surfer);
		
		SegmentedMovement segmentMovement=new SegmentedMovement(robotProps, _me, surfer, antigravity);
		hitByBulletListers.add(segmentMovement);
		battleStatusListener.add(segmentMovement);
		_moves[Strategy.OneVsOne.ordinal()] = segmentMovement;

		 //_moves[Strategy.OneVsOne.ordinal()] = _moves[Strategy.Melee.ordinal()];

		// Set move for Nothing strategy
		_moves[Strategy.Nothing.ordinal()] = new NoMove(_me);

		// Set move for Ram strategy
		RamMove ramMove = new RamMove(_me);
		targetSelector.addNewTargetListener(ramMove);
		_moves[Strategy.RAM.ordinal()] = ramMove;

		_move = _moves[Strategy.Nothing.ordinal()];
	} // end of setMoves()

	/**
	 * Τοποθετεί τα radar του συστήματος.
	 */
	private void setRadars() {
		_radars = new Radar[5];

		// Δημιουργία radar για melee στρατηγική
		MeleeRadar meleeRadar = new MeleeRadar(this);
		_radars[Strategy.Melee.ordinal()] = meleeRadar;
		meleeRadar.setEnemies(_enemies);

		// Εισαγωγή radar για στρατηγική TooManyEnemies
		_radars[Strategy.TooManyEnemies.ordinal()] = _radars[Strategy.Melee.ordinal()];

		// Εισαγωγή radar για στρατηγική Nothing
		_radars[Strategy.Nothing.ordinal()] = _radars[Strategy.Melee.ordinal()];

		// Εισαγωγή radar για στρατηγική OneVsOne
		OneVsOneRadar oneVsOneRadar = new OneVsOneRadar(this);

		_radars[Strategy.OneVsOne.ordinal()] = oneVsOneRadar;

		// Εισαγωγή radar για στρατηγική Ram
		_radars[Strategy.RAM.ordinal()] = _radars[Strategy.OneVsOne.ordinal()];

		_radar = _radars[Strategy.Melee.ordinal()];
	} // end of setRadars();

} // end of Leonidas
