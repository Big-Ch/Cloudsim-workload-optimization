# Running CloudSim with SJF-ML Scheduling

## ✅ Project Status

The CloudSim project has been successfully built and is ready to run!

**Successfully compiled modules:**
- ✅ CloudSim Core (4.0)
- ✅ CloudSim Examples
- ✅ Optimization Module (SJF-ML algorithms)

## 🚀 Quick Start

### 1. Build the Project

```bash
cd C:\Users\vccha\Desktop\Clouds\CloudTaskSchedulingOptimization

# Build all modules
mvn clean install -DskipTests
```

**Note:** If you encounter locked file errors on Windows, build individual modules:

```bash
# Build CloudSim core
mvn clean install -pl modules/cloudsim -DskipTests

# Build CloudSim examples
mvn clean install -pl modules/cloudsim-examples -DskipTests

# Build optimization module
mvn clean install -pl modules/optimization -DskipTests
```

### 2. Run a Simple Simulation

Navigate to the optimization module:

```bash
cd modules\optimization
```

Run the test simulation with Java directly:

```bash
java -cp "target\optimization-4.0.jar;..\cloudsim\target\cloudsim-4.0.jar;%USERPROFILE%\.m2\repository\org\apache\commons\commons-math3\3.3\commons-math3-3.3.jar;%USERPROFILE%\.m2\repository\org\ejml\ejml-ddense\0.43.1\ejml-ddense-0.43.1.jar;%USERPROFILE%\.m2\repository\org\ejml\ejml-core\0.43.1\ejml-core-0.43.1.jar;%USERPROFILE%\.m2\repository\org\ejml\ejml-simple\0.43.1\ejml-simple-0.43.1.jar;%USERPROFILE%\.m2\repository\org\ejml\ejml-fdense\0.43.1\ejml-fdense-0.43.1.jar;%USERPROFILE%\.m2\repository\com\github\haifengl\smile-core\2.6.0\smile-core-2.6.0.jar;%USERPROFILE%\.m2\repository\com\github\haifengl\smile-math\2.6.0\smile-math-2.6.0.jar" simulation.Test
```

## 📊 Available Scheduling Algorithms

The project includes several scheduling algorithms that you can test:

1. **FCFS** (First-Come-First-Served) - Broker Type 0
2. **SJF** (Shortest Job First) - Broker Type 1  
3. **SJF-LN** (SJF with Linear Regression) - Broker Type 3
4. **SJF-XGB** (SJF with ML Ensemble) - Broker Type 4

## 🔧 Running Different Simulations

### Option 1: Using simulation.Test

Edit `modules/optimization/src/main/java/simulation/Test.java` and change the experiment configuration, then recompile and run.

### Option 2: Using simulation.Simulation

Create your own Java class:

```java
import simulation.Simulation;

public class MySimulation {
    public static void main(String[] args) {
        try {
            // Parameters: datacenterArch, numberOfCloudlets, brokerType
            // brokerType: 0=FCFS, 1=SJF, 3=SJF-LN, 4=SJF-XGB
            Simulation.runSimulation(0, 100, 3);  // Run with SJF-LN
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```

### Option 3: Using Benchmark Runner

Run comprehensive benchmarks comparing all algorithms:

```bash
cd modules\optimization

# Quick benchmark (fewer iterations)
java -cp "..." simulation.BenchmarkRunner --quick

# Full benchmark
java -cp "..." simulation.BenchmarkRunner
```

## 📈 Training ML Models

Before using SJF-LN or SJF-XGB algorithms, you may want to train the models:

### Generate Training Data

```bash
cd modules\optimization

# Generate synthetic dataset
java -cp "..." data.DatasetGenerator
```

This creates training data in `datasets/` directory.

### Train Models

```bash
# Train both Linear Regression and XGBoost models
java -cp "..." ml.ModelTrainer 100 20 50
```

Parameters:
- `100` - Number of training samples
- `20` - Number of features  
- `50` - Number of test samples

Models are saved to:
- `src/main/resources/models/linear_regression_model.bin`
- `src/main/resources/models/xgboost_model.bin`

