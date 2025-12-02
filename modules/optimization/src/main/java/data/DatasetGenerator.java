package data;

import java.io.*;
import java.util.Random;

/**
 * Generates synthetic Google Big Data Task (BDT) datasets based on statistics
 * from the research paper "The Evolution of Cloud through SJF-ML Hybrid Scheduling".
 * 
 * Generates 19 task files with sizes from 100 to 1000 tasks (increments of 50),
 * using statistical parameters (Mean, Median, Standard Deviation) from Table 2.
 */
public class DatasetGenerator {
    
    // Statistics from Table 2 of the research paper
    private static final DatasetStats[] DATASET_STATS = {
        new DatasetStats(100, 543.1000, 549.5000, 273.6093, 135.10, 91.00, 167.42),
        new DatasetStats(150, 557.8733, 587.0000, 253.7945, 147.87, 97.00, 185.55),
        new DatasetStats(200, 573.3700, 585.5000, 275.2022, 136.10, 87.00, 178.60),
        new DatasetStats(250, 536.9560, 537.5000, 254.4490, 119.91, 89.00, 152.95),
        new DatasetStats(300, 545.1067, 552.0000, 265.7443, 138.42, 89.00, 182.21),
        new DatasetStats(350, 551.8571, 527.0000, 262.9433, 135.05, 95.00, 162.92),
        new DatasetStats(400, 552.8725, 564.5000, 263.0676, 129.67, 95.00, 150.59),
        new DatasetStats(450, 549.8956, 560.5000, 261.5785, 123.83, 91.00, 151.95),
        new DatasetStats(500, 556.3660, 560.5000, 258.0876, 130.00, 93.00, 153.38),
        new DatasetStats(550, 538.8127, 527.5000, 272.4410, 130.29, 93.00, 168.00),
        new DatasetStats(600, 542.4350, 538.5000, 258.2551, 137.24, 93.00, 175.03),
        new DatasetStats(650, 544.5800, 549.5000, 257.2584, 136.16, 93.00, 168.88),
        new DatasetStats(700, 550.8814, 550.0000, 255.6384, 124.99, 93.00, 150.30),
        new DatasetStats(750, 551.6360, 545.5000, 251.5622, 136.07, 93.00, 171.25),
        new DatasetStats(800, 560.9663, 567.0000, 256.9907, 123.70, 91.00, 149.87),
        new DatasetStats(850, 547.2741, 537.5000, 261.1188, 125.12, 91.00, 149.47),
        new DatasetStats(900, 542.2711, 538.0000, 256.2634, 133.39, 93.00, 161.45),
        new DatasetStats(950, 543.3053, 544.5000, 260.4067, 124.61, 94.00, 150.46),
        new DatasetStats(1000, 552.9770, 552.5000, 248.5605, 129.66, 93.00, 162.63)
    };
    
    private Random random;
    
    public DatasetGenerator(long seed) {
        this.random = new Random(seed);
    }
    
    public DatasetGenerator() {
        this(System.currentTimeMillis());
    }
    
    /**
     * Generate all 19 dataset files based on paper statistics.
     * 
     * @param outputDirectory directory where CSV files will be saved
     * @throws IOException if file writing fails
     */
    public void generateAllDatasets(String outputDirectory) throws IOException {
        File dir = new File(outputDirectory);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        for (DatasetStats stats : DATASET_STATS) {
            String filename = String.format("BDT_%d_tasks.csv", stats.taskCount);
            String filepath = outputDirectory + File.separator + filename;
            generateDataset(filepath, stats);
            System.out.println("Generated: " + filename);
        }
        
        System.out.println("All datasets generated successfully in: " + outputDirectory);
    }
    
    /**
     * Generate a single dataset file.
     * 
     * @param filepath output file path
     * @param stats    dataset statistics
     * @throws IOException if file writing fails
     */
    public void generateDataset(String filepath, DatasetStats stats) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filepath))) {
            // Write header
            writer.write("TaskID,ArrivalTime,ComputeTime\n");
            
            // Generate tasks
            for (int i = 0; i < stats.taskCount; i++) {
                double arrivalTime = generateValue(stats.atMean, stats.atStdDev);
                double computeTime = generateValue(stats.ctMean, stats.ctStdDev);
                
                // Ensure positive values
                arrivalTime = Math.max(0, arrivalTime);
                computeTime = Math.max(1, computeTime);
                
                writer.write(String.format("%d,%.2f,%.2f\n", i, arrivalTime, computeTime));
            }
        }
    }
    
    /**
     * Generate a value using normal distribution with given mean and standard deviation.
     * 
     * @param mean   target mean
     * @param stdDev target standard deviation
     * @return generated value
     */
    private double generateValue(double mean, double stdDev) {
        return mean + random.nextGaussian() * stdDev;
    }
    
    /**
     * Load a dataset from CSV file.
     * 
     * @param filepath path to CSV file
     * @return array of tasks [taskId][arrivalTime, computeTime]
     * @throws IOException if file reading fails
     */
    public static double[][] loadDataset(String filepath) throws IOException {
        // First pass: count lines
        int lineCount = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(filepath))) {
            reader.readLine(); // Skip header
            while (reader.readLine() != null) {
                lineCount++;
            }
        }
        
        // Second pass: read data
        double[][] data = new double[lineCount][2]; // [AT, CT]
        try (BufferedReader reader = new BufferedReader(new FileReader(filepath))) {
            reader.readLine(); // Skip header
            
            int i = 0;
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                data[i][0] = Double.parseDouble(parts[1]); // Arrival Time
                data[i][1] = Double.parseDouble(parts[2]); // Compute Time
                i++;
            }
        }
        
        return data;
    }
    
    /**
     * Get statistics for a specific task count.
     * 
     * @param taskCount number of tasks
     * @return dataset statistics, or null if not found
     */
    public static DatasetStats getStatsForTaskCount(int taskCount) {
        for (DatasetStats stats : DATASET_STATS) {
            if (stats.taskCount == taskCount) {
                return stats;
            }
        }
        return null;
    }
    
    /**
     * Main method to generate all datasets.
     */
    public static void main(String[] args) {
        String outputDir = "modules/optimization/src/main/resources/datasets";
        if (args.length > 0) {
            outputDir = args[0];
        }
        
        try {
            DatasetGenerator generator = new DatasetGenerator(42); // Fixed seed for reproducibility
            generator.generateAllDatasets(outputDir);
        } catch (IOException e) {
            System.err.println("Error generating datasets: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Inner class to hold dataset statistics from the paper.
     */
    public static class DatasetStats {
        public final int taskCount;
        public final double atMean;      // Arrival Time mean
        public final double atMedian;    // Arrival Time median
        public final double atStdDev;    // Arrival Time standard deviation
        public final double ctMean;      // Compute Time mean
        public final double ctMedian;    // Compute Time median
        public final double ctStdDev;    // Compute Time standard deviation
        
        public DatasetStats(int taskCount, double atMean, double atMedian, double atStdDev,
                          double ctMean, double ctMedian, double ctStdDev) {
            this.taskCount = taskCount;
            this.atMean = atMean;
            this.atMedian = atMedian;
            this.atStdDev = atStdDev;
            this.ctMean = ctMean;
            this.ctMedian = ctMedian;
            this.ctStdDev = ctStdDev;
        }
        
        @Override
        public String toString() {
            return String.format("DatasetStats{tasks=%d, AT(μ=%.2f, σ=%.2f), CT(μ=%.2f, σ=%.2f)}",
                    taskCount, atMean, atStdDev, ctMean, ctStdDev);
        }
    }
}

