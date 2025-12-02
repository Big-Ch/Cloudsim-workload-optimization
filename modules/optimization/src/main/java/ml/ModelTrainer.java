package ml;

import data.DatasetGenerator;
import simulation.Simulation;
import org.cloudbus.cloudsim.Cloudlet;
import org.cloudbus.cloudsim.Log;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

/**
 * ModelTrainer for training SJF-ML hybrid scheduling models.
 * 
 * Generates training data by running simulations, then trains both
 * Linear Regression and XGBoost models on the collected data.
 */
public class ModelTrainer {
    
    private Random random;
    private String datasetDir;
    private String modelDir;
    
    public ModelTrainer() {
        this(new Random(42));
    }
    
    public ModelTrainer(Random random) {
        this.random = random;
        this.datasetDir = "modules/optimization/src/main/resources/datasets";
        this.modelDir = "modules/optimization/src/main/resources/models";
    }
    
    /**
     * Generate training data by running simulations with various configurations.
     * 
     * @param numCloudlets number of cloudlets to use
     * @param numVMs       number of VMs to use
     * @param numSamples   number of simulation runs to generate samples
     * @return training data [features, labels]
     * @throws Exception if simulation fails
     */
    public TrainingData generateTrainingData(int numCloudlets, int numVMs, int numSamples) 
            throws Exception {
        
        List<double[]> featuresList = new ArrayList<>();
        List<Double> labelsList = new ArrayList<>();
        
        System.out.println("Generating training data...");
        System.out.println("Cloudlets: " + numCloudlets + ", VMs: " + numVMs + ", Samples: " + numSamples);
        
        for (int sample = 0; sample < numSamples; sample++) {
            // Create a simulation with random seed
            Simulation sim = new Simulation(
                0,  // space shared scheduler
                numCloudlets,
                numVMs,
                2,  // Default FCFS broker for data collection
                0,  // makespan fitness
                new Random(random.nextLong()),
                true,  // silent mode
                1   // high heterogeneity
            );
            
            // Run simulation without mapping (null for non-mapping broker)
            double makespan = sim.runSimulation(null);
            
            // Get VM MIPS values
            double[] vmMips = sim.getVM_MIPS_POWERS();
            double avgVmMips = Arrays.stream(vmMips).average().orElse(500.0);
            
            // Get cloudlet lengths
            int[] cloudletLengths = sim.getCLOUDLET_LENGTHS();
            
            // Create training samples for each cloudlet
            // Features: [arrival_time, compute_time, vm_mips]
            // Label: actual execution time (compute_time / avg_vm_mips)
            for (int i = 0; i < numCloudlets; i++) {
                double arrivalTime = i; // Proxy for arrival order
                double computeTime = cloudletLengths[i];
                double executionTime = computeTime / avgVmMips;
                
                double[] features = {arrivalTime, computeTime, avgVmMips};
                featuresList.add(features);
                labelsList.add(executionTime);
            }
            
            if ((sample + 1) % 10 == 0) {
                System.out.println("  Generated " + (sample + 1) + " samples...");
            }
        }
        
        // Convert lists to arrays
        double[][] features = new double[featuresList.size()][];
        double[] labels = new double[labelsList.size()];
        
        for (int i = 0; i < featuresList.size(); i++) {
            features[i] = featuresList.get(i);
            labels[i] = labelsList.get(i);
        }
        
        System.out.println("Generated " + features.length + " training samples");
        
        return new TrainingData(features, labels);
    }
    
    /**
     * Train both Linear Regression and XGBoost models.
     * 
     * @param numCloudlets number of cloudlets
     * @param numVMs       number of VMs
     * @param numSamples   number of simulation samples
     * @throws Exception if training fails
     */
    public void trainModels(int numCloudlets, int numVMs, int numSamples) throws Exception {
        // Generate training data
        TrainingData data = generateTrainingData(numCloudlets, numVMs, numSamples);
        
        // Split into train/test (80/20)
        TrainingData[] split = data.trainTestSplit(0.8, random);
        TrainingData trainData = split[0];
        TrainingData testData = split[1];
        
        System.out.println("\nTraining set size: " + trainData.features.length);
        System.out.println("Test set size: " + testData.features.length);
        
        // Create model directory
        File modelDirFile = new File(modelDir);
        if (!modelDirFile.exists()) {
            modelDirFile.mkdirs();
        }
        
        // Train Linear Regression model
        System.out.println("\n=== Training Linear Regression Model ===");
        LinearRegressionModel lrModel = new LinearRegressionModel();
        long startTime = System.currentTimeMillis();
        lrModel.train(trainData.features, trainData.labels);
        long trainingTime = System.currentTimeMillis() - startTime;
        
        double lrTrainRMSE = lrModel.calculateRMSE(trainData.features, trainData.labels);
        double lrTestRMSE = lrModel.calculateRMSE(testData.features, testData.labels);
        
        System.out.println("Training time: " + trainingTime + " ms");
        System.out.println("Train RMSE: " + String.format("%.4f", lrTrainRMSE));
        System.out.println("Test RMSE: " + String.format("%.4f", lrTestRMSE));
        
        String lrModelPath = modelDir + File.separator + "linear_regression_model.bin";
        lrModel.save(lrModelPath);
        System.out.println("Model saved to: " + lrModelPath);
        
        // Train XGBoost model
        System.out.println("\n=== Training XGBoost Model ===");
        XGBoostModel xgbModel = new XGBoostModel();
        startTime = System.currentTimeMillis();
        xgbModel.train(trainData.features, trainData.labels);
        trainingTime = System.currentTimeMillis() - startTime;
        
        double xgbTrainRMSE = xgbModel.calculateRMSE(trainData.features, trainData.labels);
        double xgbTestRMSE = xgbModel.calculateRMSE(testData.features, testData.labels);
        
        System.out.println("Training time: " + trainingTime + " ms");
        System.out.println("Train RMSE: " + String.format("%.4f", xgbTrainRMSE));
        System.out.println("Test RMSE: " + String.format("%.4f", xgbTestRMSE));
        
        String xgbModelPath = modelDir + File.separator + "xgboost_model.bin";
        xgbModel.save(xgbModelPath);
        System.out.println("Model saved to: " + xgbModelPath);
        
        // Save training summary
        saveTrainingSummary(lrTrainRMSE, lrTestRMSE, xgbTrainRMSE, xgbTestRMSE, 
                          trainData.features.length, testData.features.length);
    }
    
