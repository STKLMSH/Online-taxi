pipeline {
    agent any

    options {
        skipDefaultCheckout()
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    triggers {
        pollSCM('H/2 * * * *')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                runMaven '-v'
                runMaven '-B -ntp clean compile'
            }
        }

        stage('Test') {
            steps {
                runMaven '-B -ntp -Dmaven.test.failure.ignore=false test'
            }
            post {
                always {
                    junit testResults: '**/target/surefire-reports/TEST-*.xml', allowEmptyResults: true
                }
            }
        }

        stage('Package') {
            steps {
                runMaven '-B -ntp -DskipTests verify'
            }
            post {
                success {
                    archiveArtifacts artifacts: 'taxi-web/target/taxi.war', fingerprint: true
                    archiveArtifacts artifacts: '**/target/site/jacoco/**'
                    script {
                        ['taxi-core', 'taxi-data'].each { module ->
                            publishHTML(target: [
                                reportDir: "${module}/target/site/jacoco",
                                reportFiles: 'index.html',
                                reportName: "JaCoCo Coverage ${module}",
                                keepAll: true,
                                allowMissing: false,
                                alwaysLinkToLastBuild: true
                            ])
                        }
                    }
                }
            }
        }

        stage('Quality gates') {
            when {
                anyOf {
                    branch 'develop'
                    branch 'main'
                }
            }
            steps {
                echo 'Enforcer, Checkstyle and JaCoCo checks passed during the Maven build.'
            }
        }

        stage('Deploy to local Tomcat') {
            when {
                branch 'main'
            }
            steps {
                script {
                    if (!env.TAXI_DEPLOY_DIR?.trim()) {
                        error('Set TAXI_DEPLOY_DIR to the local Tomcat webapps directory.')
                    }

                    if (isUnix()) {
                        sh '''
                            set -eu
                            stage=$(mktemp "$TAXI_DEPLOY_DIR/.taxi-war.XXXXXXXX")
                            trap 'rm -f -- "$stage"' EXIT
                            cp taxi-web/target/taxi.war "$stage"
                            chmod 644 "$stage"
                            mv -f -- "$stage" "$TAXI_DEPLOY_DIR/taxi.war"
                        '''
                    } else {
                        powershell '''
                            $ErrorActionPreference = 'Stop'
                            $target = Join-Path $env:TAXI_DEPLOY_DIR 'taxi.war'
                            $stage = Join-Path $env:TAXI_DEPLOY_DIR ('.taxi-war-' + [guid]::NewGuid())
                            try {
                                Copy-Item -LiteralPath 'taxi-web/target/taxi.war' -Destination $stage
                                if ([IO.File]::Exists($target)) {
                                    [IO.File]::Replace($stage, $target, [NullString]::Value)
                                } else {
                                    [IO.File]::Move($stage, $target)
                                }
                            } finally {
                                if ([IO.File]::Exists($stage)) {
                                    Remove-Item -LiteralPath $stage
                                }
                            }
                        '''
                    }
                }
            }
        }
    }

    post {
        success {
            echo "Build successful for ${env.BRANCH_NAME}"
        }
        failure {
            echo "Build failed for ${env.BRANCH_NAME}"
        }
    }
}

def runMaven(String args) {
    if (isUnix()) {
        sh "mvn ${args}"
    } else {
        bat "mvn ${args}"
    }
}