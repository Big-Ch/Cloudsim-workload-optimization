# SJF-ML Hybrid Scheduling Algorithms

This module implements SJF-ML (Shortest Job First - Machine Learning) hybrid scheduling algorithms for cloud task scheduling, based on the research paper: **"The Evolution of Cloud through SJF-ML Hybrid Scheduling"** by Prathamesh Vijay Lahande (2025).

## Overview

The SJF-ML hybrid algorithms combine the traditional Shortest Job First (SJF) scheduling algorithm with Machine Learning models to provide intelligent task scheduling in cloud environments. Two ML models are implemented:

- **SJF-LN**: SJF with Linear Regression for fast, real-time predictions
- **SJF-XGB**: SJF with XGBoost for handling skewed task distributions with ensemble learning

## Architecture

### Components

```
optimization/
├── src/main/java/
│   ├── broker/
│   │   ├── MappingBroker.java           # Existing mapping-based broker
│   │   ├── SJF_DatacenterBroker.java    # Traditional SJF broker
│   │   ├── SJFLN_DatacenterBroker.java  # SJF with Linear Regression
│   │   └── SJFXGB_DatacenterBroker.java # SJF with XGBoost
│   ├── ml/
│   │   ├── MLModel.java                 # ML model interface
│   │   ├── LinearRegressionModel.java   # Linear regression implementation
│   │   ├── XGBoostModel.java            # XGBoost implementation
│   │   └── ModelTrainer.java            # Model training utility
│   ├── data/
│   │   └── DatasetGenerator.java        # Synthetic dataset generator
│   ├── scheduler/
│   │   ├── TaskScheduler.java           # Abstract scheduler
│   │   ├── MinMinScheduler.java         # Existing Min-Min algorithm
│   │   ├── MaxMinScheduler.java         # Existing Max-Max algorithm
│   │   └── ...
│   └── simulation/
│       ├── Simulation.java              # CloudSim simulation framework
│       ├── BenchmarkRunner.java         # Performance comparison tool
│       └── Util.java
├── src/test/java/                       # Unit tests
└── src/main/resources/
    ├── datasets/                        # Generated task datasets
    └── models/                          # Trained ML models
```

### How It Works

1. **Traditional SJF**: Sorts tasks by actual cloudlet length
2. **SJF-ML Enhancement**: Sorts tasks by ML-predicted execution time
3. **ML Model Training**: Models learn from historical task data with VM characteristics
4. **Pattern Recognition**: ML models detect irregularities, classify task trends, and predict execution times
5. **Intelligent Allocation**: Better decision-making through learned patterns

## Getting Started

### Prerequisites

- Java 8 or higher
- Maven 3.x
- CloudSim 4.0 (included in repository)

### Dependencies

The following dependencies are automatically managed by Maven:

- **XGBoost4J 1.7.6**: For gradient boosting ensemble learning
- **EJML 0.43.1**: For efficient linear algebra operations
- **JUnit 4.13.2**: For unit testing

### Building the Project

```bash
cd CloudTaskSchedulingOptimization
mvn clean install
```

## Usage Guide

### Step 1: Generate Synthetic Datasets

Generate Google Big Data Task (BDT) datasets based on research paper statistics:

```bash
cd modules/optimization
mvn exec:java -Dexec.mainClass="data.DatasetGenerator"
```

This creates 19 dataset files (100-1000 tasks) in `src/main/resources/datasets/`.

### Step 2: Train ML Models

Train both Linear Regression and XGBoost models:

```bash
mvn exec:java -Dexec.mainClass="ml.ModelTrainer" -Dexec.args="100 20 50"
```

Arguments: `<numCloudlets> <numVMs> <numSamples>`

- `numCloudlets`: Number of tasks per sample (default: 100)
- `numVMs`: Number of virtual machines (default: 20)
- `numSamples`: Number of simulation runs for training (default: 50)

The trained models are saved to `src/main/resources/models/`:
- `linear_regression_model.bin`
- `xgboost_model.bin`
- `training_summary.txt`

### Step 3: Run Benchmarks

Compare SJF, SJF-LN, and SJF-XGB algorithms:

