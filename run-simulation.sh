#!/bin/bash
# CloudSim Simulation Runner Script
# This script runs CloudSim simulations with different scheduling algorithms

echo "================================================"
echo "CloudSim Task Scheduling Simulation"
echo "================================================"
echo ""

# Set the classpath
CLOUDSIM_JAR="modules/cloudsim/target/cloudsim-4.0.jar"
OPTIMIZATION_JAR="modules/optimization/target/optimization-4.0.jar"
MAVEN_REPO="$HOME/.m2/repository"
COMMONS_MATH="$MAVEN_REPO/org/apache/commons/commons-math3/3.3/commons-math3-3.3.jar"
EJML_DDENSE="$MAVEN_REPO/org/ejml/ejml-ddense/0.43.1/ejml-ddense-0.43.1.jar"
EJML_CORE="$MAVEN_REPO/org/ejml/ejml-core/0.43.1/ejml-core-0.43.1.jar"
EJML_SIMPLE="$MAVEN_REPO/org/ejml/ejml-simple/0.43.1/ejml-simple-0.43.1.jar"
EJML_FDENSE="$MAVEN_REPO/org/ejml/ejml-fdense/0.43.1/ejml-fdense-0.43.1.jar"
SMILE_CORE="$MAVEN_REPO/com/github/haifengl/smile-core/2.6.0/smile-core-2.6.0.jar"
SMILE_MATH="$MAVEN_REPO/com/github/haifengl/smile-math/2.6.0/smile-math-2.6.0.jar"

CLASSPATH="$CLOUDSIM_JAR:$OPTIMIZATION_JAR:$COMMONS_MATH:$EJML_DDENSE:$EJML_CORE:$EJML_SIMPLE:$EJML_FDENSE:$SMILE_CORE:$SMILE_MATH"

# Check if JARs exist
if [ ! -f "$CLOUDSIM_JAR" ]; then
    echo "ERROR: CloudSim JAR not found!"
    echo "Please build the project first: mvn clean install -DskipTests"
    exit 1
fi

if [ ! -f "$OPTIMIZATION_JAR" ]; then
    echo "ERROR: Optimization JAR not found!"
    echo "Please build the project first: mvn clean install -DskipTests"
    exit 1
fi

# Display menu
echo "Choose simulation to run:"
echo ""
echo "1. Run Test Simulation (simulation.Test)"
echo "2. Run Simple Simulation with FCFS"
echo "3. Run Simple Simulation with SJF"
echo "4. Run Simple Simulation with SJF-LN (ML Linear Regression)"
echo "5. Run Simple Simulation with SJF-XGB (ML Ensemble)"
echo "6. Run Custom Simulation (specify parameters)"
echo "7. Generate Training Dataset"
echo "8. Train ML Models"
echo "9. Run Benchmark (Compare all algorithms)"
echo "0. Exit"
echo ""

read -p "Enter your choice (0-9): " choice

case $choice in
    1)
        echo ""
        echo "Running Test Simulation..."
        echo "================================================"
        java -cp "$CLASSPATH" simulation.Test
        ;;
    2)
        echo ""
        echo "Running Simulation with FCFS (First-Come-First-Served)..."
        echo "================================================"
        java -cp "$CLASSPATH" simulation.Simulation 0 100 0
        ;;
    3)
        echo ""
        echo "Running Simulation with SJF (Shortest Job First)..."
        echo "================================================"
        java -cp "$CLASSPATH" simulation.Simulation 0 100 1
        ;;
    4)
        echo ""
        echo "Running Simulation with SJF-LN (Linear Regression)..."
        echo "================================================"
        java -cp "$CLASSPATH" simulation.Simulation 0 100 3
        ;;
    5)
        echo ""
        echo "Running Simulation with SJF-XGB (ML Ensemble)..."
        echo "================================================"
        java -cp "$CLASSPATH" simulation.Simulation 0 100 4
        ;;
    6)
        echo ""
        echo "Custom Simulation Configuration"
        echo "================================================"
        read -p "Enter datacenter architecture (0-3): " dc_arch
        read -p "Enter number of tasks (e.g., 100): " num_tasks
        echo "Broker Type:"
        echo "  0 - FCFS"
        echo "  1 - SJF"
        echo "  3 - SJF-LN"
        echo "  4 - SJF-XGB"
        read -p "Enter broker type: " broker_type
        echo ""
        echo "Running Custom Simulation..."
        echo "Configuration: DC=$dc_arch, Tasks=$num_tasks, Broker=$broker_type"
        echo "================================================"
        java -cp "$CLASSPATH" simulation.Simulation $dc_arch $num_tasks $broker_type
        ;;
    7)
        echo ""
        echo "Generating Training Dataset..."
        echo "================================================"
        java -cp "$CLASSPATH" data.DatasetGenerator
        ;;
    8)
        echo ""
        echo "ML Model Training Configuration"
        echo "================================================"
        echo "Choose training mode:"
        echo "1. Default (1000 training, 4 features, 200 test)"
        echo "2. Quick (100 training, 4 features, 20 test)"
        echo "3. Custom (specify parameters)"
        read -p "Enter your choice (1-3): " train_choice
        
        case $train_choice in
            1)
                echo "Training with Default Parameters..."
                java -cp "$CLASSPATH" ml.ModelTrainer 1000 4 200
                ;;
            2)
                echo "Training with Quick Parameters..."
                java -cp "$CLASSPATH" ml.ModelTrainer 100 4 20
                ;;
            3)
                read -p "Enter number of training samples: " train_samples
                read -p "Enter number of features (usually 4): " num_features
                read -p "Enter number of test samples: " test_samples
                echo "Training with Custom Parameters..."
                java -cp "$CLASSPATH" ml.ModelTrainer $train_samples $num_features $test_samples
                ;;
            *)
                echo "Invalid choice!"
                ;;
        esac
        ;;
    9)
        echo ""
        echo "Choose Benchmark Type:"
        echo "1. Quick Benchmark (20-40 VMs, 100-200 tasks, ~5-10 min)"
        echo "2. Full Benchmark (20-100 VMs, 100-1000 tasks, ~30-60 min)"
        read -p "Enter your choice (1-2): " bench_choice
        
        case $bench_choice in
            1)
                echo ""
                echo "Running Quick Benchmark..."
                echo "================================================"
                echo "Configuration: 20-40 VMs, 100-200 tasks"
                echo "Estimated time: 5-10 minutes"
                java -cp "$CLASSPATH" simulation.BenchmarkRunner --quick
                ;;
            2)
                echo ""
                echo "Running Full Benchmark..."
                echo "================================================"
                echo "Configuration: 20-100 VMs, 100-1000 tasks"
                echo "Estimated time: 30-60 minutes"
                echo "WARNING: This will run 150 tests!"
                read -p "Are you sure? (y/n): " confirm
                if [ "$confirm" = "y" ] || [ "$confirm" = "Y" ]; then
                    echo "Starting full benchmark..."
                    java -cp "$CLASSPATH" simulation.BenchmarkRunner
                else
                    echo "Benchmark cancelled"
                fi
                ;;
            *)
                echo "Invalid choice!"
                ;;
        esac
        ;;
    0)
        echo "Exiting..."
        exit 0
        ;;
    *)
        echo "Invalid choice!"
        exit 1
        ;;
esac

echo ""
echo "================================================"
echo "Simulation completed!"
echo "================================================"

