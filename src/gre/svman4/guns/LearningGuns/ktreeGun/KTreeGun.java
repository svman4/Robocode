/**
 * 30 Ιαν 2021 - 7:19:43 μ.μ.
 * 
 */
package gre.svman4.guns.LearningGuns.ktreeGun;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D.Double;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import gre.svman4.attack.Attack;
import gre.svman4.guns.GunInformation;
import gre.svman4.guns.NewTargetEvent;
import gre.svman4.guns.LearningGuns.LearningGun;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.RobotState;
import gre.svman4.useful.kTree.KTree;
import gre.svman4.useful.kTree.Point;
import robocode.Rules;

/**
 * @author Manos Gerakianakis
 *
 *         Αν ο αντίπαλος είναι νεκρός ή δεν υπάρχει τότε επιστρέφει null. Αν ο
 *         αντίπαλος είναι ακίνητος τότε επιστρέφει μια σφαίρα
 *         
 *         
 *         TODO Να υπολογίζει στη στόχευση το πραγματικό heading. 
 *         
 */
public class KTreeGun extends LearningGun {

	/**
	 * 
	 */
	private static final int				MAX_DISTANCE	= 1000;
	private HashMap<String, KTree>	enemies;
	private Double									battleField;
	private FieldPoint							shootingPoint;
	// private ArrayList<UserData> data = new ArrayList<>();
	ArrayList<FieldPoint>						pointTarget		= new ArrayList<FieldPoint>();
	private FieldPoint _startRobotPoint=new FieldPoint(0,0);
	private FieldPoint _hitRobotPoint=new FieldPoint(0,0);
	private FieldPoint _shooterRobotPoint=new FieldPoint(0,0);

	@Override
	public void onNewTargetEvent(NewTargetEvent newTargetEvent) {
		_target = newTargetEvent.getTarget();
		if (_target == null) {
			return;
		}
		KTree tree = enemies.get(_target.name);
		if (tree == null) {
			insertEnemy(_target.name);
		}
	} // end of onNewTargetEvent(NewTargetEvent)

	@Override
	public void onPaint(Graphics2D paint) {
//		paint.setColor(Color.yellow);
//		paint.fillOval((int) _target.x - 2, (int) _target.y - 2, (int) 4, (int) 4);
//		
//		
//		paint.setColor(Color.GREEN);
//		paint.drawLine((int)this._shooterRobotPoint.x, (int)this._shooterRobotPoint.y,(int) this._startRobotPoint.x,(int) this._startRobotPoint.y);
//		paint.setColor(Color.gray);
//		paint.drawLine((int) this._startRobotPoint.x,(int) this._startRobotPoint.y,(int)_hitRobotPoint.x,(int)_hitRobotPoint.y);
//		
//	// Υπολογισμός γωνίας αντιπάλου από την αρχή της επίθεσης μέχρι την λήξη της
//			// επίθεσης.
//			double targetMovingAngle = _startRobotPoint.getAngleTo(_hitRobotPoint);
//
//			// υπολογισμός γωνίας από τον επιτιθέμενο έως τον στόχο στην αρχή της
//			// επίθεσης.
//			double shooterToTargetAngle = _shooterRobotPoint.getAngleTo(_startRobotPoint);
//
//			// Υπολογισμός της απόστασης που διένυσε ο στόχος από την αρχή έως την λήξη
//			// της
//			// επίθεσης.
//			double targetMovingDistance = _startRobotPoint.distance(_hitRobotPoint);
//			double info[] = { targetMovingDistance,
//				targetMovingAngle - shooterToTargetAngle };
//			
//			FieldPoint tempPoint = new FieldPoint();
//			tempPoint = _startRobotPoint.project(info[0],
//					info[1] + _shooterRobotPoint.getAngleTo(_startRobotPoint));
//			paint.fillOval((int) tempPoint.x - 2, (int) tempPoint.y - 2, (int) 4, (int) 4);
//			
//			
//		
//		
//		
		

		paint.setColor(Color.green);
		pointTarget.forEach((point) -> {
			paint.drawLine((int)_target.x,(int) _target.y, (int)point.x, (int)point.y);
			//paint.fillOval((int) point.x - 2, (int) point.y - 2, (int) 4, (int) 4);
		});
		if (shootingPoint != null) {
			paint.setColor(Color.RED);
			paint.fillOval((int) shootingPoint.x - 2, (int) shootingPoint.y - 2,
					(int) 4, (int) 4);
		}
		return;
	}