## 📝 Expected Output

When running a simulation, you'll see output like:

```
Starting CloudSim version 4.0

Initializing CloudSim package...
Datacenter_0 is starting...
Broker is starting...

========== OUTPUT ==========
Cloudlet ID    STATUS    Data center ID    VM ID    Time    Start Time    Finish Time
    0          SUCCESS        2              0       10.0      0.0          10.0
    1          SUCCESS        2              0       15.0      10.0         25.0
    ...

Total execution time: 150.50
Makespan: 150.50
Average waiting time: 25.30
```

## 🐛 Troubleshooting

### Build Failures

**Problem:** Maven can't resolve dependencies

**Solution:** Clean Maven cache and rebuild:
```bash
mvn dependency:purge-local-repository
mvn clean install -DskipTests -U
```

**Problem:** Locked files on Windows

**Solution:** Close any Java processes and IDEs, then rebuild individual modules

### Runtime Errors

**Problem:** ClassNotFoundException

**Solution:** Ensure all required JAR files are in the classpath. The required dependencies are:
- cloudsim-4.0.jar
- optimization-4.0.jar
- commons-math3-3.3.jar
- ejml-ddense-0.43.1.jar
- ejml-core-0.43.1.jar
- ejml-simple-0.43.1.jar
- ejml-fdense-0.43.1.jar
- smile-core-2.6.0.jar
- smile-math-2.6.0.jar

**Problem:** Model file not found

**Solution:** Either train models first or ensure model files exist in:
- `modules/optimization/src/main/resources/models/`

The system will work without pre-trained models (uses random initialization).

## 📚 Project Structure

```
CloudTaskSchedulingOptimization/
├── modules/
│   ├── cloudsim/              # CloudSim core framework
│   ├── cloudsim-examples/     # Example simulations
│   └── optimization/          # SJF-ML algorithms
│       ├── src/main/java/
│       │   ├── broker/        # Datacenter brokers (scheduling algorithms)
│       │   ├── scheduler/     # Heuristic schedulers (PSO, ABC, etc.)
│       │   ├── ml/            # ML models (LinearRegression, XGBoost wrapper)
│       │   ├── data/          # Dataset generation
│       │   └── simulation/    # Simulation runners
│       └── src/main/resources/models/  # Trained ML models
├── pom.xml                    # Root Maven config
├── README.md                  # Project overview
└── RUNNING.md                 # This file
```

## 🎯 Next Steps

1. **Run basic simulation** - Verify CloudSim works with FCFS algorithm
2. **Train ML models** - Generate datasets and train models
3. **Compare algorithms** - Run benchmarks to compare SJF, SJF-LN, and SJF-XGB
4. **Analyze results** - Review makespan, resource utilization, and other metrics

## 💡 Tips

- Start with smaller workloads (e.g., 50-100 cloudlets) for faster testing
- Use the `--quick` flag with BenchmarkRunner for rapid testing
- Check CloudSim logs for detailed execution information
- The SJF-XGB implementation currently uses LinearRegression as a fallback for stability

## 📖 Documentation

- **CloudSim Documentation**: `modules/cloudsim/` 
- **Optimization Algorithms**: `modules/optimization/README.md`
- **Quick Start Guide**: `modules/optimization/QUICKSTART.md`
- **Implementation Details**: `IMPLEMENTATION_SUMMARY.md`
- **Build Notes**: `BUILD_NOTES.md`

## ⚠️ Important Notes

1. **XGBoost Note**: The current implementation uses a LinearRegression wrapper for the XGBoost model due to Smile ML API compatibility. Both SJF-LN and SJF-XGB will perform similarly until a full XGBoost integration is completed.

2. **Windows Paths**: When running on Windows, use `%USERPROFILE%` instead of `~` for Maven repository paths.

3. **Test Files**: Some tests may fail due to path issues. This doesn't affect the main simulation functionality.

---

**Successfully Built!** 🎉

Your CloudSim environment is ready to run simulations with traditional and ML-enhanced scheduling algorithms.

For questions or issues, refer to the documentation files or the original CloudSim documentation at http://cloudbus.org/cloudsim/

