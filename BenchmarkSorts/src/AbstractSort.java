import java.util.Arrays;

public abstract class AbstractSort {
    private long operationCount = 0;
    private long startTime = 0;
    private long elapsedTime = 0;

    // Abstract method to be implemented by each sorting algorithm
    public abstract void sort(int[] array);

    // Start the sort: Reset counters and record the start time
    public void startSort(int[] array) {
        operationCount = 0;  // Reset the operation count
        startTime = System.nanoTime();  // Start timer
        sort(array);  // Perform sorting
        endSort();  // Record elapsed time
    }

    // End the sort: Calculate elapsed time
    private void endSort() {
        elapsedTime = System.nanoTime() - startTime;
    }

    // Increment the critical operation counter
    public void incrementCount() {
        operationCount++;
    }

    // Get the critical operation count
    public long getCount() {
        return operationCount;
    }

    // Get the elapsed time in nanoseconds
    public long getTime() {
        return elapsedTime;
    }

    // JVM warm-up to stabilize performance
    public void warmUp(int[] array, int iterations) {
        for (int i = 0; i < iterations; i++) {
            int[] copy = Arrays.copyOf(array, array.length);
            sort(copy);  // Perform sorting without tracking time
        }
    }
}
