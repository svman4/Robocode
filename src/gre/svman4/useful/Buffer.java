package gre.svman4.useful;

/**
 * @date 11 Απρ 2015
 * @author Manos Gerakianakis
 */
public class Buffer {
    /**
     * Περιέχει τα δεδομένα του buffer
     */
    private final double buffer[];
    /**
     * Δείχνει την θέση του τελευταίου στοιχείου που μπήκε στο buffer.
     */
    private int last;

    public Buffer(int size) {
        buffer = new double[size];
        last = 0;
    }

    /**
     * Επιστρέφει τον προτελευταίο αριθμό που εισήχθει στο buffer.
     * @return 
     */
    public double getBeforeLastValue() {
        if (last == 0) {
            return buffer[buffer.length - 1];
        }
        return buffer[last];
    } // end of getBeforaLastValue()

    /**
     * Επιστρέφει τον τελευταίο αριθμό που εισήχθει στο buffer.
     * @return 
     */
    public double getLastValue() {
        return buffer[last];
    } // end of getLastValue()

    public double getValue(int pos) {
        if (pos >= 0 && pos < buffer.length) {
            return buffer[pos];
        }
        return 0;
    } // end of getValue(int)

    public void insertValue(double value) {
        last++;
        if (last >= buffer.length) {
            last = 0;
        }
        buffer[last] = value;
    } // end of insertValue(int)
    @Override
    public String toString() { 
        StringBuilder text =new StringBuilder(buffer.length*4+150);
        text.append("BUFFER[").append(buffer.length).append("] ");
        text.append(last).append(" ");
        for (int i = 0 ; i<buffer.length ;i++) { 
            text.append(buffer[i]).append(" ");
        }
        return text.toString();
    } // end of toString
} // end of class Buffer
