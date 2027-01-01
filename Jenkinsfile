// Construit et teste la révision courante dans une image Maven.
// node {} donne un workspace distinct à chaque version du JDK.
def testerSurJdk(String version, String image, Map arbres) {
    stage("Tests JDK ${version}") {
        node {
            checkout scm
            // L'arbre Git identifie le contenu exact du code construit
            arbres[version] = sh(script: 'git rev-parse HEAD^{tree}', returnStdout: true).trim()
            docker.image(image).inside {
                try {
                    sh 'java -version && mvn -version'
                    sh 'mvn -B -Dmaven.repo.local="$WORKSPACE/.m2/repository" clean verify'
                } finally {
                    junit testResults: 'target/surefire-reports/TEST-*.xml'
                }
            }
        }
    }
}

pipeline {
    // agent none : aucun exécuteur n'est retenu pendant les tests parallèles ou l'approbation
    agent none

    options {
        skipDefaultCheckout()
        disableConcurrentBuilds()
    }

    parameters {
        choice(name: 'MODE_JDK', choices: ['parallele', 'sequentiel', 'desactive'],
               description: 'Tests JDK 17 et 21 (Docker requis)')
        booleanParam(name: 'SONAR_ACTIF', defaultValue: false,
                     description: 'Cocher quand le serveur SonarQube et son webhook sont configurés')
        string(name: 'PORT_LIVRAISON', defaultValue: '18080', description: 'Port attribué au binôme')
    }

    environment {
        // À remplacer par les deux images fournies par l'encadrant
        IMAGE_JDK17 = 'maven:3.9.9-eclipse-temurin-17'
        IMAGE_JDK21 = 'maven:3.9.9-eclipse-temurin-21'
    }

    stages {
        stage('Tests multi-JDK') {
            when { expression { params.MODE_JDK != 'desactive' } }
            steps {
                script {
                    def arbres = [:]
                    def debut = currentBuild.duration
                    if (params.MODE_JDK == 'sequentiel') {
                        testerSurJdk('17', env.IMAGE_JDK17, arbres)
                        testerSurJdk('21', env.IMAGE_JDK21, arbres)
                    } else {
                        parallel(
                            'JDK 17': { testerSurJdk('17', env.IMAGE_JDK17, arbres) },
                            'JDK 21': { testerSurJdk('21', env.IMAGE_JDK21, arbres) }
                        )
                    }
                    if (arbres['17'] != arbres['21']) {
                        error "Révisions différentes : ${arbres}"
                    }
                    echo "Mode ${params.MODE_JDK} : ${(currentBuild.duration - debut).intdiv(1000)} s"
                }
            }
        }

        stage('Validation') {
            agent any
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

                stage('Archivage du JAR') {
                    steps {
                        sh 'cd target && sha256sum reservations-1.0.0.jar | tee reservations-1.0.0.jar.sha256'
                        archiveArtifacts artifacts: 'target/reservations-1.0.0.jar,target/reservations-1.0.0.jar.sha256',
                                         fingerprint: true
                        stash name: 'livraison',
                              includes: 'target/reservations-1.0.0.jar,target/reservations-1.0.0.jar.sha256,scripts/livraison.sh'
                    }
                }
            }
        }

        stage('Approbation') {
            // beforeInput : la branche est vérifiée avant de poser la question
            when {
                beforeInput true
                branch 'main'
            }
            options {
                timeout(time: 15, unit: 'MINUTES')
            }
            input {
                message 'Livrer le JAR de ce build ?'
                ok 'Approuver'
                submitterParameter 'APPROBATEUR'
            }
            steps {
                echo "Livraison approuvée par ${APPROBATEUR}"
            }
        }

        stage('Livraison locale') {
            when { branch 'main' }
            agent any
            steps {
                deleteDir()
                unstash 'livraison'
                sh 'bash scripts/livraison.sh "$PORT_LIVRAISON"'
            }
        }
    }
}