	/**
	 * @param mineRobot
	 * @param _battleField
	 */
	public KTreeGun(RobotState mineRobot, Double _battleField ) {
		super(mineRobot);
		enemies = new HashMap<>();
		this.battleField = _battleField;
	}

	@Override
	public void onNewLearningAttackFound(Attack attack) {
		String targetName = attack.targetRobot.name;

		KTree tree = enemies.get(targetName);
		if (tree == null) {
			insertEnemy(targetName);
			tree = enemies.get(targetName);
		}

		_startRobotPoint=attack.targetLog.robotPoint;
		_hitRobotPoint=attack.hitTargetLog.robotPoint;
		_shooterRobotPoint=attack.shooterLog.robotPoint;

		double distance = _shooterRobotPoint.distance(_startRobotPoint);

		double velocity = attack.targetLog.robotPoint.velocity;
		Point point = new Point();
		point.place = new double[3];
		point.place[0] = distance;
		point.place[1] = velocity;
		point.place[2] = attack.targetLog.literalVelocity;
		// Υπολογισμός γωνίας αντιπάλου από την αρχή της επίθεσης μέχρι την λήξη της
		// επίθεσης.
		double targetMovingAngle = _startRobotPoint.getAngleTo(_hitRobotPoint);

		// υπολογισμός γωνίας από τον επιτιθέμενο έως τον στόχο στην αρχή της
		// επίθεσης.
		double shooterToTargetAngle =attack.targetRobot.heading;//_shooterRobotPoint.getAngleTo(_startRobotPoint);

		// Υπολογισμός της απόστασης που διένυσε ο στόχος από την αρχή έως την λήξη
		// της
		// επίθεσης.
		double targetMovingDistance = _startRobotPoint.distance(_hitRobotPoint);
		double info[] = { targetMovingDistance,
			targetMovingAngle - shooterToTargetAngle };

		point.info = info;

		try {
			tree.insert(point);
		} catch (Exception exc) {
			System.err.println(exc.getMessage());
		}
		
	} // end of onNewLearningAttackFound(Attack)

	/**
	 * @param targetName
	 */
	private void insertEnemy(String targetName) {
		enemies.put(targetName, createNewkTree());
	} // end of insertEnemy(String)

	/**
	 * @return
	 */
	private KTree createNewkTree() {

		double size[][] = new double[3][2];
		// distance between mine robot and target.
		size[0][0] = 0;
		size[0][1] = MAX_DISTANCE;
		// velocity of target
		size[1][0] = -Rules.MAX_VELOCITY;
		size[1][1] = Rules.MAX_VELOCITY;
		// lateral velocity of target
		size[2][0] = -Rules.MAX_VELOCITY;
		size[2][1] = Rules.MAX_VELOCITY;
		return new KTree(size, 4);

	} // end of CreateNewkTree()

