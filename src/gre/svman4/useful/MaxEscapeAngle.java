package gre.svman4.useful;

import robocode.Rules;

public class MaxEscapeAngle {
    /**
     * Υπολογίζει τη μέγιστη γωνία διαφυγής (σε radians) με βάση την ταχύτητα του εχθρού
     * και την ταχύτητα της σφαίρας.
     *
     * @param velocity    Ταχύτητα εχθρού (pixels/tick).
     * @param bulletSpeed Ταχύτητα σφαίρας (pixels/tick).
     * @return Μέγιστη γωνία διαφυγής σε radians, ή 0 αν η ταχύτητα της σφαίρας είναι μηδενική.
     */
    public static double getMaxEscapeAngle(double velocity, double bulletSpeed) {
        // Περίπτωση μηδενικής ταχύτητας σφαίρας ή εχθρού
        if (bulletSpeed <= 0 || velocity == 0) {
            return 0;  // Ο εχθρός δεν μπορεί να διαφύγει
        }

        // Περίπτωση που η ταχύτητα του εχθρού υπερβαίνει την ταχύτητα της σφαίρας
        if (Math.abs(velocity) >= bulletSpeed) {
            return Math.copySign(Math.PI / 2, velocity);  // 90 μοίρες με πρόσημο
        }

        // Κανονική περίπτωση
        return Math.asin(velocity / bulletSpeed);
    }

    /**
     * Υπολογίζει τη μέγιστη γωνία διαφυγής για έναν εχθρό στο Robocode.
     *
     * @param enemyVelocity Ταχύτητα εχθρού (pixels/tick).
     * @param bulletPower   Δύναμη σφαίρας (1-3 στο Robocode).
     * @return Μέγιστη γωνία διαφυγής σε radians.
     */
    public static double getMaxEscapeAngleWithBulletPower(double enemyVelocity, double bulletPower) {
        double bulletSpeed =Rules.getBulletSpeed(bulletPower);  // Τύπος ταχύτητας σφαίρας στο Robocode
        return getMaxEscapeAngle(enemyVelocity, bulletSpeed);
    }
}