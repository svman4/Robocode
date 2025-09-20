package gre.svman4.guns.LearningGuns.situationAnalyzerGun;

import gre.svman4.attack.Attack;
import gre.svman4.guns.GunInformation;
import gre.svman4.guns.ICalculateBulletPower;
import gre.svman4.guns.LearningGuns.LearningGun;
import gre.svman4.useful.IBattleStatusListener;
import gre.svman4.useful.RobotState;
import robocode.StatusEvent;

public class SituationAnalyzerGun extends LearningGun implements IBattleStatusListener {
	
	
	private ICalculateBulletPower bulletPowerCalculator;
	public SituationAnalyzerGun(RobotState mineRobot, ICalculateBulletPower calculateBulletPower) {
		super(mineRobot);
		bulletPowerCalculator=calculateBulletPower;
	} // end of constructor

	@Override
	public void onNewLearningAttackFound(Attack attack) {
 
		
	} // end of onNewLearningAttackFound

	@Override
	public void onNewTurnEvent(StatusEvent event) {
	return ;
	} 

	@Override
	public GunInformation getFiringInformation() {
		if (this.target == null || target.alive == false) {
			// Αν ο στόχος είναι νεκρός ή δεν έχει ορισθεί ακόμη επιστρέφει χωρίς
			// αποτέλεσμα.
			return null;
		}
		GunInformation info=new GunInformation();
		info.bulletPower=bulletPowerCalculator.calculate(_mineRobot, target);
		double angle=_mineRobot.getAngleTo(target);
		
		info.shootingAngle=angle;
		return info;
	}

	@Override
	public String getName() {
		return "SAGun";
	}

} // end of class SituationAnalyzerGun
