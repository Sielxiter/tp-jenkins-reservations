pipeline {
    agent any

    options {
        skipDefaultCheckout()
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
                    qualityGates: [[metric: 'LINE', baseline: 'PROJECT', threshold: 40.0, criticality: 'FAILURE']]
                )
                script {
                    // recordCoverage marque le build en échec sans arrêter le pipeline
                    if (currentBuild.currentResult == 'FAILURE') {
                        error 'Couverture des lignes inférieure au seuil de 40 %'
                    }
                }
            }
        }
    }
}
