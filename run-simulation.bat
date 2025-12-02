@echo off
REM CloudSim Simulation Runner Script
REM This script runs CloudSim simulations with different scheduling algorithms

echo ================================================
echo CloudSim Task Scheduling Simulation
echo ================================================
echo.

REM Set the classpath
set CLOUDSIM_JAR=modules\cloudsim\target\cloudsim-4.0.jar
set OPTIMIZATION_JAR=modules\optimization\target\optimization-4.0.jar
set MAVEN_REPO=%USERPROFILE%\.m2\repository
set COMMONS_MATH=%MAVEN_REPO%\org\apache\commons\commons-math3\3.3\commons-math3-3.3.jar

REM EJML libraries (required for Polynomial Regression model)
set EJML_ALL=%MAVEN_REPO%\org\ejml\ejml-all\0.43.1\ejml-all-0.43.1.jar
set EJML_DDENSE=%MAVEN_REPO%\org\ejml\ejml-ddense\0.43.1\ejml-ddense-0.43.1.jar
set EJML_CORE=%MAVEN_REPO%\org\ejml\ejml-core\0.43.1\ejml-core-0.43.1.jar
set EJML_SIMPLE=%MAVEN_REPO%\org\ejml\ejml-simple\0.43.1\ejml-simple-0.43.1.jar
set EJML_FDENSE=%MAVEN_REPO%\org\ejml\ejml-fdense\0.43.1\ejml-fdense-0.43.1.jar
set EJML_DSPARSE=%MAVEN_REPO%\org\ejml\ejml-dsparse\0.43.1\ejml-dsparse-0.43.1.jar
set EJML_FSPARSE=%MAVEN_REPO%\org\ejml\ejml-fsparse\0.43.1\ejml-fsparse-0.43.1.jar
set EJML_CDENSE=%MAVEN_REPO%\org\ejml\ejml-cdense\0.43.1\ejml-cdense-0.43.1.jar
set EJML_ZDENSE=%MAVEN_REPO%\org\ejml\ejml-zdense\0.43.1\ejml-zdense-0.43.1.jar

REM Smile ML libraries (optional, for future enhancements)
set SMILE_CORE=%MAVEN_REPO%\com\github\haifengl\smile-core\2.6.0\smile-core-2.6.0.jar
set SMILE_MATH=%MAVEN_REPO%\com\github\haifengl\smile-math\2.6.0\smile-math-2.6.0.jar

set CLASSPATH=%CLOUDSIM_JAR%;%OPTIMIZATION_JAR%;%COMMONS_MATH%;%EJML_ALL%;%EJML_DDENSE%;%EJML_CORE%;%EJML_SIMPLE%;%EJML_FDENSE%;%EJML_DSPARSE%;%EJML_FSPARSE%;%EJML_CDENSE%;%EJML_ZDENSE%;%SMILE_CORE%;%SMILE_MATH%

REM Check if JARs exist
if not exist "%CLOUDSIM_JAR%" (
    echo ERROR: CloudSim JAR not found!
    echo Please build the project first: mvn clean install -DskipTests
    pause
    exit /b 1
)

if not exist "%OPTIMIZATION_JAR%" (
    echo ERROR: Optimization JAR not found!
    echo Please build the project first: mvn clean install -DskipTests
    pause
    exit /b 1
)

:start
REM Display menu
echo Choose simulation to run:
echo.
echo 1. Run Test Simulation (simulation.Test)
echo 2. Run Simple Simulation with FCFS
echo 3. Run Simple Simulation with SJF
echo 4. Run Simple Simulation with SJF-LN (ML Linear Regression)
echo 5. Run Simple Simulation with SJF-XGB (ML Polynomial Regression)
echo 6. Run Custom Simulation (specify parameters)
echo 7. Generate Training Dataset
echo 8. Train ML Models (Linear + Polynomial)
echo 9. Run Benchmark (Compare all algorithms)
echo 0. Exit
echo.

set /p choice="Enter your choice (0-9): "

if "%choice%"=="1" goto test
if "%choice%"=="2" goto fcfs
if "%choice%"=="3" goto sjf
if "%choice%"=="4" goto sjfln
if "%choice%"=="5" goto sjfxgb
if "%choice%"=="6" goto custom
if "%choice%"=="7" goto dataset
if "%choice%"=="8" goto train
if "%choice%"=="9" goto benchmark
if "%choice%"=="0" goto end

echo Invalid choice!
pause
goto end

:test
echo.
echo Running Test Simulation...
echo ================================================
java -cp "%CLASSPATH%" simulation.Test
goto end

:fcfs
echo.
echo Running Simulation with FCFS (First-Come-First-Served)...
echo ================================================
java -cp "%CLASSPATH%" simulation.Simulation 0 100 0
goto end

