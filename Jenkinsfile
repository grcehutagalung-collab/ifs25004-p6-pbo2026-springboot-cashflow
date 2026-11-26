pipeline {
    agent any
    tools { jdk 'jdk-25' }
    environment {
        IMAGE = "ifs18000-p6-pbo2026-springboot-cashflow"
    }
    stages {
        stage('Build & Test') {
            steps { sh './mvnw -B clean verify' }   // termasuk Jacoco check 100%
            post { always { junit 'target/surefire-reports/*.xml' } }
        }
        stage('Trivy Scan') {
            steps { sh 'trivy fs --exit-code 0 --severity HIGH,CRITICAL .' }
        }
        stage('Package') {
            steps { sh './mvnw -B -DskipTests clean package -Pproduction' }
        }
        stage('Publish') {
            steps { sh 'docker build -t $IMAGE:${BUILD_NUMBER} .' }
        }
        stage('Deploy') {
            steps { echo 'Deploy sesuai environment kelas (docker run / compose / server)' }
        }
    }
}
