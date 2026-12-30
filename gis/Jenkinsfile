pipeline {
    agent any

    options {
        disableConcurrentBuilds()
    }

    stages {
        stage('Build') {
            steps {
                sh 'sh gradlew clean bootJar --no-daemon'
            }
        }

        stage('Deploy') {
            steps {
                sh '''
                    docker compose -p stz-geo -f docker-compose.yaml build --pull
                    docker compose -p stz-geo -f docker-compose.yaml up -d --no-build --wait --wait-timeout 120
                '''
            }
        }
    }

    post {
        success {
            sh 'docker image prune -f'
        }
    }
}