:sjf
echo.
echo Running Simulation with SJF (Shortest Job First)...
echo ================================================
java -cp "%CLASSPATH%" simulation.Simulation 0 100 1
goto end

:sjfln
echo.
echo Running Simulation with SJF-LN (Linear Regression)...
echo ================================================
java -cp "%CLASSPATH%" simulation.Simulation 0 100 3
goto end

:sjfxgb
echo.
echo Running Simulation with SJF-XGB (Polynomial Regression)...
echo ================================================
java -cp "%CLASSPATH%" simulation.Simulation 0 100 4
goto end

:custom
echo.
echo Custom Simulation Configuration
echo ================================================
echo.
echo Datacenter Architecture (0-3):
set /p dc_arch="Enter datacenter architecture: "
echo.
echo Number of Cloudlets (tasks):
set /p num_tasks="Enter number of tasks (e.g., 100): "
echo.
echo Broker Type:
echo   0 - FCFS (First-Come-First-Served)
echo   1 - SJF (Shortest Job First)
echo   3 - SJF-LN (with Linear Regression)
echo   4 - SJF-XGB (with Polynomial Regression)
set /p broker_type="Enter broker type: "
echo.
echo Running Custom Simulation...
echo Configuration: DC=%dc_arch%, Tasks=%num_tasks%, Broker=%broker_type%
echo ================================================
java -cp "%CLASSPATH%" simulation.Simulation %dc_arch% %num_tasks% %broker_type%
goto end

:dataset
echo.
echo Generating Training Dataset...
echo ================================================
java -cp "%CLASSPATH%" data.DatasetGenerator
goto end

:train
echo.
echo ML Model Training Configuration
echo ================================================
echo.
echo Choose training mode:
echo 1. Default (1000 training, 4 features, 200 test samples)
echo 2. Quick (100 training, 4 features, 20 test samples)
echo 3. Custom (specify parameters)
echo 4. Back to main menu
echo.
set /p train_choice="Enter your choice (1-4): "

if "%train_choice%"=="1" goto train_default
if "%train_choice%"=="2" goto train_quick
if "%train_choice%"=="3" goto train_custom
if "%train_choice%"=="4" goto menu

echo Invalid choice!
pause
goto train

:train_default
echo.
echo Training with Default Parameters...
echo ================================================
echo Training samples: 1000
echo Features: 4
echo Test samples: 200
echo.
java -cp "%CLASSPATH%" ml.ModelTrainer 1000 4 200
goto end

:train_quick
echo.
echo Training with Quick Parameters...
echo ================================================
echo Training samples: 100
echo Features: 4
echo Test samples: 20
echo.
java -cp "%CLASSPATH%" ml.ModelTrainer 100 4 20
goto end

:train_custom
echo.
echo Custom Training Configuration
echo ================================================
echo.
set /p train_samples="Enter number of training samples (e.g., 1000): "
set /p num_features="Enter number of features (usually 4): "
set /p test_samples="Enter number of test samples (e.g., 200): "
echo.
echo Training with Custom Parameters...
echo ================================================
echo Training samples: %train_samples%
echo Features: %num_features%
echo Test samples: %test_samples%
echo.
java -cp "%CLASSPATH%" ml.ModelTrainer %train_samples% %num_features% %test_samples%
goto end

:benchmark
echo.
echo Choose Benchmark Type:
echo.
echo 1. Quick Benchmark (20-40 VMs, 100-200 tasks, ~5-10 minutes)
echo 2. Full Benchmark (20-100 VMs, 100-1000 tasks, ~30-60 minutes)
echo 3. Back to main menu
echo.
set /p bench_choice="Enter your choice (1-3): "

if "%bench_choice%"=="1" goto benchmark_quick
if "%bench_choice%"=="2" goto benchmark_full
if "%bench_choice%"=="3" goto menu

echo Invalid choice!
pause
goto benchmark

:benchmark_quick
echo.
echo Running Quick Benchmark...
echo ================================================
echo Configuration: 20-40 VMs, 100-200 tasks
echo Estimated time: 5-10 minutes
echo.
java -cp "%CLASSPATH%" simulation.BenchmarkRunner --quick
goto end

:benchmark_full
echo.
echo Running Full Benchmark...
echo ================================================
echo Configuration: 20-100 VMs, 100-1000 tasks
echo Estimated time: 30-60 minutes
echo WARNING: This will run 150 tests!
echo.
set /p confirm="Are you sure? (Y/N): "
if /i not "%confirm%"=="Y" goto benchmark
echo.
echo Starting full benchmark...
java -cp "%CLASSPATH%" simulation.BenchmarkRunner
goto end

:menu
cls
goto start

:end
echo.
echo ================================================
echo Simulation completed!
echo ================================================
pause

