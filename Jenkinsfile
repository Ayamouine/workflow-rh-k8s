pipeline {
    agent any

    triggers { githubPush() }

    options {
        disableConcurrentBuilds()
        timeout(time: 45, unit: 'MINUTES')
    }

    environment {
        DOCKER_BUILDKIT = '1'
        API_URL = 'http://workflow-rh.local'
    }

    stages {
        stage('Tests backend') {
            steps {
                sh 'docker run --rm --volumes-from jenkins -v m2-cache:/root/.m2 -w "$WORKSPACE/backend" -e SPRING_PROFILES_ACTIVE=test maven:3.9-eclipse-temurin-17 mvn -B test -DreuseForks=false -DreuseForks=false'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'backend/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Tests frontend') {
            steps {
                sh 'docker run --rm --volumes-from jenkins -w "$WORKSPACE/frontend" node:24-alpine sh -c "npm ci && npm test -- --testTimeout=30000"'
            }
        }

        stage('Build et push des images') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub', usernameVariable: 'DH_USER', passwordVariable: 'DH_TOKEN')]) {
                    sh '''
                        echo "$DH_TOKEN" | docker login -u "$DH_USER" --password-stdin
                        docker build -t "$DH_USER/workflow-rh-backend:$BUILD_NUMBER" backend
                        docker build --build-arg VITE_API_BASE_URL="$API_URL" -t "$DH_USER/workflow-rh-frontend:$BUILD_NUMBER" frontend
                        docker push "$DH_USER/workflow-rh-backend:$BUILD_NUMBER"
                        docker push "$DH_USER/workflow-rh-frontend:$BUILD_NUMBER"
                    '''
                }
            }
        }

        stage('Deploiement Kubernetes') {
            steps {
                withCredentials([
                    file(credentialsId: 'kubeconfig', variable: 'KUBECONFIG'),
                    usernamePassword(credentialsId: 'dockerhub', usernameVariable: 'DH_USER', passwordVariable: 'DH_TOKEN')
                ]) {
                    sh '''
                        sed -i "s|image: workflow-rh-backend:[^[:space:]]*|image: $DH_USER/workflow-rh-backend:$BUILD_NUMBER|" k8s/backend.yaml
                        sed -i "s|image: workflow-rh-frontend:[^[:space:]]*|image: $DH_USER/workflow-rh-frontend:$BUILD_NUMBER|" k8s/frontend.yaml
                        kubectl apply -f k8s/namespace.yaml
                        kubectl apply -f k8s/
                        kubectl rollout status deployment/db -n workflow-rh --timeout=300s
                        kubectl rollout status deployment/backend -n workflow-rh --timeout=300s
                        kubectl rollout status deployment/frontend -n workflow-rh --timeout=300s
                    '''
                }
            }
        }
    }

    post {
        always { sh 'docker logout || true' }
    }
}
