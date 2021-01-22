package gre.svman4.morfeas;

import java.awt.Color;
import java.awt.Graphics2D;
import gre.svman4.useful.MotionState;

public abstract class Gun {
	// /**
	// * Μετράει τις επιτυχημένες βολές του όπλου.
	// */
	// public long hits;

	public int	gunShootingCounter				= 0;

	public int	gunSuccessShootingCounter	= 0;

	/**
	 * Επιστρέφει το χρώμα του όπλου. Χρησιμοποιείται για να χρωματίζονται οι
	 * οικονικές σφαίρες.
	 */
	public abstract Color getColor();

	public abstract double getFiringAngle(MotionState shooter, EnemyState target,
																				double bulletPower);

	/**
	 * Επιστρέφει το όνομα του όπλου.
	 */
	public abstract String getName();

	public abstract void onPaint(Graphics2D g);

	/**
	 * 
	 */
	public void printStatisticData() {
		System.out.println("----" + getName() + "----");
		System.out.println("OneVsOneGun shooting counter..." + gunShootingCounter);
		System.out.println("OneVsOneGun success counter..." + gunSuccessShootingCounter);
		return;
	} // end of printStatisticData();
} // end of abstract class OneVsOneGun