package simulation;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * BenchmarkRunner for comparing SJF-ML hybrid scheduling algorithms.
 * 
 * Runs simulations with different algorithms (SJF, SJF-LN, SJF-XGB) across
 * multiple configurations and generates performance comparison reports.
 */
public class BenchmarkRunner {
    
    private Random random;
    private String outputDir;
    
    // VM configurations to test (from paper: 20, 40, 60, 80, 100)
    private static final int[] VM_COUNTS = {20, 40, 60, 80, 100};
    
    // Task counts to test (subset from paper: 100, 200, 300, ..., 1000)
    private static final int[] TASK_COUNTS = {100, 200, 300, 400, 500, 600, 700, 800, 900, 1000};
    
    // Broker types
    private static final int BROKER_SJF = 1;      // Traditional SJF
    private static final int BROKER_SJF_LN = 3;   // SJF with Linear Regression
    private static final int BROKER_SJF_XGB = 4;  // SJF with XGBoost
    
    public BenchmarkRunner() {
        this(new Random(42));
    }
    
    public BenchmarkRunner(Random random) {
        this.random = random;
        this.outputDir = "benchmark_results";
    }
    
    /**
     * Run comprehensive benchmark comparing all algorithms.
     * 
     * @throws Exception if simulation fails
     */
    public void runFullBenchmark() throws Exception {
        System.out.println("=== SJF-ML Hybrid Scheduling Benchmark ===");
        System.out.println("Start time: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        System.out.println();
        
        // Create output directory
        File dir = new File(outputDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        List<BenchmarkResult> results = new ArrayList<>();
        
        int totalTests = VM_COUNTS.length * TASK_COUNTS.length * 3; // 3 algorithms
        int currentTest = 0;
        
        // Run benchmarks for each configuration
        for (int numVMs : VM_COUNTS) {
            for (int numTasks : TASK_COUNTS) {
                System.out.println("\n--- Configuration: " + numTasks + " tasks, " + numVMs + " VMs ---");
                
                // Test SJF
                currentTest++;
                System.out.print("[" + currentTest + "/" + totalTests + "] Testing SJF... ");
                BenchmarkResult sjfResult = runBenchmark("SJF", BROKER_SJF, numTasks, numVMs);
                results.add(sjfResult);
                System.out.println("Done. Makespan: " + String.format("%.2f", sjfResult.makespan));
                
                // Test SJF-LN
                currentTest++;
                System.out.print("[" + currentTest + "/" + totalTests + "] Testing SJF-LN... ");
                BenchmarkResult sjfLnResult = runBenchmark("SJF-LN", BROKER_SJF_LN, numTasks, numVMs);
                results.add(sjfLnResult);
                System.out.println("Done. Makespan: " + String.format("%.2f", sjfLnResult.makespan));
                
                // Test SJF-XGB
                currentTest++;
                System.out.print("[" + currentTest + "/" + totalTests + "] Testing SJF-XGB... ");
                BenchmarkResult sjfXgbResult = runBenchmark("SJF-XGB", BROKER_SJF_XGB, numTasks, numVMs);
                results.add(sjfXgbResult);
                System.out.println("Done. Makespan: " + String.format("%.2f", sjfXgbResult.makespan));
            }
        }
        
        // Save results
        saveResultsToCSV(results);
        generateComparisonReport(results);
        
        System.out.println("\n=== Benchmark Complete ===");
        System.out.println("Results saved to: " + outputDir);
    }
    
    /**
     * Run a single benchmark test.
     * 
     * @param algorithmName name of algorithm
     * @param brokerType    broker type ID
     * @param numTasks      number of tasks
     * @param numVMs        number of VMs
     * @return benchmark result
     * @throws Exception if simulation fails
     */
    private BenchmarkResult runBenchmark(String algorithmName, int brokerType, 
                                        int numTasks, int numVMs) throws Exception {
        
        long startTime = System.currentTimeMillis();
        
        // Create simulation
        Simulation sim = new Simulation(
            0,          // space shared scheduler
            numTasks,
            numVMs,
            brokerType,
            0,          // makespan fitness
            new Random(random.nextLong()),
            true,       // silent mode
            1           // high heterogeneity
        );
        
        // Run simulation
        double makespan = sim.runSimulation(null);
        double resourceUtilization = sim.calculateActualResourceUtilization(null);
        
        long executionTime = System.currentTimeMillis() - startTime;
        
        return new BenchmarkResult(
            algorithmName,
            numTasks,
            numVMs,
            makespan,
            resourceUtilization,
            executionTime
        );
    }
    
    /**
     * Save benchmark results to CSV file.
     */
    private void saveResultsToCSV(List<BenchmarkResult> results) throws IOException {
        // Create output directory if it doesn't exist
        File dir = new File(outputDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        String filename = outputDir + File.separator + "benchmark_results.csv";
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            // Write header
            writer.println("Algorithm,Tasks,VMs,Makespan,ResourceUtilization,ExecutionTime_ms");
            
            // Write results
            for (BenchmarkResult result : results) {
                writer.printf("%s,%d,%d,%.4f,%.4f,%d%n",
                    result.algorithm,
                    result.numTasks,
                    result.numVMs,
                    result.makespan,
                    result.resourceUtilization,
                    result.executionTime
                );
            }
        }
        
        System.out.println("\nResults saved to: " + filename);
    }
    
    /**
     * Generate comparison report with improvement percentages.
     */
    private void generateComparisonReport(List<BenchmarkResult> results) throws IOException {
        // Create output directory if it doesn't exist
        File dir = new File(outputDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        String filename = outputDir + File.separator + "comparison_report.txt";
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("=== SJF-ML Hybrid Scheduling Performance Comparison ===");
            writer.println();
            writer.println("Generated: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            writer.println();
            
            // Group results by configuration
            Map<String, List<BenchmarkResult>> groupedResults = new HashMap<>();
            for (BenchmarkResult result : results) {
                String key = result.numTasks + "_" + result.numVMs;
                groupedResults.computeIfAbsent(key, k -> new ArrayList<>()).add(result);
            }
            
            // Calculate and write comparisons
            writer.println("Configuration-wise Comparison:");
            writer.println("=" .repeat(80));
            writer.println();
            
            for (int numVMs : VM_COUNTS) {
                writer.println("VM Count: " + numVMs);
                writer.println("-".repeat(80));
                writer.printf("%-10s | %-10s | %-15s | %-15s | %-15s%n", 
                    "Tasks", "Algorithm", "Makespan", "Res. Util.", "Improvement %");
                writer.println("-".repeat(80));
                
                for (int numTasks : TASK_COUNTS) {
                    String key = numTasks + "_" + numVMs;
                    List<BenchmarkResult> configResults = groupedResults.get(key);
                    
                    if (configResults != null && configResults.size() == 3) {
                        // Find SJF baseline
                        BenchmarkResult sjfResult = configResults.stream()
                            .filter(r -> r.algorithm.equals("SJF"))
                            .findFirst()
                            .orElse(null);
                        
                        if (sjfResult != null) {
                            for (BenchmarkResult result : configResults) {
                                double improvement = calculateImprovement(
                                    sjfResult.makespan, result.makespan);
                                
                                writer.printf("%-10d | %-10s | %15.4f | %15.4f | %14.2f%%%n",
                                    result.numTasks,
                                    result.algorithm,
                                    result.makespan,
                                    result.resourceUtilization,
                                    improvement
                                );
                            }
                        }
                    }
                }
                writer.println();
            }
            
            // Summary statistics
            writer.println();
            writer.println("Summary Statistics:");
            writer.println("=".repeat(80));
            
            Map<String, DoubleSummaryStatistics> makespanStats = new HashMap<>();
            Map<String, DoubleSummaryStatistics> utilizationStats = new HashMap<>();
            
            for (BenchmarkResult result : results) {
                makespanStats.computeIfAbsent(result.algorithm, k -> new DoubleSummaryStatistics())
                    .accept(result.makespan);
                utilizationStats.computeIfAbsent(result.algorithm, k -> new DoubleSummaryStatistics())
                    .accept(result.resourceUtilization);
            }
            
            writer.printf("%-10s | %15s | %15s | %15s%n", 
                "Algorithm", "Avg Makespan", "Avg Res. Util.", "Avg Exec. Time");
            writer.println("-".repeat(80));
            
            for (String algo : Arrays.asList("SJF", "SJF-LN", "SJF-XGB")) {
                DoubleSummaryStatistics mStats = makespanStats.get(algo);
                DoubleSummaryStatistics uStats = utilizationStats.get(algo);
                
                double avgExecTime = results.stream()
                    .filter(r -> r.algorithm.equals(algo))
                    .mapToLong(r -> r.executionTime)
                    .average()
                    .orElse(0);
                
                writer.printf("%-10s | %15.4f | %15.4f | %12.0f ms%n",
                    algo,
                    mStats.getAverage(),
                    uStats.getAverage(),
                    avgExecTime
                );
            }
            
            writer.println();
            writer.println("Notes:");
            writer.println("- Improvement % is calculated as: ((SJF - Algorithm) / SJF) * 100");
            writer.println("- Positive improvement means the algorithm is better (lower makespan)");
            writer.println("- Negative improvement means the algorithm is worse");
        }
        
        System.out.println("Comparison report saved to: " + filename);
    }
    
    /**
     * Calculate improvement percentage compared to baseline.
     * 
     * @param baseline baseline value
     * @param current  current value
     * @return improvement percentage (positive = better)
     */
    private double calculateImprovement(double baseline, double current) {
        return ((baseline - current) / baseline) * 100.0;
    }
    
    /**
     * Run a quick benchmark for testing.
     */
    public void runQuickBenchmark() throws Exception {
        System.out.println("=== Quick Benchmark (Reduced Scale) ===");
        
        List<BenchmarkResult> results = new ArrayList<>();
        
        int[] quickVMs = {20, 40};
        int[] quickTasks = {100, 200};
        
        for (int numVMs : quickVMs) {
            for (int numTasks : quickTasks) {
                System.out.println("\nTesting: " + numTasks + " tasks, " + numVMs + " VMs");
                
                results.add(runBenchmark("SJF", BROKER_SJF, numTasks, numVMs));
                results.add(runBenchmark("SJF-LN", BROKER_SJF_LN, numTasks, numVMs));
                results.add(runBenchmark("SJF-XGB", BROKER_SJF_XGB, numTasks, numVMs));
            }
        }
        
        saveResultsToCSV(results);
        generateComparisonReport(results);
        
        System.out.println("\nQuick benchmark complete!");
    }
    
    /**
     * Main method to run benchmarks.
     */
    public static void main(String[] args) {
        try {
            BenchmarkRunner runner = new BenchmarkRunner();
            
            if (args.length > 0 && args[0].equals("--quick")) {
                runner.runQuickBenchmark();
            } else {
                runner.runFullBenchmark();
            }
            
        } catch (Exception e) {
            System.err.println("Error during benchmark: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Class to hold benchmark result data.
     */
    private static class BenchmarkResult {
        String algorithm;
        int numTasks;
        int numVMs;
        double makespan;
        double resourceUtilization;
        long executionTime;
        
        BenchmarkResult(String algorithm, int numTasks, int numVMs, 
                       double makespan, double resourceUtilization, long executionTime) {
            this.algorithm = algorithm;
            this.numTasks = numTasks;
            this.numVMs = numVMs;
            this.makespan = makespan;
            this.resourceUtilization = resourceUtilization;
            this.executionTime = executionTime;
        }
    }
}

