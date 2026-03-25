import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;
import java.text.DecimalFormat;

public class ReportGenerator {

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#.##");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ReportGenerator().createAndShowGUI());
    }

    private void createAndShowGUI() {
        JFrame frame = new JFrame("Benchmark Report");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 300);

        JButton selectFileButton = new JButton("Select File");
        selectFileButton.addActionListener(e -> openFileAndGenerateReport(frame));

        frame.add(selectFileButton, BorderLayout.NORTH);
        frame.setVisible(true);
    }

    private void openFileAndGenerateReport(JFrame parentFrame) {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(parentFrame);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try {
                Object[][] reportData = generateReportData(selectedFile);
                displayReport(parentFrame, reportData);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(parentFrame, "Error reading file: " + e.getMessage());
            }
        }
    }

    private Object[][] generateReportData(File file) throws IOException {
        ArrayList<Object[]> reportRows = new ArrayList<>();
        Scanner scanner = new Scanner(file);

        while (scanner.hasNextLine()) {
            String[] tokens = scanner.nextLine().split(" ");
            int dataSize = Integer.parseInt(tokens[0]);

            // Extract critical counts and times from the file data
            ArrayList<Long> counts = new ArrayList<>();
            ArrayList<Long> times = new ArrayList<>();
            for (int i = 1; i < tokens.length; i += 2) {
                counts.add(Long.parseLong(tokens[i]));
                times.add(Long.parseLong(tokens[i + 1]));
            }

            // Compute averages and CoVs
            double avgCount = computeAverage(counts);
            double avgTime = computeAverage(times);
            double covCount = computeCoefficientOfVariance(counts, avgCount);
            double covTime = computeCoefficientOfVariance(times, avgTime);

            // Format values to 2 decimal places
            String formattedAvgCount = DECIMAL_FORMAT.format(avgCount);
            String formattedAvgTime = DECIMAL_FORMAT.format(avgTime);
            String formattedCovCount = DECIMAL_FORMAT.format(covCount);
            String formattedCovTime = DECIMAL_FORMAT.format(covTime);

            // Add the row to the report data
            reportRows.add(new Object[]{dataSize, formattedAvgCount, formattedCovCount + "%", formattedAvgTime, formattedCovTime + "%"});
        }

        scanner.close();
        return reportRows.toArray(new Object[0][]);
    }

    private double computeAverage(ArrayList<Long> values) {
        long sum = 0;
        for (long value : values) {
            sum += value;
        }
        return (double) sum / values.size();
    }

    private double computeCoefficientOfVariance(ArrayList<Long> values, double mean) {
        double varianceSum = 0;
        for (long value : values) {
            varianceSum += Math.pow(value - mean, 2);
        }
        double standardDeviation = Math.sqrt(varianceSum / values.size());
        return (standardDeviation / mean) * 100;
    }

    private void displayReport(JFrame parentFrame, Object[][] reportData) {
        String[] columnNames = {"Size", "Avg Count", "Coef Count", "Avg Time", "Coef Time"};
        DefaultTableModel tableModel = new DefaultTableModel(reportData, columnNames);
        JTable table = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(table);
        parentFrame.getContentPane().removeAll();
        parentFrame.add(scrollPane, BorderLayout.CENTER);
        parentFrame.revalidate();
        parentFrame.repaint();
    }
}
