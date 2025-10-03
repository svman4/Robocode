/**
 * 24 Δεκ 2020 - 3:17:12 μ.μ.
 * 10 Οκτ 2024 - Σχόλια και βελτιώσεις
 */
package gre.svman4.useful;

import java.awt.Color;
import java.awt.geom.Rectangle2D;

/**
 * Κλάση που αναπαριστά δύναμη από τους τοίχους (ορίων περιοχής κίνησης).
 * Η δύναμη αυξάνεται εκθετικά όταν το ρομπότ πλησιάζει τα όρια της περιοχής.
 * 
 * @author Manos Gerakianakis 24/12/2020 Δημιουργία
 */
public class WallForce extends Force {
    // Πολλαπλασιαστής για κλιμάκωση της έντασης της δύναμης
    private double multiplier;

    /**
     * Κατασκευαστής - αρχικοποιεί τον πολλαπλασιαστή δύναμης
     * @param multiplier Πολλαπλασιαστής έντασης δύναμης
     */
    public WallForce(double multiplier) {
        super(multiplier);
    } // end of constructor

    /**
     * Υπολογίζει τη δύναμη από τους τοίχους σε ένα συγκεκριμένο σημείο.
     * 
     * Η δύναμη υπολογίζεται βάσει της απόστασης από τα 4 όρια (τοίχους):
     * - Για x-κατεύθυνση: 1/(x²) - 1/(maxX-x)²
     * - Για y-κατεύθυνση: 1/(y²) - 1/(maxY-y)²
     * 
     * Η λογική είναι:
     * - Ο πρώτος όρος (1/x²) απωθεί από τον αριστερό τοίχο (x=0)
     * - Ο δεύτερος όρος (-1/(maxX-x)²) απωθεί από τον δεξιό τοίχο (x=maxX)
     * - Παρόμοια για y-κατεύθυνση
     * 
     * Όσο πιο κοντά στο όριο, τόσο πιο ισχυρή η απωθητική δύναμη.
     * 
     * @param point Το τρέχον σημείο θέσης
     * @param movingArea Η ορθογωνική περιοχή κίνησης (τα όρια)
     * @param saveData Εάν Force.SAVE_INFO, αποθηκεύει την τιμή στην κλάση
     * @return Πίνακας με [xForce, yForce] - τις συνιστώσες της δύναμης
     */
    public double[] calculate(FieldPoint point, Rectangle2D movingArea, int saveData) {
        double xForce = 0;
        double yForce = 0;
        
        // Υπολογισμός δύναμης στον x-άξονα
        // Απωθητική δύναμη από αριστερό τοίχο (x = 0)
        xForce += 1 / Math.pow(point.x, 2);
        // Απωθητική δύναμη από δεξιό τοίχο (x = maxX)
        xForce -= 1 / Math.pow(movingArea.getMaxX() - point.x, 2);
        
        // Υπολογισμός δύναμης στον y-άξονα  
        // Απωθητική δύναμη από κάτω τοίχο (y = 0)
        yForce += 1 / Math.pow(point.y, 2);
        // Απωθητική δύναμη από πάνω τοίχο (y = maxY)
        yForce -= 1 / Math.pow(movingArea.getMaxY() - point.y, 2);

        // Εφαρμογή πολλαπλασιαστή για κλιμάκωση έντασης
        xForce *= multiplier;
        yForce *= multiplier;
        
        // Αποθήκευση τιμών αν ζητήθηκε
        if (saveData == Force.SAVE_INFO) {
            setX(xForce);
            setY(yForce);
        }
        
        return new double[] { xForce, yForce };
    } // end of calculate()

    /**
     * Επιστρέφει το χρώμα με το οποίο σχεδιάζεται η δύναμη των τοίχων
     * @return Πράσινο χρώμα για δύναμη τοίχων
     */
    @Override
    public Color getColor() {
        return Color.GREEN;
    }

    /**
     * Επιστρέφει το όνομα αυτού του τύπου δύναμης
     * @return "WallForce"
     */
    @Override
    protected String getName() {
        return "WallForce";
    }
} // end of class WallForce