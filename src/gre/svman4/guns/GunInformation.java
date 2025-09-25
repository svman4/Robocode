package gre.svman4.guns;

/**
 * Περιέχει πληροφορίες στόχευσης.
 * 
 * @date 2 Μαϊ 2015
 * @author Manos Gerakianakis
 */
public class GunInformation {
	public GunInformation()
	{}
	public GunInformation(double shootingAngle, double bulletPower) {
		this.shootingAngle=shootingAngle;
		this.bulletPower=bulletPower;
	}

	/**
	 * Η δύναμη πυρός που πρέπει να έχει η σφαίρα.
	 */
	public double	bulletPower;
	/**
	 * Η ενέργεια του αντιπάλου.
	 */
	public double	enemyEnergy;
	/**
	 * Η γωνία στόχευσης του όπλου του robot. Σε radian.
	 */
	public double	shootingAngle;
} // end of class GunInformation
