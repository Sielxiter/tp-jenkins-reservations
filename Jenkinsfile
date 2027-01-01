pipeline {
    agent any

    options {
        skipDefaultCheckout()
    }

    parameters {
        booleanParam(name: 'SONAR_ACTIF', defaultValue: false,
                     description: 'Cocher quand le serveur SonarQube et son webhook sont configurés')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Vérification Maven') {
            steps {
                sh 'mvn -B clean verify'
            }
            post {
                // always : le rapport est publié même si Maven échoue
                always {
                    junit testResults: 'target/surefire-reports/TEST-*.xml'
                }
            }
        }

        stage('Couverture') {
            steps {
                recordCoverage(
                    id: 'jacoco',
                    name: 'Couverture JaCoCo',
                    tools: [[parser: 'JACOCO', pattern: 'target/site/jacoco/jacoco.xml']],
                    // Avec SonarQube, c'est le Quality Gate qui décide
                    qualityGates: params.SONAR_ACTIF ? [] : [[metric: 'LINE', baseline: 'PROJECT', threshold: 40.0, criticality: 'FAILURE']]
                )
                script {
                    // recordCoverage marque le build en échec sans arrêter le pipeline
                    if (currentBuild.currentResult == 'FAILURE') {
                        error 'Couverture des lignes inférieure au seuil de 40 %'
                    }
                }
            }
        }

        stage('Analyse SonarQube') {
            when { expression { params.SONAR_ACTIF } }
            steps {
                // Nom exact déclaré dans Administrer Jenkins > System > SonarQube servers
                withSonarQubeEnv('SonarQube') {
                    sh 'mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:5.0.0.4389:sonar -Dsonar.projectKey=reservations-code212'
                }
            }
        }

        stage('Quality Gate') {
            when { expression { params.SONAR_ACTIF } }
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Livraison de démonstration') {
            steps {
                echo 'Livraison autorisée : toutes les barrières sont passées'
            }
        }
    }
}
