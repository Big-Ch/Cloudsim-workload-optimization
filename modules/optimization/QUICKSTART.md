# SJF-ML Quick Start Guide

This guide will help you quickly get started with the SJF-ML hybrid scheduling algorithms.

## Prerequisites

- Java 8 or higher installed
- Maven 3.x installed
- Terminal/Command Prompt access

## 5-Minute Setup

### Step 1: Build the Project

```bash
cd CloudTaskSchedulingOptimization
mvn clean install
```

Expected output: `BUILD SUCCESS`

### Step 2: Generate Training Data

```bash
cd modules/optimization
mvn exec:java -Dexec.mainClass="data.DatasetGenerator"
```

This creates 19 dataset files in `src/main/resources/datasets/`.

### Step 3: Train ML Models

```bash
mvn exec:java -Dexec.mainClass="ml.ModelTrainer" -Dexec.args="100 20 50"
```

This trains both Linear Regression and XGBoost models. 

**Training parameters**:
- 100 tasks per sample
- 20 VMs
- 50 simulation samples

Expected output:
```
=== Training Linear Regression Model ===
Training time: XXX ms
Train RMSE: X.XXXX
Test RMSE: X.XXXX
Model saved to: .../linear_regression_model.bin

=== Training XGBoost Model ===
Training time: XXX ms
Train RMSE: X.XXXX
Test RMSE: X.XXXX
Model saved to: .../xgboost_model.bin
```

### Step 4: Run Quick Benchmark

```bash
mvn exec:java -Dexec.mainClass="simulation.BenchmarkRunner" -Dexec.args="--quick"
```

This compares SJF, SJF-LN, and SJF-XGB on a reduced configuration (20 and 40 VMs, 100 and 200 tasks).

Results saved to `benchmark_results/`:
- `benchmark_results.csv`
- `comparison_report.txt`

### Step 5: View Results

```bash
cat benchmark_results/comparison_report.txt
```

Or open the file in your text editor to see the performance comparison.

## What to Expect

### Model Training

The training process:
1. Generates simulation data with various task/VM configurations
2. Trains Linear Regression model (fast, ~100-500ms)
3. Trains XGBoost model (slower, ~1-5 seconds)
4. Saves models to `src/main/resources/models/`
5. Creates `training_summary.txt` with RMSE metrics

Typical RMSE values: 0.1 - 2.0 (depends on data variance)

### Benchmark Results

Expected performance (from research paper):

| Algorithm | Makespan | Resource Utilization | Notes |
|-----------|----------|---------------------|-------|
| SJF       | Baseline | Baseline            | Traditional algorithm |
| SJF-LN    | ≈ SJF    | ≈ SJF or better     | Fast predictions |
| SJF-XGB   | ≈ SJF    | ≈ SJF or better     | Best for skewed distributions |

**Improvement range**: -0.4% to +0.001% (paper results)

Key findings:
- SJF-ML algorithms should match or slightly improve SJF performance
- Load balancing improvements can be significant (up to 84% in some configs)
- XGBoost typically has slightly better accuracy than Linear Regression

## Running Full Benchmarks

For comprehensive testing (all VM and task configurations):

```bash
mvn exec:java -Dexec.mainClass="simulation.BenchmarkRunner"
```

**Warning**: This runs 150 simulations (5 VM configs × 10 task configs × 3 algorithms) and may take 10-30 minutes.

Configuration tested:
- **VM counts**: 20, 40, 60, 80, 100
- **Task counts**: 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000
- **Algorithms**: SJF, SJF-LN, SJF-XGB

## Running Tests

To verify implementation correctness:

```bash
mvn test
```

Expected: All tests pass (30+ test methods across 3 test classes)

Individual test classes:
```bash
mvn test -Dtest=LinearRegressionModelTest
mvn test -Dtest=XGBoostModelTest
mvn test -Dtest=DatasetGeneratorTest
```

## Customization

### Train with Different Configurations

More tasks and VMs for better model accuracy:
```bash
mvn exec:java -Dexec.mainClass="ml.ModelTrainer" -Dexec.args="500 50 100"
```

### Use in Your Code

```java
import simulation.Simulation;
import java.util.Random;

public class MyCloudSimulation {
    public static void main(String[] args) throws Exception {
        // Create simulation with SJF-XGB
        Simulation sim = new Simulation(
            0,              // space shared scheduler
            200,            // 200 cloudlets
            40,             // 40 VMs
            4,              // broker type 4 = SJF-XGB
            0,              // makespan fitness
            new Random(),
            false,          // verbose output
            1               // high heterogeneity
        );
        
        double makespan = sim.runSimulation(null);
        System.out.println("Makespan: " + makespan);
    }
}
```

## Troubleshooting

### Problem: "Model file not found"

**Solution**: Run model training first (Step 3 above). The brokers will fall back to traditional SJF if models aren't found.

### Problem: Maven build fails

**Solution**: 
```bash
mvn clean install -U  # Force update dependencies
```

### Problem: Out of memory during benchmark

**Solution**:
```bash
export MAVEN_OPTS="-Xmx4g"
mvn exec:java -Dexec.mainClass="simulation.BenchmarkRunner" -Dexec.args="--quick"
```

### Problem: XGBoost native library error

**Solution**: 
1. Check Java version (must be 8+)
2. Verify XGBoost4J is downloaded: `ls ~/.m2/repository/ml/dmlc/xgboost4j/`
3. Try rebuilding: `mvn clean install`

## Next Steps

1. **Analyze Results**: Compare makespan and resource utilization across algorithms
2. **Experiment**: Try different task/VM configurations
3. **Customize**: Modify XGBoost hyperparameters in `XGBoostModel.java`
4. **Extend**: Add more metrics (Cost, Energy) or implement other SJF-ML algorithms from the paper

## Key Files

After running the quick start:

```
modules/optimization/
├── src/main/resources/
│   ├── datasets/              # 19 synthetic BDT files
│   │   ├── BDT_100_tasks.csv
│   │   ├── BDT_150_tasks.csv
│   │   └── ...
│   └── models/                # Trained ML models
│       ├── linear_regression_model.bin
│       ├── xgboost_model.bin
│       └── training_summary.txt
└── benchmark_results/         # Performance comparison
    ├── benchmark_results.csv
    └── comparison_report.txt
```

## Performance Expectations

Based on typical CloudSim simulations:

- **Quick benchmark**: 1-3 minutes
- **Full benchmark**: 10-30 minutes
- **Model training (100 tasks, 20 VMs, 50 samples)**: 30-60 seconds
- **Model training (500 tasks, 50 VMs, 100 samples)**: 3-5 minutes

Results will vary based on your system specifications.

## Support

For detailed documentation, see: `modules/optimization/README.md`

For implementation details, refer to the source code:
- `broker/SJFLN_DatacenterBroker.java`
- `broker/SJFXGB_DatacenterBroker.java`
- `ml/LinearRegressionModel.java`
- `ml/XGBoostModel.java`

---

**Happy scheduling!** 🚀

