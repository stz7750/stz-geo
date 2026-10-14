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
                sh 'sh gradlew clean test bootJar --no-daemon'
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t "$IMAGE_NAME" .'
            }
        }
    }
}