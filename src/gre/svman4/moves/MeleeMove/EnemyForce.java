/**
 * 24 Δεκ 2020 - 3:22:42 μ.μ.
 * 10 Οκτ 2024 - Προσθήκη σχολίων και τεκμηρίωσης
 */
package gre.svman4.moves.MeleeMove;

import java.awt.Color;
import java.util.HashMap;
import java.util.Iterator;

import gre.svman4.enemies.Enemy;
import gre.svman4.useful.FieldPoint;
import gre.svman4.useful.Force;

/**
 * Κλάση που υπολογίζει την απωθητική δύναμη από τους εχθρούς ρομπότ.
 * Η δύναμη είναι ανάλογη της ενέργειας του εχθρού και αντιστρόφως ανάλογη της απόστασης.
 * 
 * @author Manos Gerakianakis
 */
public class EnemyForce extends Force {
    // Πολλαπλασιαστής για κλιμάκωση της έντασης της δύναμης
    private double multiplier;

    /**
     * Κατασκευαστής - αρχικοποιεί τον πολλαπλασιαστή δύναμης
     * @param multiplier Πολλαπλασιαστής έντασης δύναμης
     */
    public EnemyForce(double multiplier) {
        super(multiplier);
    }

    /**
     * Υπολογίζει τη συνολική απωθητική δύναμη από όλους τους ενεργούς εχθρούς.
     * 
     * Η δύναμη για κάθε εχθρό υπολογίζεται ως:
     * - force = enemyEnergy / (distance² + 1) στην κατεύθυνση ΑΠΟ τον εχθρό
     * - Η κατεύθυνση καθορίζεται από τη γωνία προς τον εχθρό
     * - Οι δυνάμεις από όλους τους εχθρούς αθροίζονται και υπολογίζεται ο μέσος όρος
     * 
     * @param enemies HashMap με όλους τους εχθρούς (κλειδί: όνομα εχθρού)
     * @param mineRobot Το κύριο ρομπότ (το δικό μας) για το οποίο υπολογίζεται η δύναμη
     * @param saveInfo Εάν Force.SAVE_INFO, αποθηκεύει την τιμή στην κλάση
     * @return Πίνακας με [xForce, yForce] - τις συνιστώσες της συνολικής δύναμης
     */
    public double[] calculate(HashMap<String, Enemy> enemies, FieldPoint mineRobot, int saveInfo) {
        double xForce = 0, yForce = 0;
        double angleToEnemy;
        double distanceSq;
        double enemyEnergy;
        int aliveEnemiesCount = 0;
        
        // Διατρέχουμε όλους τους εχθρούς μέσω iterator
        Iterator<Enemy> it = enemies.values().iterator();
        while (it.hasNext()) {
            Enemy enemy = it.next();
            
            // Παραλείπουμε νεκρούς εχθρούς
            if (enemy.alive == false) {
                continue;
            }
            
            aliveEnemiesCount++;
            enemyEnergy = enemy.energy;
            
            // Υπολογισμός γωνίας και απόστασης προς τον εχθρό
            angleToEnemy = mineRobot.getAngleTo(enemy);
            distanceSq = mineRobot.distanceSq(enemy);

            // Υπολογισμός συνιστωσών δύναμης από τον τρέχοντα εχθρό
            // Το αρνητικό πρόσημο σημαίνει απώθηση (δύναμη μακριά από τον εχθρό)
            xForce -= enemyEnergy * Math.sin(angleToEnemy) / (distanceSq + 1);
            yForce -= enemyEnergy * Math.cos(angleToEnemy) / (distanceSq + 1);
        }

        // Εάν δεν υπάρχουν ενεργοί εχθροί, μηδενίζουμε τη δύναμη
        if (aliveEnemiesCount == 0) {
            xForce = 0;
            yForce = 0;
        } else {
            // Υπολογισμός μέσης δύναμης (αθροίσματος / πλήθους εχθρών)
            xForce = xForce / aliveEnemiesCount;
            yForce = yForce / aliveEnemiesCount;
        }
        
        // Εφαρμογή πολλαπλασιαστή για κλιμάκωση έντασης
        xForce *= multiplier;
        yForce *= multiplier;
        
        // Αποθήκευση τιμών αν ζητήθηκε
        if (saveInfo == Force.SAVE_INFO) {
            setX(xForce);
            setY(yForce);
        }
        
        return new double[] { xForce, yForce };
    } // end of calculate()

    /**
     * Επιστρέφει το χρώμα με το οποίο σχεδιάζεται η δύναμη των εχθρών
     * @return Ροζ χρώμα για δύναμη εχθρών
     */
    @Override
    public Color getColor() {
        return Color.PINK;
    }

    /**
     * Επιστρέφει το όνομα αυτού του τύπου δύναμης
     * @return "EnemyForce"
     */
    @Override
    protected String getName() {
        return "EnemyForce";
    }

} // end of EnemyForce