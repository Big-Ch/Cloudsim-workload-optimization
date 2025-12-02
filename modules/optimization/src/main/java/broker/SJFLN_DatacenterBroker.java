package broker;

import ml.LinearRegressionModel;
import ml.MLModel;
import org.cloudbus.cloudsim.Cloudlet;
import org.cloudbus.cloudsim.DatacenterBroker;
import org.cloudbus.cloudsim.Log;
import org.cloudbus.cloudsim.Vm;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.core.CloudSimTags;
import org.cloudbus.cloudsim.lists.VmList;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * SJF-LN (Shortest Job First - Linear Regression) DatacenterBroker.
 * 
 * Implements hybrid scheduling by combining SJF algorithm with Linear Regression
 * ML model for predicting task execution times. The ML model provides pattern
 * recognition capabilities to improve scheduling decisions.
 * 
 * Based on the research paper: "The Evolution of Cloud through SJF-ML Hybrid Scheduling"
 */
public class SJFLN_DatacenterBroker extends DatacenterBroker {
    
    private MLModel mlModel;
    private String modelPath;
    private boolean modelLoaded;
    
    /**
     * Constructor with default model path.
     * 
     * @param name broker name
     * @throws Exception if broker creation fails
     */
    public SJFLN_DatacenterBroker(String name) throws Exception {
        super(name);
        this.modelPath = "modules/optimization/src/main/resources/models/linear_regression_model.bin";
        this.mlModel = new LinearRegressionModel();
        this.modelLoaded = false;
    }
    
    /**
     * Constructor with custom model path.
     * 
     * @param name      broker name
     * @param modelPath path to trained Linear Regression model
     * @throws Exception if broker creation fails
     */
    public SJFLN_DatacenterBroker(String name, String modelPath) throws Exception {
        super(name);
        this.modelPath = modelPath;
        this.mlModel = new LinearRegressionModel();
        this.modelLoaded = false;
    }
    
    /**
     * Set a pre-trained model directly (useful for testing).
     * 
     * @param model trained ML model
     */
    public void setModel(MLModel model) {
        this.mlModel = model;
        this.modelLoaded = model != null && model.isTrained();
    }
    
    /**
     * Load the trained ML model from file.
     * 
     * @throws Exception if model loading fails
     */
    private void loadModel() throws Exception {
        if (!modelLoaded && mlModel != null) {
            try {
                mlModel.load(modelPath);
                modelLoaded = true;
                Log.printLine(getName() + ": Linear Regression model loaded successfully from " + modelPath);
            } catch (Exception e) {
                Log.printLine(getName() + ": Warning - Could not load model from " + modelPath);
                Log.printLine(getName() + ": Falling back to traditional SJF based on cloudlet length");
                modelLoaded = false;
            }
        }
    }
    
    @Override
    protected void submitCloudlets() {
        // Try to load model if not already loaded
        if (!modelLoaded) {
            try {
                loadModel();
            } catch (Exception e) {
                Log.printLine(getName() + ": Model loading failed, using traditional SJF");
            }
        }
        
        int vmIndex = 0;
        ArrayList<CloudletPrediction> cloudletPredictions = new ArrayList<>();
        
        // Predict execution time for each cloudlet using ML model
        for (Cloudlet cloudlet : getCloudletList()) {
            double predictedTime;
            
            if (modelLoaded) {
                // Use ML prediction
                predictedTime = predictExecutionTime(cloudlet);
            } else {
                // Fallback to traditional SJF: use cloudlet length
                predictedTime = cloudlet.getCloudletLength();
            }
            
            cloudletPredictions.add(new CloudletPrediction(cloudlet, predictedTime));
        }
        
        // Sort cloudlets by predicted execution time (SJF ordering)
        cloudletPredictions.sort(Comparator.comparingDouble(cp -> cp.predictedTime));
        
        // Submit cloudlets in sorted order with round-robin VM allocation
        List<Cloudlet> successfullySubmitted = new ArrayList<>();
        
        for (CloudletPrediction cp : cloudletPredictions) {
            Cloudlet cloudlet = cp.cloudlet;
            Vm vm;
            
            // If user didn't bind this cloudlet and it has not been executed yet
            if (cloudlet.getVmId() == -1) {
                vm = getVmsCreatedList().get(vmIndex);
            } else {
                // Submit to the specific vm
                vm = VmList.getById(getVmsCreatedList(), cloudlet.getVmId());
                if (vm == null) {
                    // VM was not created
                    if (!Log.isDisabled()) {
                        Log.printConcatLine(CloudSim.clock(), ": ", getName(), 
                                ": Postponing execution of cloudlet ", cloudlet.getCloudletId(), 
                                ": bound VM not available");
                    }
                    continue;
                }
            }
            
            if (!Log.isDisabled()) {
                Log.printConcatLine(CloudSim.clock(), ": ", getName(), 
                        ": Sending cloudlet ", cloudlet.getCloudletId(), 
                        " to VM #", vm.getId(), 
                        " (predicted time: ", String.format("%.2f", cp.predictedTime), ")");
            }
            
            cloudlet.setVmId(vm.getId());
            sendNow(getVmsToDatacentersMap().get(vm.getId()), CloudSimTags.CLOUDLET_SUBMIT, cloudlet);
            cloudletsSubmitted++;
            vmIndex = (vmIndex + 1) % getVmsCreatedList().size();
            getCloudletSubmittedList().add(cloudlet);
            successfullySubmitted.add(cloudlet);
        }
        
        // Remove submitted cloudlets from waiting list
        getCloudletList().removeAll(successfullySubmitted);
    }
    
    /**
     * Predict execution time for a cloudlet using the ML model.
     * Features: [arrival_time, compute_time, avg_vm_mips]
     * 
     * @param cloudlet cloudlet to predict
     * @return predicted execution time
     */
    private double predictExecutionTime(Cloudlet cloudlet) {
        try {
            // Calculate average VM MIPS across all VMs
            double avgVmMips = 0.0;
            for (Vm vm : getVmsCreatedList()) {
                avgVmMips += vm.getMips();
            }
            avgVmMips /= getVmsCreatedList().size();
            
            // Create feature vector: [arrival_time, compute_time, vm_mips]
            // Note: CloudSim doesn't have explicit arrival time, so we use submission time (0 for all)
            // or cloudlet ID as a proxy for arrival order
            double arrivalTime = cloudlet.getCloudletId(); // Proxy for arrival order
            double computeTime = cloudlet.getCloudletLength();
            
            double[] features = {arrivalTime, computeTime, avgVmMips};
            
            // Get prediction from model
            return mlModel.predict(features);
            
        } catch (Exception e) {
            // If prediction fails, fall back to cloudlet length
            Log.printLine(getName() + ": Prediction failed for cloudlet " + 
                    cloudlet.getCloudletId() + ", using cloudlet length");
            return cloudlet.getCloudletLength();
        }
    }
    
    /**
     * Helper class to store cloudlet with its predicted execution time.
     */
    private static class CloudletPrediction {
        Cloudlet cloudlet;
        double predictedTime;
        
        CloudletPrediction(Cloudlet cloudlet, double predictedTime) {
            this.cloudlet = cloudlet;
            this.predictedTime = predictedTime;
        }
    }
    
    /**
     * Check if the ML model is loaded and ready.
     * 
     * @return true if model is loaded
     */
    public boolean isModelLoaded() {
        return modelLoaded;
    }
    
    /**
     * Get the ML model (for testing purposes).
     * 
     * @return the ML model
     */
    public MLModel getModel() {
        return mlModel;
    }
}

