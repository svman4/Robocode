package gre.svman4.leonidas;

import gre.svman4.useful.FieldPoint;

public interface OnHitByBulletListener {

	void onHitByBullet();

	void onBulletHitBullet(FieldPoint hitBulletLocation);

} // end of onHitByBulletListener
