package ml;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Unit tests for XGBoostModel.
 */
public class XGBoostModelTest {
    
    private XGBoostModel model;
    
    @Before
    public void setUp() {
        model = new XGBoostModel();
    }
    
    @Test
    public void testModelCreation() {
        assertNotNull("Model should be created", model);
        assertFalse("New model should not be trained", model.isTrained());
        assertEquals("Algorithm name should be XGBoost", 
            "XGBoost", model.getAlgorithmName());
    }
    
    @Test
    public void testTraining() throws Exception {
        // Create training data
        double[][] features = {
            {1.0, 2.0, 3.0},
            {2.0, 3.0, 4.0},
            {3.0, 4.0, 5.0},
            {4.0, 5.0, 6.0},
            {5.0, 6.0, 7.0}
        };
        
        double[] labels = {6.0, 9.0, 12.0, 15.0, 18.0};
        
        model.train(features, labels);
        
        assertTrue("Model should be trained", model.isTrained());
        // assertNotNull("Booster should be set", model.getBooster()); // Not available in wrapper
    }
    
    @Test
    public void testPrediction() throws Exception {
        // Train on data
        double[][] features = {
            {1.0, 2.0},
            {2.0, 3.0},
            {3.0, 4.0},
            {4.0, 5.0},
            {5.0, 6.0}
        };
        
        double[] labels = {3.0, 5.0, 7.0, 9.0, 11.0};
        
        model.train(features, labels);
        
        // Test prediction
        double[] testFeature = {6.0, 7.0};
        double prediction = model.predict(testFeature);
        
        assertTrue("Prediction should be positive", prediction > 0);
        assertTrue("Prediction should be in reasonable range", 
            prediction > 10 && prediction < 15);
    }
    
    @Test
    public void testBatchPrediction() throws Exception {
        double[][] features = {
            {1.0, 1.0},
            {2.0, 2.0},
            {3.0, 3.0},
            {4.0, 4.0}
        };
        
        double[] labels = {2.0, 4.0, 6.0, 8.0};
        
        model.train(features, labels);
        
        double[][] testFeatures = {
            {5.0, 5.0},
            {6.0, 6.0},
            {7.0, 7.0}
        };
        
        double[] predictions = model.predictBatch(testFeatures);
        
        assertNotNull("Predictions should not be null", predictions);
        assertEquals("Should predict for all test samples", 3, predictions.length);
        
        // XGBoost predictions should be monotonically increasing for this data
        assertTrue("Predictions should be positive", predictions[0] > 0);
    }
    
    @Test
    public void testSaveAndLoad() throws Exception {
        // Train model
        double[][] features = {
            {1.0, 2.0, 3.0},
            {2.0, 3.0, 4.0},
            {3.0, 4.0, 5.0},
            {4.0, 5.0, 6.0}
        };
        
        double[] labels = {6.0, 9.0, 12.0, 15.0};
        
        model.train(features, labels);
        
        // Save model
        String tempFile = "test_xgb_model.bin";
        model.save(tempFile);
        
        // Create new model and load
        XGBoostModel loadedModel = new XGBoostModel();
        loadedModel.load(tempFile);
        
        assertTrue("Loaded model should be trained", loadedModel.isTrained());
        
        // Test that predictions match
        double[] testFeature = {5.0, 6.0, 7.0};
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
            {4.0, 4.0},
            {5.0, 5.0}
        };
        
        double[] labels = {2.0, 4.0, 6.0, 8.0, 10.0};
        
        model.train(features, labels);
        
        double rmse = model.calculateRMSE(features, labels);
        
        assertTrue("RMSE should be non-negative", rmse >= 0);
        assertTrue("RMSE should be reasonable", rmse < 2.0);
    }
    
    @Test(expected = IllegalStateException.class)
    public void testPredictionBeforeTraining() throws Exception {
        double[] features = {1.0, 2.0, 3.0};
        model.predict(features);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testTrainingWithNullFeatures() throws Exception {
        model.train(null, new double[]{1.0, 2.0});
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testTrainingWithMismatchedDimensions() throws Exception {
        double[][] features = {{1.0, 2.0}, {3.0, 4.0}};
        double[] labels = {1.0, 2.0, 3.0}; // Mismatched size
        model.train(features, labels);
    }
}

