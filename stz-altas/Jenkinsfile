pipeline {
    agent any

    options {
        disableConcurrentBuilds()
    }

    parameters {
        string(name: 'NODEJS_TOOL', defaultValue: 'NodeJS22', description: 'Jenkins Tools에 등록된 NodeJS 도구 이름 (Node 22.12+ 및 Corepack 필요)')
        string(name: 'COMPOSE_PROJECT_NAME', defaultValue: 'stz-atlas', description: '같은 배포에 계속 사용할 Compose 프로젝트 이름')
        string(name: 'APP_PORT', defaultValue: '2361', description: '배포 서버에서 사용할 HTTP 포트')
    }

    environment {
        VITE_BASE_API = 'https://stz-nas.myqnapcloud.com/gis/api'
        VITE_BASE_MAP = 'https://xdworld.vworld.kr/2d/Base/service/{z}/{x}/{y}.png'
        VITE_BASE_SATELITE_MAP = 'https://xdworld.vworld.kr/2d/Satellite/service/{z}/{x}/{y}.jpeg'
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
                    sh '''
                        corepack yarn install --immutable
                        corepack yarn build
                    '''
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
    post {
        success {
            sh 'docker image prune -f'
        }
    }
}
