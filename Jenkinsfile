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

        stage('Deploy') {
            steps {
                sh 'docker compose -p stz-geo -f compose.yaml up -d --build'
            }
        }
    }
}