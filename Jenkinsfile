pipeline {
    agent {
        label 'sc-node2'
    }

    parameters {
        booleanParam(name: 'Initial',     defaultValue: true, description: '初始化')
        booleanParam(name: 'Checkout',    defaultValue: true, description: '拉取代码')
        booleanParam(name: 'Build',       defaultValue: true, description: '编译并打包')
        booleanParam(name: 'BuildImage',  defaultValue: true, description: '构建镜像')
        booleanParam(name: 'PushImage',   defaultValue: true, description: '推送镜像')
        booleanParam(name: 'Deploy',      defaultValue: true, description: '部署到 k8s')
    }

    tools {
        jdk 'jdk17'
    }

    environment {
        GIT_REPO        = 'git@gitee.com:cloud-native-impact/servicecomp.git'
        GIT_CREDENTIALS = 'childking-ssh-key'
        DOCKER_CRED     = 'docker-id'
        SERVICE_DIR     = 'hello-nacos'
        REGISTRY_HOST   = 'crpi-4rgy1r2qjbx7pp4s.cn-beijing.personal.cr.aliyuncs.com'
        NAMESPACE       = 'servicecomp'
        REPO            = 'hello-nacos'
        IMAGE           = "${REGISTRY_HOST}/${NAMESPACE}/${REPO}:${env.BUILD_NUMBER}"
    }

    stages {
        stage ('Initialize') {
            steps {
                sh '''
                  echo "=== Current working directory ==="
                  pwd

                  echo
                  echo "=== Check for Maven installation directory ==="
                  if [ -d "/usr/lib/apache-maven-3.6.3" ]; then
                    echo "/usr/lib/apache-maven-3.6.3 exists ✅"
                  else
                    echo "/usr/lib/apache-maven-3.6.3 does NOT exist ❌"
                  fi
                    echo "PATH = ${PATH}"
                    echo "M2_HOME = ${M2_HOME}"
                '''
            }
        }

        stage('Checkout') {
            when { expression { params.Checkout } }
            steps {
                git branch: 'main', url: GIT_REPO, credentialsId: GIT_CREDENTIALS
            }
        }
        stage('Build & Test') {
            when { expression { params.Build } }
            steps {
                dir(SERVICE_DIR) {
                    sh 'mvn -B clean package'      // 单元测试不跳过
                    // smoke test: 启动 10 秒即退出
                    sh '''
                      JAR=$(ls target/*-execute.jar || ls target/*-SNAPSHOT.jar)
                      echo "Running $JAR smoke test"
                      java -jar $JAR --spring.main.web-application-type=NONE &
                      PID=$!
                      sleep 10
                      kill $PID
                    '''
                }
            }
        }

        /* ---------- Build ---------- */
        stage('Build Image') {
            steps {
                sh "docker build -t ${IMAGE} -f ${SERVICE_DIR}/Dockerfile ."
            }
        }

        /* ---------- Push ---------- */
        stage('Push Image') {
            when { expression { params.PushImage } }
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: "${DOCKER_CRED}",     // 使用 DOCKER_CRED 中配置的 docker-id
                        usernameVariable: 'USR',
                        passwordVariable: 'PSW'
                    )
                ]) {
                    sh '''
                        set -e
                        echo "$PSW" | docker login ${REGISTRY_HOST} -u "$USR" --password-stdin
                        docker push ${IMAGE}
                        docker tag  ${IMAGE} ${REGISTRY_HOST}/${NAMESPACE}/${REPO}:latest
                        docker push ${REGISTRY_HOST}/${NAMESPACE}/${REPO}:latest
                    '''
                }
            }
        }

        stage('Deploy to k8s') {
            when { expression { params.Deploy } }
            steps {
                dir('k8s') {
                    sh "kubectl set image deployment/${SERVICE_DIR} ${SERVICE_DIR}=${IMAGE} -n default"
                }
            }
        }
    }

    post {
        success {
            echo "✅ ${SERVICE_DIR} 构建 & 部署成功: ${IMAGE}"
        }
        failure {
            echo "❌ 流水线执行失败，请检查日志"
        }
    }
}