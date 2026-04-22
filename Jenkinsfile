pipeline {
  agent any

  options {
    timestamps()
    disableConcurrentBuilds()
    buildDiscarder(logRotator(numToKeepStr: '20'))
  }

  parameters {
    choice(name: 'ENV', choices: ['dev', 'staging', 'uat'], description: 'Target environment')
    booleanParam(name: 'RUN_REGRESSION', defaultValue: false, description: 'Run regression manually')
    string(name: 'SMOKE_PASS_THRESHOLD', defaultValue: '95', description: 'Minimum smoke pass percentage required')
    string(name: 'BROWSER', defaultValue: 'chrome-headless', description: 'Browser name')
  }

  triggers {
    githubPush()
  }

  environment {
    SMOKE_XML = 'test-output/testng-results.xml'
    SMOKE_PASS_PERCENT = '0'
    SMOKE_STATUS = 'FAIL'
  }

  stages {
    stage('Checkout') {
      steps {
        checkout scm
      }
    }

    stage('Build & Compile') {
      steps {
        bat 'mvn clean compile -q'
      }
    }

    stage('Smoke Suite') {
      steps {
        script {
          catchError(buildResult: 'SUCCESS', stageResult: 'UNSTABLE') {
            bat "mvn test -DsuiteXmlFile=testng-smoke.xml -Denv=${params.ENV} -Dbrowser=${params.BROWSER}"
          }
        }
      }
      post {
        always {
          junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
          archiveArtifacts artifacts: 'test-output/**, target/surefire-reports/**, target/allure-results/**', allowEmptyArchive: true
        }
      }
    }

    stage('Calculate Smoke Pass %') {
      steps {
        script {
          if (!fileExists(env.SMOKE_XML)) {
            error "Smoke TestNG XML not found at ${env.SMOKE_XML}"
          }

          def xml = new XmlSlurper().parseText(readFile(env.SMOKE_XML))
          int passed = 0
          int failed = 0
          int skipped = 0

          xml.'**'.findAll { node ->
            node.name() == 'test-method' && node.@'is-config'.text() != 'true'
          }.each { method ->
            String status = method.@status.text()
            if (status == 'PASS') {
              passed++
            } else if (status == 'FAIL') {
              failed++
            } else if (status == 'SKIP') {
              skipped++
            }
          }

          int total = passed + failed + skipped
          if (total == 0) {
            error 'No executable test methods found in smoke report'
          }

          BigDecimal passPercent = (passed * 100.0 / total).setScale(2, BigDecimal.ROUND_HALF_UP)
          env.SMOKE_PASS_PERCENT = passPercent.toString()

          if (passPercent >= params.SMOKE_PASS_THRESHOLD.toBigDecimal()) {
            env.SMOKE_STATUS = 'PASS'
          } else {
            env.SMOKE_STATUS = 'FAIL'
            currentBuild.result = 'UNSTABLE'
          }

          echo "Smoke Passed=${passed}, Failed=${failed}, Skipped=${skipped}, Pass %=${env.SMOKE_PASS_PERCENT}, Gate=${env.SMOKE_STATUS}"
        }
      }
    }

    stage('Regression Suite') {
      when {
        allOf {
          expression { env.SMOKE_STATUS == 'PASS' }
          anyOf {
            branch 'release/*'
            expression { params.RUN_REGRESSION == true }
          }
        }
      }
      steps {
        bat "mvn test -DsuiteXmlFile=testng-regression.xml -Denv=${params.ENV} -Dbrowser=${params.BROWSER}"
      }
      post {
        always {
          junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
          archiveArtifacts artifacts: 'test-output/**, target/surefire-reports/**, target/allure-results/**', allowEmptyArchive: true
        }
      }
    }

    stage('Publish Allure Report') {
      steps {
        allure includeProperties: false, results: [[path: 'target/allure-results']]
      }
    }
  }

  post {
    always {
      echo "Final Result: ${currentBuild.currentResult}"
      echo "Smoke Pass %: ${env.SMOKE_PASS_PERCENT}"
      echo "Smoke Gate: ${env.SMOKE_STATUS}"
    }
  }
}