	@Override
	public GunInformation getFiringInformation() {
		pointTarget.clear();
		shootingPoint = null;
		if (_target == null || _target.alive == false) {
			// Αν ο στόχος είναι νεκρός ή δεν έχει ορισθεί ακόμη επιστρέφει χωρίς
			// αποτέλεσμα.
			return null;
		}
		GunInformation info = new GunInformation();
	
		KTree tree = enemies.get(_target.name);
		// Υπολογίζει την απόσταση ως τον στόχο.

		double distance = _mineRobot.distance(_target);

		double velocity = _target.velocity;
		double lateralVelocity = _mineRobot.getLateralVelocity(_target);
		double place[][] = new double[3][2];
		place[0][0] = Math.max(0, distance - MAX_DISTANCE / 40);
		place[0][1] = Math.min(MAX_DISTANCE, distance + MAX_DISTANCE / 40);
		place[1][0] = Math.max(-Rules.MAX_VELOCITY, velocity - 2);
		place[1][1] = Math.min(Rules.MAX_VELOCITY, velocity + 2);
		place[2][0] = Math.max(-Rules.MAX_VELOCITY, lateralVelocity - 5);
		place[2][1] = Math.min(Rules.MAX_VELOCITY, lateralVelocity + 5);

		ArrayList<Point> points = new ArrayList<>();

		 tree.query(place, points);
		//tree.getAll(points);
		if (points.isEmpty()) {
			shootingPoint = new FieldPoint(_target);
			//TODO Να στοχεύει σύμφωνα με το linearTargetingGun
		}
		if (shootingPoint == null) {
			double sumDist = 0;
			double sumAngle = 0;
			int counter = 0;

			for (Point treePoint : points) {
				double data[] = (double[]) treePoint.info;
				// UserData dat = treePoint.info;
				// data[0], Η απόσταση που διένυσε ο αντίπαλος κατά την διάρκεια της
				// επίθεσης.
				// data[1], Η γωνία κίνησης του αντιπάλου από την αρχή της επίθεσης έως
				// το τέλος
				// ως προς το robot μας.
				FieldPoint tempPoint = new FieldPoint();
				tempPoint = _target.project(data[0],
						data[1] +_target.heading);// _mineRobot.getAngleTo(_target));

				if (battleField.contains(tempPoint)) {
					counter++;
					pointTarget.add(tempPoint);
					// Μόνο τα πεδία που υπάρχουν στο πεδίο υπολογίζονται.
					sumDist += data[0];
					sumAngle += data[1];
				}
			}
			
			if (counter == 0) {
				// info.bulletPower = 1;
				// info.shootingAngle = _mineRobot.getAngleTo(_target);
				shootingPoint = new FieldPoint(_target);
				// return info;
			} else {
				// Ταξινομούμε τα σημεία που βρίσκονται εντός χώρου.
				pointTarget.sort(new Comparator<FieldPoint>() {
					@Override
					public int compare(FieldPoint o1, FieldPoint o2) {
						if (_target.getAngleTo(o1)<_target.getAngleTo(o2)) {
							return 1;
						}
						else return 0;
					}
				});
				FieldPoint point=pointTarget.get(counter/2);
				double angle=_target.getAngleTo(point);
				info.shootingAngle = _mineRobot.getAngleTo(_target)
						- _target.velocity * Math.sin(_mineRobot.getAngleTo(_target) - angle)
								/ Rules.getBulletSpeed(1);
				
				
				
				
				
				shootingPoint=_mineRobot.project(100, info.shootingAngle);
//				shootingPoint = _target.project(sumDist / counter,
//						sumAngle / counter + _mineRobot.getAngleTo(_target));
			}

		}
		info.bulletPower = 1;
		info.shootingAngle = _mineRobot.getAngleTo(shootingPoint);
		return info;
		// // TODO Εύρεση καλύτερου στόχευσης.

		// // TODO Εύρεση τρόπου αφαίρεσης παλιών πληροφοριών.
		// distance = sumDist / counter;
		// double angle = sumAngle / counter;
		// shootingPoint = _target.project(distance, angle);

		// double bulletDistance = _mineRobot.distance(shootingPoint);
		// double bulletSpeed;
		// // Ο χρόνος που θα χρειαστεί ο αντίπαλος για να φτάσει εκεί.
		// // Η διαίρεση με το 0 ελέγχεται στν αρχή της μεθόδου.
		// double time = distance / _target.velocity;
		// bulletSpeed = bulletDistance / time;

		// info.bulletPower = geBulletPower(bulletSpeed);
		// info.shootingAngle = _mineRobot.getAngleTo(shootingPoint);
		// return info;
	} // end of getFiringInformation()

	@Override
	public String getName() {
		return "KTreeGun";
	} // end of getName()

} // end of class KTreeGun()