**Full Benchmark** (all VM and task configurations):
```bash
mvn exec:java -Dexec.mainClass="simulation.BenchmarkRunner"
```

**Quick Benchmark** (reduced configurations for testing):
```bash
mvn exec:java -Dexec.mainClass="simulation.BenchmarkRunner" -Dexec.args="--quick"
```

Results are saved to `benchmark_results/`:
- `benchmark_results.csv`: Raw metrics
- `comparison_report.txt`: Performance comparison with improvement percentages

### Step 4: Run Unit Tests

Execute all unit tests:

```bash
mvn test
```

## Performance Metrics

The benchmark compares algorithms using two primary metrics:

1. **Makespan**: Total time to complete all tasks (lower is better)
2. **Resource Utilization**: Efficiency of VM usage (higher is better)

### Expected Results

Based on the research paper, SJF-LN and SJF-XGB should provide:

- **Similar or better makespan** compared to traditional SJF (0-0.4% improvement)
- **Equal or improved resource utilization**
- **Better load balancing** through ML-enhanced task distribution

The paper reports that:
- **SJF-XGB**: Best overall performance with 0% degradation vs SJF
- **SJF-LN**: Best cost/time performance with 0.001% improvement vs SJF
- Both algorithms provide **significant load balancing improvements** (up to 84% for certain configurations)

## API Usage

### Using SJF-LN Broker

```java
import broker.SJFLN_DatacenterBroker;
import simulation.Simulation;

// Create simulation with SJF-LN broker (brokerType = 3)
Simulation sim = new Simulation(
    0,      // cloudletSchedulerType: 0=space shared, 1=time shared
    100,    // numOfCloudlets
    20,     // numOfVMs
    3,      // brokerType: 3=SJF-LN
    0,      // fitnessType: 0=makespan, 1=resource utilization
    random,
    false,  // silent mode
    1       // highHeterogeneity
);

double makespan = sim.runSimulation(null);
```

### Using SJF-XGB Broker

```java
// Create simulation with SJF-XGB broker (brokerType = 4)
Simulation sim = new Simulation(
    0, 100, 20, 
    4,      // brokerType: 4=SJF-XGB
    0, random, false, 1
);

double makespan = sim.runSimulation(null);
```

### Training Custom Models

```java
import ml.ModelTrainer;

ModelTrainer trainer = new ModelTrainer();
trainer.trainModels(
    100,  // numCloudlets
    20,   // numVMs
    50    // numSamples
);
```

### Using ML Models Directly

```java
import ml.LinearRegressionModel;
import ml.XGBoostModel;

// Linear Regression
LinearRegressionModel lrModel = new LinearRegressionModel();
lrModel.train(features, labels);
double prediction = lrModel.predict(new double[]{at, ct, mips});
lrModel.save("my_model.bin");

// XGBoost
XGBoostModel xgbModel = new XGBoostModel();
xgbModel.train(features, labels);
double prediction = xgbModel.predict(new double[]{at, ct, mips});
xgbModel.save("my_xgb_model.bin");
```

## Configuration

### Broker Types

In `Simulation.java`, broker types are:

- `0`: MappingBroker (for metaheuristic algorithms)
- `1`: SJF_DatacenterBroker (traditional SJF)
- `2`: DatacenterBroker (default FCFS)
- `3`: SJFLN_DatacenterBroker (SJF with Linear Regression)
- `4`: SJFXGB_DatacenterBroker (SJF with XGBoost)

### ML Model Features

The ML models use three features for prediction:

1. **Arrival Time (AT)**: Task arrival order
2. **Compute Time (CT)**: Task length/complexity
3. **VM MIPS**: Average MIPS of available VMs

**Label**: Predicted execution time (CT / VM_MIPS)

### XGBoost Hyperparameters

Default XGBoost parameters (in `XGBoostModel.java`):

```java
objective: reg:squarederror  // Regression task
eta: 0.3                     // Learning rate
max_depth: 6                 // Tree depth
subsample: 0.8               // Data sampling ratio
colsample_bytree: 0.8        // Feature sampling ratio
lambda: 1.0                  // L2 regularization
num_rounds: 100              // Boosting iterations
```

