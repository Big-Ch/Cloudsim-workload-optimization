package ml;

import org.ejml.simple.SimpleMatrix;
import java.io.*;

/**
 * Linear Regression implementation using EJML for SJF-LN hybrid scheduling.
 * Uses Ordinary Least Squares (OLS) to learn the relationship between
 * task features (AT, CT, VM_MIPS) and execution time.
 */
public class LinearRegressionModel implements MLModel {
    
    private static final long serialVersionUID = 1L;
    
    private SimpleMatrix weights; // Model weights (coefficients)
    private boolean trained;
    
    public LinearRegressionModel() {
        this.trained = false;
    }
    
    @Override
    public void train(double[][] features, double[] labels) throws Exception {
        if (features == null || labels == null) {
            throw new IllegalArgumentException("Features and labels cannot be null");
        }
        
        if (features.length == 0 || features.length != labels.length) {
            throw new IllegalArgumentException("Invalid features or labels dimensions");
        }
        
        int numSamples = features.length;
        int numFeatures = features[0].length;
        
        // Add bias term (intercept) - add column of ones to features
        double[][] featuresWithBias = new double[numSamples][numFeatures + 1];
        for (int i = 0; i < numSamples; i++) {
            featuresWithBias[i][0] = 1.0; // bias term
            System.arraycopy(features[i], 0, featuresWithBias[i], 1, numFeatures);
        }
        
        // Create matrices
        SimpleMatrix X = new SimpleMatrix(featuresWithBias);
        SimpleMatrix y = new SimpleMatrix(numSamples, 1, true, labels);
        
        // Compute weights using Normal Equation: w = (X^T * X)^-1 * X^T * y
        SimpleMatrix XtX = X.transpose().mult(X);
        SimpleMatrix Xty = X.transpose().mult(y);
        
        // Add regularization to prevent singularity (Ridge regression with small lambda)
        double lambda = 0.001;
        SimpleMatrix identity = SimpleMatrix.identity(XtX.numRows());
        identity.set(0, 0, 0); // Don't regularize bias term
        XtX = XtX.plus(identity.scale(lambda));
        
        this.weights = XtX.solve(Xty);
        this.trained = true;
    }
    
    @Override
    public double predict(double[] features) throws Exception {
        if (!trained) {
            throw new IllegalStateException("Model must be trained before making predictions");
        }
        
        if (features == null || features.length == 0) {
            throw new IllegalArgumentException("Features cannot be null or empty");
        }
        
        // Add bias term
        double[] featuresWithBias = new double[features.length + 1];
        featuresWithBias[0] = 1.0;
        System.arraycopy(features, 0, featuresWithBias, 1, features.length);
        
        SimpleMatrix x = new SimpleMatrix(1, featuresWithBias.length, true, featuresWithBias);
        SimpleMatrix prediction = x.mult(weights);
        
        return prediction.get(0, 0);
    }
    
    @Override
    public double[] predictBatch(double[][] features) throws Exception {
        if (!trained) {
            throw new IllegalStateException("Model must be trained before making predictions");
        }
        
        double[] predictions = new double[features.length];
        for (int i = 0; i < features.length; i++) {
            predictions[i] = predict(features[i]);
        }
        
        return predictions;
    }
    
    @Override
    public void save(String path) throws Exception {
        if (!trained) {
            throw new IllegalStateException("Cannot save untrained model");
        }
        
        File file = new File(path);
        file.getParentFile().mkdirs();
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(weights.getDDRM().data);
            oos.writeInt(weights.numRows());
            oos.writeInt(weights.numCols());
        }
    }
    
    @Override
    public void load(String path) throws Exception {
        File file = new File(path);
        if (!file.exists()) {
            throw new FileNotFoundException("Model file not found: " + path);
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            double[] data = (double[]) ois.readObject();
            int rows = ois.readInt();
            int cols = ois.readInt();
            
            this.weights = new SimpleMatrix(rows, cols, true, data);
            this.trained = true;
        }
    }
    
    @Override
    public boolean isTrained() {
        return trained;
    }
    
    @Override
    public String getAlgorithmName() {
        return "Linear Regression";
    }
    
    /**
     * Get the model weights (for analysis/debugging).
     * 
     * @return weight matrix
     */
    public SimpleMatrix getWeights() {
        return weights;
    }
    
    /**
     * Calculate Mean Squared Error on a test set.
     * 
     * @param features test features
     * @param labels   actual labels
     * @return MSE value
     * @throws Exception if prediction fails
     */
    public double calculateMSE(double[][] features, double[] labels) throws Exception {
        double[] predictions = predictBatch(features);
        
        double mse = 0.0;
        for (int i = 0; i < labels.length; i++) {
            double error = predictions[i] - labels[i];
            mse += error * error;
        }
        
        return mse / labels.length;
    }
    
    /**
     * Calculate Root Mean Squared Error on a test set.
     * 
     * @param features test features
     * @param labels   actual labels
     * @return RMSE value
     * @throws Exception if prediction fails
     */
    public double calculateRMSE(double[][] features, double[] labels) throws Exception {
        return Math.sqrt(calculateMSE(features, labels));
    }
}

