package ml;

import org.ejml.simple.SimpleMatrix;
import java.io.*;

/**
 * Polynomial Regression implementation for SJF-XGB hybrid scheduling.
 * Uses polynomial features (degree 2) with Ridge regularization to capture 
 * non-linear relationships between task features and execution time.
 * This provides better prediction accuracy than simple linear regression
 * for complex task scheduling scenarios.
 */
public class XGBoostModel implements MLModel {
    
    private static final long serialVersionUID = 1L;
    
    private SimpleMatrix weights; // Model weights (coefficients)
    private boolean trained;
    private int numOriginalFeatures;
    private int degree = 2;  // Polynomial degree
    private double lambda = 0.1;  // Ridge regularization parameter
    
    public XGBoostModel() {
        this.trained = false;
    }
    
    /**
     * Constructor with custom parameters.
     * 
     * @param degree polynomial degree (1=linear, 2=quadratic, etc.)
     * @param lambda regularization parameter
     */
    public XGBoostModel(int degree, double lambda) {
        this.trained = false;
        this.degree = degree;
        this.lambda = lambda;
    }
    
    /**
     * Set model hyperparameters.
     * 
     * @param degree polynomial degree
     * @param lambda regularization parameter
     */
    public void setHyperparameters(int degree, double lambda) {
        this.degree = degree;
        this.lambda = lambda;
    }
    
    /**
     * Generate polynomial features from original features.
     * For degree=2 and features [x1, x2], generates: [1, x1, x2, x1^2, x1*x2, x2^2]
     * 
     * @param features original features
     * @return polynomial features with bias term
     */
    private double[] generatePolynomialFeatures(double[] features) {
        int n = features.length;
        
        if (degree == 1) {
            // Linear: just add bias
            double[] result = new double[n + 1];
            result[0] = 1.0;
            System.arraycopy(features, 0, result, 1, n);
            return result;
        }
        
        if (degree == 2) {
            // Quadratic: add all pairwise products and squares
            // Number of features: 1 (bias) + n (linear) + n (squares) + n*(n-1)/2 (interactions)
            int numPolyFeatures = 1 + n + n + (n * (n - 1) / 2);
            double[] result = new double[numPolyFeatures];
            
            int idx = 0;
            result[idx++] = 1.0;  // bias
            
            // Linear terms
            for (int i = 0; i < n; i++) {
                result[idx++] = features[i];
            }
            
            // Squared terms
            for (int i = 0; i < n; i++) {
                result[idx++] = features[i] * features[i];
            }
            
            // Interaction terms
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    result[idx++] = features[i] * features[j];
                }
            }
            
            return result;
        }
        
        // For higher degrees, implement as needed
        throw new UnsupportedOperationException("Polynomial degree > 2 not implemented");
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
        this.numOriginalFeatures = features[0].length;
        
        // Generate polynomial features for all samples
        double[][] polyFeatures = new double[numSamples][];
        for (int i = 0; i < numSamples; i++) {
            polyFeatures[i] = generatePolynomialFeatures(features[i]);
        }
        
        // Create matrices
        SimpleMatrix X = new SimpleMatrix(polyFeatures);
        SimpleMatrix y = new SimpleMatrix(numSamples, 1, true, labels);
        
        // Compute weights using Ridge Regression: w = (X^T * X + λI)^-1 * X^T * y
        SimpleMatrix XtX = X.transpose().mult(X);
        SimpleMatrix Xty = X.transpose().mult(y);
        
        // Add Ridge regularization
        SimpleMatrix identity = SimpleMatrix.identity(XtX.getNumRows());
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
        
        if (features.length != numOriginalFeatures) {
            throw new IllegalArgumentException("Feature dimension mismatch. Expected " + 
                numOriginalFeatures + " but got " + features.length);
        }
        
        // Generate polynomial features
        double[] polyFeatures = generatePolynomialFeatures(features);
        
        // Predict using polynomial features
        SimpleMatrix x = new SimpleMatrix(1, polyFeatures.length, true, polyFeatures);
        SimpleMatrix prediction = x.mult(weights);
        
        return prediction.get(0, 0);
    }
    
    @Override
    public double[] predictBatch(double[][] features) throws Exception {
        if (!trained) {
            throw new IllegalStateException("Model must be trained before making predictions");
        }
        
        int numSamples = features.length;
        double[] predictions = new double[numSamples];
        
        // Predict for each sample
        for (int i = 0; i < numSamples; i++) {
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
        File parentDir = file.getParentFile();
        if (parentDir != null) {
            parentDir.mkdirs();
        }
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(weights.getDDRM().data);
            oos.writeInt(weights.getNumRows());
            oos.writeInt(weights.getNumCols());
            oos.writeInt(numOriginalFeatures);
            oos.writeInt(degree);
            oos.writeDouble(lambda);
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
            this.numOriginalFeatures = ois.readInt();
            this.degree = ois.readInt();
            this.lambda = ois.readDouble();
            this.trained = true;
        }
    }
    
    @Override
    public boolean isTrained() {
        return trained;
    }
    
    @Override
    public String getAlgorithmName() {
        return "Polynomial Regression (degree " + degree + ")";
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
    
    /**
     * Get polynomial degree.
     * 
     * @return polynomial degree
     */
    public int getDegree() {
        return degree;
    }
    
    /**
     * Get regularization parameter lambda.
     * 
     * @return lambda
     */
    public double getLambda() {
        return lambda;
    }
    
    /**
     * Get number of original features.
     * 
     * @return number of original features
     */
    public int getNumOriginalFeatures() {
        return numOriginalFeatures;
    }
    
    /**
     * Get number of polynomial features (including bias).
     * 
     * @return number of polynomial features
     */
    public int getNumPolynomialFeatures() {
        if (weights == null) {
            return 0;
        }
        return weights.getNumRows();
    }
}