## Research Background

### Paper Reference

Lahande, P. V. (2025). The Evolution of Cloud through SJF-ML Hybrid Scheduling. *Journal of Information and Organizational Sciences*, 49(2), 193-211. DOI: 10.31341/jios.49.2.3

### Key Contributions

1. **16 SJF-ML algorithms** across 4 ML categories (Classification, Ensemble Learning, Probabilistic Models, Regression)
2. **SJF-LN and SJF-XGB** identified as best performers
3. **Real-time Google BDT dataset** with 19 files (100-1000 tasks)
4. **Four metrics**: Cost, Time, Energy, Load Balancing
5. **Pattern recognition** through ML intelligence improves cloud evolution

### Implementation Notes

This implementation focuses on the two best-performing algorithms from the paper:

- **SJF-LN**: Provides ideal real-time prediction for short tasks with simple linear regression
- **SJF-XGB**: Handles skewed task distributions better with ensemble learning

The implementation uses CloudSim's existing metrics (makespan, resource utilization) which correspond to the paper's Time and Load Balancing metrics.

## Testing

### Unit Tests

Tests are provided for:

- **ML Models**: Training, prediction, save/load, error metrics
- **Data Generation**: Dataset creation, statistics validation, reproducibility
- **Integration**: End-to-end simulation tests

Run specific test classes:

```bash
mvn test -Dtest=LinearRegressionModelTest
mvn test -Dtest=XGBoostModelTest
mvn test -Dtest=DatasetGeneratorTest
```

### Test Coverage

- `LinearRegressionModelTest`: 10 test methods
- `XGBoostModelTest`: 10 test methods
- `DatasetGeneratorTest`: 6 test methods

## Troubleshooting

### Model Not Found Error

If you see "Model file not found" warnings:

1. Ensure models are trained first: `mvn exec:java -Dexec.mainClass="ml.ModelTrainer"`
2. Check model directory: `src/main/resources/models/`
3. Brokers will fall back to traditional SJF if models aren't found

### XGBoost Native Library Issues

If XGBoost fails to load native libraries:

1. Ensure XGBoost4J dependency is correctly downloaded
2. Check Maven cache: `~/.m2/repository/ml/dmlc/xgboost4j/`
3. Try: `mvn clean install -U` to force dependency updates

### Memory Issues

For large-scale benchmarks:

```bash
export MAVEN_OPTS="-Xmx4g -Xms1g"
mvn exec:java -Dexec.mainClass="simulation.BenchmarkRunner"
```

## Performance Tips

1. **Training**: Use more samples (100+) for better model accuracy
2. **Benchmarking**: Run multiple iterations and average results
3. **Production**: Pre-train models offline and load at runtime
4. **Scaling**: Test with different VM counts (20, 40, 60, 80, 100)

## Future Enhancements

Potential extensions based on the research paper:

1. **Additional Metrics**: Implement Cost and Energy metrics
2. **More SJF-ML Algorithms**: Add SJF-DT, SJF-SVM, SJF-BAY, etc.
3. **Second-Level Hybridization**: Combine SJF-XGB and SJF-LN (SJF-XL)
4. **Real Datasets**: Test with actual Google BDT or other cloud traces
5. **Online Learning**: Adapt models during runtime
6. **Multi-Objective Optimization**: Balance multiple metrics simultaneously

## Contributing

This implementation is part of a research project. For contributions:

1. Maintain compatibility with CloudSim 4.0
2. Follow existing code style and structure
3. Add unit tests for new features
4. Update documentation

## License

This module extends CloudSim which is licensed under LGPL. Please refer to the main CloudSim license for details.

## References

- CloudSim: http://cloudbus.org/cloudsim/
- XGBoost: https://xgboost.readthedocs.io/
- EJML: http://ejml.org/
- Research Paper: DOI 10.31341/jios.49.2.3

## Contact

For questions or issues related to this implementation, please refer to the main repository documentation.

---

**Last Updated**: December 2024  
**Version**: 1.0  
**CloudSim Version**: 4.0

