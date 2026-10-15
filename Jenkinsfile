pipeline {
    agent any

    options {
        disableConcurrentBuilds()
    }

    parameters {
        string(name: 'NODEJS_TOOL', defaultValue: 'NodeJS22', description: 'Jenkins Tools에 등록된 NodeJS 도구 이름 (Node 22.12+ 및 Corepack 필요)')
        string(name: 'ENV_FILE_CREDENTIALS_ID', defaultValue: '', description: '배포용 VITE_* 값이 들어 있는 Jenkins Secret file 자격증명 ID')
        string(name: 'COMPOSE_PROJECT_NAME', defaultValue: 'stz-atlas', description: '같은 배포에 계속 사용할 Compose 프로젝트 이름')
        string(name: 'APP_PORT', defaultValue: '8080', description: '배포 서버에서 사용할 HTTP 포트')
    }

    stages {
        stage('clean-build') {
            steps {
                sh 'rm -rf -- dist'
            }
        }

        stage('react-build') {
            steps {
                nodejs(nodeJSInstallationName: params.NODEJS_TOOL?.trim() ?: 'NodeJS22') {
                    withCredentials([file(credentialsId: params.ENV_FILE_CREDENTIALS_ID.trim(), variable: 'BUILD_ENV_FILE')]) {
                        sh '''
                            set -e
                            set +x
                            trap 'rm -f .env.production.local' EXIT
                            cp "$BUILD_ENV_FILE" .env.production.local
                            corepack yarn install --immutable
                            corepack yarn build
                        '''
                    }
                }
            }
        }

        stage('docker-deploy') {
            steps {
                sh '''
                    docker compose build frontend
                    docker compose up -d --no-build --wait --wait-timeout 90 frontend
                '''
            }
        }
    }
}
