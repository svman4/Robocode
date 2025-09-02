package gre.svman4.geneticFitness;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Properties;

import gre.svman4.useful.IBattleStatusListener;
import robocode.AdvancedRobot;
import robocode.BattleEndedEvent;
import robocode.BulletHitEvent;
import robocode.HitByBulletEvent;
import robocode.RoundEndedEvent;
import robocode.StatusEvent;

/**
 * Κλάση για την παρακολούθηση και αποθήκευση μετρικών από τις μάχες.
 * Σκοπός είναι να τροφοδοτεί έναν γενετικό αλγόριθμο.
 */
public class MetricsManager implements IBattleStatusListener {

    // Στατιστικά που συλλέγονται κατά τη διάρκεια μιας μάχης
    private int totalScore = 0;
    private int roundsFought = 0;
    private int roundsWon = 0;
    private int bulletsFired = 0;
    private int bulletsHit = 0;
    private long totalBattleTime = 0;
    private long survivalTime = 0;
    private double totalDamageDealt = 0.0;
    private double totalDamageTaken = 0.0;
    private double energySpentOnBullets = 0.0;
    
    // Ονομασία αρχείου για αποθήκευση (προσαρμόστε το)
    private static final String STATS_FILE = "robot_stats.properties";
    
    // Αναφορά στον κύριο σου robot για πρόσβαση σε πληροφορίες
    private AdvancedRobot myRobot;

    public MetricsManager(AdvancedRobot robot) {
        this.myRobot = robot;
    }

    // ===== ΜΕΘΟΔΟΙ ΕΝΗΜΕΡΩΣΗΣ ΣΤΑΤΙΣΤΙΚΩΝ (Καλούνται από τα event handlers) =====

    public void onBulletFired(double power) {
        bulletsFired++;
        energySpentOnBullets += (power * 3); // Το κόστος ενέργειας για πυροβολισμό
    }

    public void onBulletHit(BulletHitEvent e) {
        bulletsHit++;
        totalDamageDealt += e.getBullet().getPower() * 4; // Ζημιά = power * 4
    }

    public void onHitByBullet(HitByBulletEvent e) {
        totalDamageTaken += e.getPower() * 4; // Ζημιά = power * 4
    }

    public void onRoundEnded(RoundEndedEvent event) {
        roundsFought++;
        // Εδώ μπορούμε να ελέγξουμε αν κερδίσαμε αυτόν τον γύρο (απλοϊκός έλεγχος)
        // Στο Robocode, μπορείς να ελέγξεις αν είσαι ο last survivor ή αν έχεις περισσότερους πόντους
        // Αυτή είναι μια απλοϊκή προσέγγιση. Μπορείς να το βελτιώσεις.
        if (myRobot.getOthers() == 0) {
            roundsWon++;
        }
    }

    public void onBattleEnded(BattleEndedEvent event) {
        // Υπολογίζουμε τον συνολικό χρόνο επιβίωσης (ο χρόνος που ο robot ήταν "ζωντανός")
        // Σε έναν γύρο, ο χρόνος επιβίωσης είναι ο χρόνος μέχρι να πεθάνει ή μέχρι να τελειώσει ο γύρος.
        // Για απλότητα, εδώ θεωρούμε ότι έζησε όλο τον γύρο αν δεν σκοτώθηκε.
        // Αυτό πρέπει να υπολογιστεί διαφορετικά αν θέλεις ακρίβεια.
        survivalTime = totalBattleTime; // Αυτό πρέπει να γίνει πιο έξυπνο
        
        // Αποθήκευση των στατιστικών
        saveStatsToFile();
        
        // Εκτύπωση για debugging
        printStats();
    }

    public void onDeath() {
        // Μπορείς να καταγράψεις κάτι όταν πεθαίνει το ρομπότ σου
    }

    // ===== ΥΠΟΛΟΓΙΣΜΟΣ ΠΑΡΑΓΩΓΩΝ FITNESS =====
    
    public double getWinRate() {
        return (roundsFought > 0) ? (double) roundsWon / roundsFought : 0.0;
    }
    
    public double getBulletHitRate() {
        return (bulletsFired > 0) ? (double) bulletsHit / bulletsFired : 0.0;
    }
    
    public double getDamagePerBullet() {
        return (bulletsFired > 0) ? totalDamageDealt / bulletsFired : 0.0;
    }
    
    public double getEnergyEfficiency() {
        return (totalDamageDealt > 0) ? totalDamageDealt / (totalDamageDealt + energySpentOnBullets) : 0.0;
    }
    
    public double getSurvivalRate(long totalPossibleTime) {
        return (totalPossibleTime > 0) ? (double) survivalTime / totalPossibleTime : 0.0;
    }
    
    public double getNetScore() {
        return totalScore - totalDamageTaken / 4; // Προσαρμόζουμε για σύγκριση
    }

    // ===== ΑΠΟΘΗΚΕΥΣΗ ΣΕ ΑΡΧΕΙΟ =====
    
    private void saveStatsToFile() {
        Properties props = new Properties();
        
        // Βασικά στατιστικά
        props.setProperty("totalScore", String.valueOf(totalScore));
        props.setProperty("roundsFought", String.valueOf(roundsFought));
        props.setProperty("roundsWon", String.valueOf(roundsWon));
        props.setProperty("bulletsFired", String.valueOf(bulletsFired));
        props.setProperty("bulletsHit", String.valueOf(bulletsHit));
        props.setProperty("survivalTime", String.valueOf(survivalTime));
        props.setProperty("totalDamageDealt", String.valueOf(totalDamageDealt));
        props.setProperty("totalDamageTaken", String.valueOf(totalDamageTaken));
        props.setProperty("energySpentOnBullets", String.valueOf(energySpentOnBullets));
        
        // Υπολογισμένοι δείκτες fitness
        props.setProperty("winRate", String.valueOf(getWinRate()));
        props.setProperty("bulletHitRate", String.valueOf(getBulletHitRate()));
        props.setProperty("damagePerBullet", String.valueOf(getDamagePerBullet()));
        props.setProperty("energyEfficiency", String.valueOf(getEnergyEfficiency()));
        props.setProperty("netScore", String.valueOf(getNetScore()));
        
        try (OutputStream output = new FileOutputStream(STATS_FILE, true)) { // Append mode
            props.store(output, "Battle statistics for genetic algorithm - " + new java.util.Date());
        } catch (IOException io) {
            myRobot.out.println("Error saving stats: " + io.getMessage());
        }
    }
    
    private void printStats() {
        myRobot.out.println("===== BATTLE STATISTICS =====");
        myRobot.out.println("Total Score: " + totalScore);
        myRobot.out.println("Rounds: " + roundsFought + " | Won: " + roundsWon);
        myRobot.out.println("Win Rate: " + (getWinRate() * 100) + "%");
        myRobot.out.println("Bullets: " + bulletsFired + " | Hits: " + bulletsHit);
        myRobot.out.println("Hit Rate: " + (getBulletHitRate() * 100) + "%");
        myRobot.out.println("Damage Dealt: " + totalDamageDealt);
        myRobot.out.println("Damage Taken: " + totalDamageTaken);
        myRobot.out.println("Net Score: " + getNetScore());
        myRobot.out.println("=============================");
    }

    // ===== GETTERS =====
    public int getTotalScore() { return totalScore; }
    public void setTotalScore(int score) { this.totalScore = score; }

	@Override
	public void onNewTurnEvent(StatusEvent event) {
		// TODO Auto-generated method stub
		
	}

	
	
    
    // Προσθέστε άλλα getters/setters αν χρειαστεί
}