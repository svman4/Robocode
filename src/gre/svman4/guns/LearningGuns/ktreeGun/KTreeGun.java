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
import gre.svman4.useful.tree.UserData;
import gre.svman4.useful.tree.kdtree.KDTree;
import gre.svman4.useful.tree.kdtree.Point;
import robocode.Rules;

/**
 * @author Manos Gerakianakis
 *
 */
public class KTreeGun extends LearningGun {

	/**
	 * 
	 */
	private static final int MAX_DISTANCE = 1000;
	private HashMap<String, KDTree> enemies;
	private Double battleField;
	private FieldPoint shootingPoint;
	private ArrayList<UserData> data = new ArrayList<>();

	@Override
	public void onNewTargetEvent(NewTargetEvent newTargetEvent) {
		_target = newTargetEvent.getTarget();
		if (_target == null) {
			return;
		}
		KDTree tree = enemies.get(_target.name);
		if (tree == null) {
			insertEnemy(_target.name);
		}
	} // end of onNewTargetEvent(NewTargetEvent)

	@Override
	public void onPaint(Graphics2D paint) {
		paint.setColor(Color.pink);
		data.forEach((point) -> {
			paint.fillOval((int) point.x - 2, (int) point.y - 2, (int) 4, (int) 4);
		});
		data.clear();
		if (shootingPoint != null) {
			paint.setColor(Color.RED);
			paint.fillOval((int) shootingPoint.x - 2, (int) shootingPoint.y - 2, (int) 4, (int) 4);
		}
		return;
	}

	/**
	 * @param mineRobot
	 * @param _battleField
	 */
	public KTreeGun(RobotState mineRobot, Double _battleField) {
		super(mineRobot);
		enemies = new HashMap<>();
		this.battleField = _battleField;
	}

	@Override
	public void onNewLearningAttackFound(Attack attack) {
		String targetName = attack.targetRobot.name;

		KDTree tree = enemies.get(targetName);
		if (tree == null) {
			insertEnemy(targetName);
			tree = enemies.get(targetName);
		}

		double distance = attack.shooterLog.robotPoint.distance(attack.targetLog.robotPoint);
		double velocity = 8 + attack.targetLog.robotPoint.velocity;
		Point point = new Point();
		point.place[0] = velocity;
		point.place[1] = distance;
		double targetMovingAngle = attack.targetLog.robotPoint.getAngleTo(attack.hitTargetLog.robotPoint);
		double targetMovingDistance = attack.targetLog.robotPoint.distance(attack.hitTargetLog.robotPoint);
		UserData data = new UserData(targetMovingAngle, targetMovingDistance);
		data.time = _mineRobot.updateTime;
		data.velocity = attack.targetLog.robotPoint.velocity;
		data.x = attack.targetLog.robotPoint.x;
		data.y = attack.targetLog.robotPoint.y;
		point.info = data;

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
	private KDTree createNewkTree() {

		double[][] size = new double[2][2];
		size[0] = new double[] { 0, Rules.MAX_VELOCITY * 2 };
		size[1] = new double[] { 0, MAX_DISTANCE };// max distance
		return new KDTree(size, 4);

	} // end of CreateNewkTree()

	@Override
	public GunInformation getFiringInformation() {
		if (_target == null || _target.alive == false) {
			// Αν ο στόχος είναι νεκρός ή δεν έχει ορισθεί ακόμη επιστρέφει χωρίς
			// αποτέλεσμα.
			return null;
		}
		GunInformation info = new GunInformation();
		if (_target.velocity == 0) {

			info.bulletPower = 0.1;
			info.shootingAngle = _mineRobot.getAngleTo(_target);
			return info;
		}
		KDTree tree = enemies.get(_target.name);
		// Υπολογίζει την απόσταση ως τον στόχο.
		double distance = _mineRobot.distance(_target);
		double velocity = 8 + _target.velocity;
		double place[][] = new double[2][2];
		place[0][0] = Math.max(0, velocity - 2);
		place[0][1] = Math.min(Rules.MAX_VELOCITY * 2, velocity + 2);
		place[1][0] = Math.max(0, distance - 25);
		place[1][1] = Math.min(MAX_DISTANCE, distance + 25);

		ArrayList<Point> points = new ArrayList<>();
		tree.query(place, points);
		if (points.isEmpty()) {
			info.bulletPower = 0.1;
			info.shootingAngle = _mineRobot.getAngleTo(_target);
			return info;
		}
		FieldPoint point;
		double sumDist = 0;
		double sumAngle = 0;
		int counter = 0;
		data.clear();
		for (Point treePoint : points) {
			UserData dat = treePoint.info;
			point = _target.project(dat.distance, dat.angle);

			if (battleField.contains(point)) {
				counter++;
				data.add(dat);
				// Μόνο τα πεδία που υπάρχουν στο πεδίο υπολογίζονται.
				sumDist += dat.distance;
				sumAngle += dat.angle;
			}
		}
		data.sort(new Comparator<UserData>() {
			@Override
			public int compare(UserData o1, UserData o2) {
				if (o1.distance() < o2.distance()) {
					return -1;
				} else
					return 1;
			}
		});
		if (counter == 0) {

			info.bulletPower = 1;
			info.shootingAngle = _mineRobot.getAngleTo(_target);
			return info;
		}

		// TODO Εύρεση καλύτερου στόχευσης.

		// TODO Εύρεση τρόπου αφαίρεσης παλιών πληροφοριών.
		distance = sumDist / counter;
		double angle = sumAngle / counter;
		shootingPoint = _target.project(distance, angle);

		double bulletDistance = _mineRobot.distance(shootingPoint);
		double bulletSpeed;
		// Ο χρόνος που θα χρειαστεί ο αντίπαλος για να φτάσει εκεί.
		// Η διαίρεση με το 0 ελέγχεται στν αρχή της μεθόδου.
		double time = distance / _target.velocity;
		bulletSpeed = bulletDistance / time;

		info.bulletPower = geBulletPower(bulletSpeed);
		info.shootingAngle = _mineRobot.getAngleTo(shootingPoint);
		return info;
	} // end of getFiringInformation()

	@Override
	public String getName() {
		return "KTreeGun";
	} // end of getName()
} // end of class KTreeGun()
