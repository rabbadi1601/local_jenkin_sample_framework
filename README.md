# Local Jenkins Sample Framework

This is a small Maven + TestNG sample project to test a Jenkins pipeline on a local Jenkins installation without Docker.

## What is included
- `testng-smoke.xml` for smoke execution
- `testng-regression.xml` for regression execution
- TestNG groups: `smoke`, `sanity`, `regression`
- `Jenkinsfile` with smoke pass percentage gating
- one intentional regression failure to demonstrate gating behavior

## Project structure
```text
local-jenkins-sample-framework/
├── Jenkinsfile
├── pom.xml
├── testng-smoke.xml
├── testng-regression.xml
├── src/
│   ├── main/java/com/framework/utils/TestNgReportUtil.java
│   └── test/java/com/framework/tests/
│       ├── LoginTest.java
│       ├── HomeTest.java
│       └── CheckoutTest.java
```

## Local run commands
### Compile
```bash
mvn clean compile
```

### Run smoke suite
```bash
mvn test -DsuiteXmlFile=testng-smoke.xml
```

### Run regression suite
```bash
mvn test -DsuiteXmlFile=testng-regression.xml
```

## What to expect
- Smoke suite should pass fully.
- Regression suite contains one intentional failure in `completeCheckoutTest()`.
- Jenkins calculates smoke pass percentage from `test-output/testng-results.xml`.
- Regression runs only when smoke pass percentage meets the configured threshold and branch/manual gate condition is satisfied.

## Jenkins setup on local machine
1. Create a Pipeline job in Jenkins.
2. Point it to this repo or local SCM workspace.
3. Ensure Maven is configured in Jenkins and available in PATH.
4. Install these Jenkins plugins if not already present:
   - Pipeline
   - Git / GitHub
   - JUnit
   - Allure Jenkins Plugin
5. Run the job.

## Easy demo path
If you want to test only smoke and pass percentage first:
- Run the pipeline as-is.
- Keep `RUN_REGRESSION=false`.
- Observe smoke results and pass percentage in console.

If you want to test regression gate:
- Set `RUN_REGRESSION=true`.
- Since smoke passes, regression stage will execute.
- Regression will show one intentional failing test.

## Change threshold
In Jenkins job parameters, change:
- `SMOKE_PASS_THRESHOLD` from `95` to another value.

## Notes
- The Jenkinsfile uses `bat` commands because local Jenkins on Windows is a common setup.
- If your Jenkins agent runs on Linux, replace `bat` with `sh`.
