pipeline {
    agent {
        node {
            label 'windows || built-in'
            customWorkspace 'C:/JenkinsWorkspace/ilk-CI-CD'
        }
    }
    options {
        disableConcurrentBuilds()
        timeout(time: 40, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }
    triggers { pollSCM('H/5 * * * *') }
    environment {
        SE_AVOID_STATS = 'true'
        PYTHONDONTWRITEBYTECODE = '1'
    }
    stages {
        stage('Build') {
            steps { bat 'call mvnw.cmd -B -ntp -DskipTests clean package' }
        }
        stage('Unit tests') {
            steps { bat 'call mvnw.cmd -B -ntp "-Dtest=service.*Test" test' }
        }
        stage('Integration tests') {
            steps { bat 'call mvnw.cmd -B -ntp -Dtest=ApplicationTest test' }
        }
        stage('Selenium E2E') {
            steps { bat 'call mvnw.cmd -B -ntp -Dtest=BrowserE2E test' }
        }
        stage('AI agent') {
            steps {
                bat 'python -m venv target\\venv'
                bat 'target\\venv\\Scripts\\python.exe -m pip install -r ci\\requirements.txt'
                bat 'target\\venv\\Scripts\\python.exe ci\\test_agent.py'
                bat 'target\\venv\\Scripts\\python.exe ci\\agent.py target\\demo6.jar'
            }
        }
        stage('Reports') {
            steps {
                bat 'call mvnw.cmd -B -ntp jacoco:report'
                bat 'call mvnw.cmd -B -ntp allure:report'
            }
        }
        stage('Temporary test deployment') {
            when { expression { env.BRANCH_NAME == 'main' || (!env.BRANCH_NAME && env.GIT_BRANCH in ['origin/main', 'main']) } }
            steps {
                bat 'target\\venv\\Scripts\\python.exe ci\\deploy.py target\\demo6.jar'
                archiveArtifacts artifacts: 'target/release/demo6.jar', fingerprint: true
            }
        }
    }
    post {
        always {
            junit testResults: 'target/surefire-reports/TEST-*.xml', allowEmptyResults: true
            archiveArtifacts artifacts: 'target/site/**,target/allure-results/**,target/agent-report.json,target/agent-server.log,target/deployment.log,target/deploy-report.txt', allowEmptyArchive: true
        }
    }
}
