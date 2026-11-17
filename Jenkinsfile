pipeline {
    agent any
    
    stages {
        stage('TEST') {
            steps {
                echo "Hello, World!"
            }
        }
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh 'sh gradlew clean bootJar --no-daemon'
            }
        }

        stage('Deploy') {
            steps {
                sh 'docker compose -p stz-geo -f docker-compose.yaml up -d --build'
            }
        }
    }
}