    /**
     * Save training summary to file.
     */
    private void saveTrainingSummary(double lrTrainRMSE, double lrTestRMSE,
                                    double xgbTrainRMSE, double xgbTestRMSE,
                                    int trainSize, int testSize) throws IOException {
        String summaryPath = modelDir + File.separator + "training_summary.txt";
        try (PrintWriter writer = new PrintWriter(new FileWriter(summaryPath))) {
            writer.println("=== SJF-ML Model Training Summary ===");
            writer.println();
            writer.println("Training Date: " + new Date());
            writer.println("Training Set Size: " + trainSize);
            writer.println("Test Set Size: " + testSize);
            writer.println();
            writer.println("Linear Regression Model:");
            writer.println("  Train RMSE: " + String.format("%.4f", lrTrainRMSE));
            writer.println("  Test RMSE: " + String.format("%.4f", lrTestRMSE));
            writer.println();
            writer.println("XGBoost Model:");
            writer.println("  Train RMSE: " + String.format("%.4f", xgbTrainRMSE));
            writer.println("  Test RMSE: " + String.format("%.4f", xgbTestRMSE));
            writer.println();
            writer.println("Models saved in: " + modelDir);
        }
        
        System.out.println("\nTraining summary saved to: " + summaryPath);
    }
    
    /**
     * Main method to train models.
     */
    public static void main(String[] args) {
        try {
            ModelTrainer trainer = new ModelTrainer();
            
            // Parse command line arguments or use defaults
            int numCloudlets = 100;
            int numVMs = 20;
            int numSamples = 50;
            
            if (args.length >= 3) {
                numCloudlets = Integer.parseInt(args[0]);
                numVMs = Integer.parseInt(args[1]);
                numSamples = Integer.parseInt(args[2]);
            }
            
            System.out.println("=== SJF-ML Model Training ===");
            System.out.println("Configuration:");
            System.out.println("  Cloudlets: " + numCloudlets);
            System.out.println("  VMs: " + numVMs);
            System.out.println("  Samples: " + numSamples);
            System.out.println();
            
            trainer.trainModels(numCloudlets, numVMs, numSamples);
            
            System.out.println("\n=== Training Complete ===");
            
        } catch (Exception e) {
            System.err.println("Error during model training: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Helper class to hold training data.
     */
    public static class TrainingData {
        public double[][] features;
        public double[] labels;
        
        public TrainingData(double[][] features, double[] labels) {
            this.features = features;
            this.labels = labels;
        }
        
        /**
         * Split data into training and test sets.
         * 
         * @param trainRatio ratio of training data (e.g., 0.8 for 80%)
         * @param random     random number generator
         * @return array of [trainData, testData]
         */
        public TrainingData[] trainTestSplit(double trainRatio, Random random) {
            int totalSize = features.length;
            int trainSize = (int) (totalSize * trainRatio);
            int testSize = totalSize - trainSize;
            
            // Create shuffled indices
            List<Integer> indices = new ArrayList<>();
            for (int i = 0; i < totalSize; i++) {
                indices.add(i);
            }
            Collections.shuffle(indices, random);
            
            // Split data
            double[][] trainFeatures = new double[trainSize][];
            double[] trainLabels = new double[trainSize];
            double[][] testFeatures = new double[testSize][];
            double[] testLabels = new double[testSize];
            
            for (int i = 0; i < trainSize; i++) {
                int idx = indices.get(i);
                trainFeatures[i] = features[idx];
                trainLabels[i] = labels[idx];
            }
            
            for (int i = 0; i < testSize; i++) {
                int idx = indices.get(trainSize + i);
                testFeatures[i] = features[idx];
                testLabels[i] = labels[idx];
            }
            
            return new TrainingData[] {
                new TrainingData(trainFeatures, trainLabels),
                new TrainingData(testFeatures, testLabels)
            };
        }
    }
}

