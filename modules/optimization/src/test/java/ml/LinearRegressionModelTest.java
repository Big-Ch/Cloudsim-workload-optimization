package ml;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Unit tests for LinearRegressionModel.
 */
public class LinearRegressionModelTest {
    
    private LinearRegressionModel model;
    
    @Before
    public void setUp() {
        model = new LinearRegressionModel();
    }
    
    @Test
    public void testModelCreation() {
        assertNotNull("Model should be created", model);
        assertFalse("New model should not be trained", model.isTrained());
        assertEquals("Algorithm name should be Linear Regression", 
            "Linear Regression", model.getAlgorithmName());
    }
    
    @Test
    public void testTraining() throws Exception {
        // Create simple training data: y = 2*x1 + 3*x2 + 1
        double[][] features = {
            {1.0, 1.0},
            {2.0, 1.0},
            {3.0, 2.0},
            {4.0, 2.0},
            {5.0, 3.0}
        };
        
        double[] labels = {6.0, 8.0, 13.0, 15.0, 20.0};
        
        model.train(features, labels);
        
        assertTrue("Model should be trained", model.isTrained());
        assertNotNull("Weights should be set", model.getWeights());
    }
    
    @Test
    public void testPrediction() throws Exception {
        // Train on simple linear relationship
        double[][] features = {
            {1.0, 2.0},
            {2.0, 3.0},
            {3.0, 4.0},
            {4.0, 5.0}
        };
        
        double[] labels = {5.0, 8.0, 11.0, 14.0};
        
        model.train(features, labels);
        
        // Test prediction
        double[] testFeature = {5.0, 6.0};
        double prediction = model.predict(testFeature);
        
        assertTrue("Prediction should be positive", prediction > 0);
        assertTrue("Prediction should be reasonable", prediction > 10 && prediction < 20);
    }
    
    @Test
    public void testBatchPrediction() throws Exception {
        double[][] features = {
            {1.0, 1.0},
            {2.0, 2.0},
            {3.0, 3.0}
        };
        
        double[] labels = {2.0, 4.0, 6.0};
        
        model.train(features, labels);
        
        double[][] testFeatures = {
            {4.0, 4.0},
            {5.0, 5.0}
        };
        
        double[] predictions = model.predictBatch(testFeatures);
        
        assertNotNull("Predictions should not be null", predictions);
        assertEquals("Should predict for all test samples", 2, predictions.length);
    }
    
    @Test
    public void testSaveAndLoad() throws Exception {
        // Train model
        double[][] features = {
            {1.0, 2.0},
            {2.0, 3.0},
            {3.0, 4.0}
        };
        
        double[] labels = {3.0, 5.0, 7.0};
        
        model.train(features, labels);
        
        // Save model
        String tempFile = "test_lr_model.bin";
        model.save(tempFile);
        
        // Create new model and load
        LinearRegressionModel loadedModel = new LinearRegressionModel();
        loadedModel.load(tempFile);
        
        assertTrue("Loaded model should be trained", loadedModel.isTrained());
        
        // Test that predictions match
        double[] testFeature = {4.0, 5.0};
        double originalPrediction = model.predict(testFeature);
        double loadedPrediction = loadedModel.predict(testFeature);
        
        assertEquals("Predictions should match", originalPrediction, loadedPrediction, 0.0001);
        
        // Clean up
        new File(tempFile).delete();
    }
    
    @Test
    public void testRMSECalculation() throws Exception {
        double[][] features = {
            {1.0, 1.0},
            {2.0, 2.0},
            {3.0, 3.0},
            {4.0, 4.0}
        };
        
        double[] labels = {2.0, 4.0, 6.0, 8.0};
        
        model.train(features, labels);
        
        double rmse = model.calculateRMSE(features, labels);
        
        assertTrue("RMSE should be non-negative", rmse >= 0);
        assertTrue("RMSE should be reasonable for training data", rmse < 1.0);
    }
    
    @Test(expected = IllegalStateException.class)
    public void testPredictionBeforeTraining() throws Exception {
        double[] features = {1.0, 2.0};
        model.predict(features);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testTrainingWithNullFeatures() throws Exception {
        model.train(null, new double[]{1.0, 2.0});
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testTrainingWithMismatchedDimensions() throws Exception {
        double[][] features = {{1.0}, {2.0}};
        double[] labels = {1.0, 2.0, 3.0}; // Mismatched size
        model.train(features, labels);
    }
}

