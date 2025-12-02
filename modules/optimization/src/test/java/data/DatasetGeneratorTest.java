package data;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

/**
 * Unit tests for DatasetGenerator.
 */
public class DatasetGeneratorTest {
    
    private DatasetGenerator generator;
    private String testOutputDir;
    
    @Before
    public void setUp() {
        generator = new DatasetGenerator(42); // Fixed seed for reproducibility
        testOutputDir = "test_datasets";
    }
    
    @Test
    public void testGeneratorCreation() {
        assertNotNull("Generator should be created", generator);
    }
    
    @Test
    public void testGenerateSingleDataset() throws IOException {
        DatasetGenerator.DatasetStats stats = 
            DatasetGenerator.getStatsForTaskCount(100);
        
        assertNotNull("Stats for 100 tasks should exist", stats);
        
        String filepath = testOutputDir + File.separator + "test_dataset.csv";
        generator.generateDataset(filepath, stats);
        
        File file = new File(filepath);
        assertTrue("Dataset file should be created", file.exists());
        
        // Load and verify
        double[][] data = DatasetGenerator.loadDataset(filepath);
        assertEquals("Should have 100 tasks", 100, data.length);
        assertEquals("Should have 2 features (AT, CT)", 2, data[0].length);
        
        // Verify all values are non-negative
        for (int i = 0; i < data.length; i++) {
            assertTrue("Arrival time should be non-negative", data[i][0] >= 0);
            assertTrue("Compute time should be positive", data[i][1] >= 1);
        }
        
        // Clean up
        file.delete();
        new File(testOutputDir).delete();
    }
    
    @Test
    public void testGetStatsForTaskCount() {
        // Test valid task counts
        assertNotNull("Stats for 100 should exist", 
            DatasetGenerator.getStatsForTaskCount(100));
        assertNotNull("Stats for 500 should exist", 
            DatasetGenerator.getStatsForTaskCount(500));
        assertNotNull("Stats for 1000 should exist", 
            DatasetGenerator.getStatsForTaskCount(1000));
        
        // Test invalid task count
        assertNull("Stats for 99 should not exist", 
            DatasetGenerator.getStatsForTaskCount(99));
        assertNull("Stats for 1001 should not exist", 
            DatasetGenerator.getStatsForTaskCount(1001));
    }
    
    @Test
    public void testDatasetStatsValues() {
        DatasetGenerator.DatasetStats stats = 
            DatasetGenerator.getStatsForTaskCount(100);
        
        assertEquals("Task count should be 100", 100, stats.taskCount);
        assertTrue("AT mean should be positive", stats.atMean > 0);
        assertTrue("AT stddev should be positive", stats.atStdDev > 0);
        assertTrue("CT mean should be positive", stats.ctMean > 0);
        assertTrue("CT stddev should be positive", stats.ctStdDev > 0);
        
        // Values from paper for 100 tasks
        assertEquals("AT mean should match paper", 543.1000, stats.atMean, 0.0001);
        assertEquals("CT mean should match paper", 135.10, stats.ctMean, 0.01);
    }
    
    @Test
    public void testLoadDataset() throws IOException {
        // Generate a test dataset
        DatasetGenerator.DatasetStats stats = 
            DatasetGenerator.getStatsForTaskCount(100);
        
        String filepath = testOutputDir + File.separator + "test_load.csv";
        generator.generateDataset(filepath, stats);
        
        // Load dataset
        double[][] data = DatasetGenerator.loadDataset(filepath);
        
        assertNotNull("Loaded data should not be null", data);
        assertEquals("Should load 100 tasks", 100, data.length);
        
        // Clean up
        new File(filepath).delete();
        new File(testOutputDir).delete();
    }
    
    @Test
    public void testReproducibility() throws IOException {
        DatasetGenerator gen1 = new DatasetGenerator(12345);
        DatasetGenerator gen2 = new DatasetGenerator(12345);
        
        DatasetGenerator.DatasetStats stats = 
            DatasetGenerator.getStatsForTaskCount(100);
        
        String file1 = testOutputDir + File.separator + "repro1.csv";
        String file2 = testOutputDir + File.separator + "repro2.csv";
        
        gen1.generateDataset(file1, stats);
        gen2.generateDataset(file2, stats);
        
        double[][] data1 = DatasetGenerator.loadDataset(file1);
        double[][] data2 = DatasetGenerator.loadDataset(file2);
        
        assertEquals("Both datasets should have same size", data1.length, data2.length);
        
        // With same seed, datasets should be identical
        for (int i = 0; i < data1.length; i++) {
            assertEquals("AT should match", data1[i][0], data2[i][0], 0.0001);
            assertEquals("CT should match", data1[i][1], data2[i][1], 0.0001);
        }
        
        // Clean up
        new File(file1).delete();
        new File(file2).delete();
        new File(testOutputDir).delete();
    }
}

