import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.Random;

public class Benchmark {
    public static void main(String[] args) throws IOException {
        int[] dataSizes = {100, 200, 500, 1000, 2000, 5000, 10000, 20000, 30000, 40000, 50000, 60000};
        int warmUpIterations = 10;
        int benchmarkIterations = 40;

    //    int[] dataSizes = {100, 500, 1000, 5000, 10000, 15000, 20000};  // Adjusted sizes
    //    int warmUpIterations = 3;  // Reduced warm-up iterations
    //    int benchmarkIterations = 20;  // Reduced benchmark iterations

        InsertionSort insertionSort = new InsertionSort();
        QuickSort quickSort = new QuickSort();

        benchmarkAlgorithm(insertionSort, dataSizes, warmUpIterations, benchmarkIterations, "insertion_sort_results.txt");
        benchmarkAlgorithm(quickSort, dataSizes, warmUpIterations, benchmarkIterations, "quick_sort_results.txt");
    }

    private static void benchmarkAlgorithm(AbstractSort algorithm, int[] dataSizes, int warmUpIterations,
                                           int benchmarkIterations, String outputFile) throws IOException {
        try (FileWriter writer = new FileWriter(outputFile)) {
            for (int n : dataSizes) {
                writer.write(n + " ");
                Random random = new Random();

                for (int i = 0; i < benchmarkIterations; i++) {
                    int[] data = random.ints(n, 0, 10000).toArray();

                    // JVM warm-up
                    algorithm.warmUp(data, warmUpIterations);

                    // Perform benchmarking
                    int[] copy = Arrays.copyOf(data, data.length);
                    algorithm.startSort(copy);

                    // Verify correctness
                    if (!isSorted(copy)) {
                        throw new IllegalStateException("Array not sorted correctly.");
                    }

                    // Write results to the file
                    writer.write(algorithm.getCount() + " " + algorithm.getTime() + " ");
                }
                writer.write("\n");
            }
        }
    }

    // Helper method to verify if the array is sorted
    private static boolean isSorted(int[] array) {
        for (int i = 1; i < array.length; i++) {
            if (array[i] < array[i - 1]) {
                return false;
            }
        }
        return true;
    }
}
