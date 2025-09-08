package gre.svman4.useful;

/**
 * A circular buffer to efficiently calculate the success rate over a sliding window of recent events.
 * This class is optimized for performance by maintaining a running count of successes,
 * allowing for O(1) time complexity for both insertions and success rate retrieval.
 */
public class SuccessRateBuffer {
    private final boolean[] buffer; // Stores the status of recent events (true for success, false for failure).
    private int pointer = 0;      // The index for the next insertion.
    private int successCount = 0; // Running count of successes currently in the buffer.
    private int currentSize = 0;  // Number of items currently in the buffer, up to its capacity.

    /**
     * Constructs a SuccessRateBuffer with a specified size.
     *
     * @param size The maximum number of recent events to store.
     */
    public SuccessRateBuffer(int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("Buffer size must be positive.");
        }
        this.buffer = new boolean[size];
    }

    /**
     * Inserts a new status (success or failure) into the buffer.
     * It overwrites the oldest entry if the buffer is full.
     *
     * @param isSuccess The status of the event to add.
     */
    public void insertRate(boolean isSuccess) {
        // Before overwriting the oldest entry, check if it was a success.
        // If so, decrement the success count because it's being removed from the window.
        if (currentSize == buffer.length && buffer[pointer]) {
            successCount--;
        }

        // Insert the new status.
        buffer[pointer] = isSuccess;

        // If the new entry is a success, increment the count.
        if (isSuccess) {
            successCount++;
        }

        // Move the pointer to the next position, wrapping around if necessary.
        pointer = (pointer + 1) % buffer.length;

        // Track the number of items in the buffer until it's full.
        if (currentSize < buffer.length) {
            currentSize++;
        }
    }

    /**
     * Calculates and returns the success rate based on the events currently in the buffer.
     *
     * @return The success rate as a double between 0.0 and 1.0. Returns 0.0 if the buffer is empty.
     */
    public double getSuccess() {
        if (currentSize == 0) {
            return 0.0; // Avoid division by zero if buffer is empty.
        }
        // The rate is the number of successes divided by the number of items currently stored.
        return (double) successCount / currentSize;
    }
}