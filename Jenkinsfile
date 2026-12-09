// Declarative pipeline for a Linux Jenkins agent with Java 17, Maven, Docker Compose,
// Python 3, curl, and Chrome/Chromium installed. Jenkins needs the JUnit plugin.
pipeline {
    agent any

    options {
        timestamps()
        timeout(time: 45, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '20'))
        skipDefaultCheckout(true)
    }

    parameters {
        string(
            name: 'TAGS',
            defaultValue: 'not @known-issue',
            description: 'Cucumber tag expression for the UI/API/E2E suite'
        )
    }

    environment {
        BASE_URL = 'http://127.0.0.1:8080/parabank'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Agent preflight') {
            steps {
                sh '''
                    set -eu
                    java -version
                    mvn -version
                    docker compose version
                    python3 --version
                    curl --version
                    if command -v google-chrome >/dev/null 2>&1; then
                        google-chrome --version
                    elif command -v chromium >/dev/null 2>&1; then
                        chromium --version
                    elif command -v chromium-browser >/dev/null 2>&1; then
                        chromium-browser --version
                    else
                        echo "Chrome or Chromium is required on the Jenkins agent."
                        exit 1
                    fi
                '''
            }
        }

        stage('Unit and lifecycle tests') {
            steps {
                // Include tests in both unit/ and utils/ packages.
                sh 'mvn -B -Dtest="unit.*Test,utils.*Test" test'
            }
        }

        stage('Start local ParaBank') {
            steps {
                sh '''
                    set -eu
                    docker compose up -d
                    ready=0
                    for attempt in $(seq 1 60); do
                        if curl -fsS "${BASE_URL}/index.htm" >/dev/null; then
                            ready=1
                            break
                        fi
                        echo "Waiting for local ParaBank (${attempt}/60)"
                        sleep 2
                    done
                    if [ "$ready" -ne 1 ]; then
                        docker compose logs parabank
                        echo "Local ParaBank did not become ready."
                        exit 1
                    fi
                    # Reset demo data when supported by the container image.
                    curl -fsS -X POST "${BASE_URL}/services/bank/initializeDB" >/dev/null || true
                '''
            }
        }

        stage('Karate API tests') {
            steps {
                sh 'mvn -B -Dtest=KarateApiTest -DbaseUrl="${BASE_URL}" test'
            }
        }

        stage('Cucumber UI/API/E2E tests') {
            steps {
                sh 'mvn -B -Dtest=TestRunner -DbaseUrl="${BASE_URL}" "-Dcucumber.filter.tags=${TAGS}" test'
            }
        }

        stage('Test metrics') {
            steps {
                sh '''
                    if [ -f target/cucumber.json ]; then
                        python3 scripts/metrics.py target/cucumber.json | tee target/metrics.md
                    else
                        echo "Cucumber JSON report was not generated."
                        exit 1
                    fi
                '''
            }
        }
    }

    post {
        always {
            // Preserve evidence before stopping the test service.
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
            archiveArtifacts(
                artifacts: 'target/cucumber-report.html,target/cucumber.json,target/metrics.md,target/karate-reports/**',
                allowEmptyArchive: true
            )
            sh 'docker compose down --remove-orphans || true'
        }
    }
}
