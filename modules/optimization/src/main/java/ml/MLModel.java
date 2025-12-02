package ml;

import java.io.*;

/**
 * Interface for Machine Learning models used in SJF-ML hybrid scheduling.
 * Provides methods for training, prediction, and model persistence.
 */
public interface MLModel extends Serializable {
    
    /**
     * Train the model on the provided features and labels.
     * 
     * @param features 2D array where each row is a sample and each column is a feature.
     *                 Expected features: [AT, CT, VM_MIPS]
     * @param labels   1D array of target values (actual execution times)
     * @throws Exception if training fails
     */
    void train(double[][] features, double[] labels) throws Exception;
    
    /**
     * Predict the execution time for a given set of features.
     * 
     * @param features 1D array of features for a single task: [AT, CT, VM_MIPS]
     * @return predicted execution time
     * @throws Exception if prediction fails
     */
    double predict(double[] features) throws Exception;
    
    /**
     * Predict execution times for multiple samples.
     * 
     * @param features 2D array where each row is a sample
     * @return array of predicted execution times
     * @throws Exception if prediction fails
     */
    double[] predictBatch(double[][] features) throws Exception;
    
    /**
     * Save the trained model to a file.
     * 
     * @param path file path where the model should be saved
     * @throws Exception if saving fails
     */
    void save(String path) throws Exception;
    
    /**
     * Load a trained model from a file.
     * 
     * @param path file path from which the model should be loaded
     * @throws Exception if loading fails
     */
    void load(String path) throws Exception;
    
    /**
     * Check if the model has been trained.
     * 
     * @return true if model is trained and ready for predictions
     */
    boolean isTrained();
    
    /**
     * Get the name of the ML algorithm.
     * 
     * @return algorithm name (e.g., "Linear Regression", "XGBoost")
     */
    String getAlgorithmName();
}

