pipeline {
    /* ------------- 基础配置 ------------- */
    agent { label 'sc-node2' }

    parameters {
        booleanParam(name: 'Initial',     defaultValue: true, description: '初始化')
        booleanParam(name: 'Checkout',    defaultValue: true, description: '拉取代码')
        booleanParam(name: 'Build',       defaultValue: true, description: '编译并打包')
        booleanParam(name: 'BuildImage',  defaultValue: true, description: '构建镜像')
        booleanParam(name: 'PushImage',   defaultValue: true, description: '推送镜像')
        booleanParam(name: 'Deploy',      defaultValue: true, description: '部署到 k8s')
    }

    tools { jdk 'jdk17' }

    environment {
        /* Git & Docker */
        GIT_REPO        = 'git@gitee.com:cloud-native-impact/servicecomp.git'
        GIT_CREDENTIALS = 'childking-ssh-key'
        DOCKER_CRED     = 'docker-id'

        /* 项目 & 镜像 */
        SERVICE_DIR   = 'hello-nacos'
        REGISTRY_HOST = 'crpi-4rgy1r2qjbx7pp4s.cn-beijing.personal.cr.aliyuncs.com'
        NAMESPACE     = 'servicecomp'
        REPO          = 'hello-nacos'
        IMAGE         = "${REGISTRY_HOST}/${NAMESPACE}/${REPO}:${env.BUILD_NUMBER}"
    }

    /* ------------- 阶段 ------------- */
    stages {

        stage('Initialize') {
            when { expression { params.Initial } }
            steps {
                sh '''
                  echo "===== 初始化环境 ====="
                  java -version
                  mvn -v
                '''
            }
        }

        stage('Checkout') {
            when { expression { params.Checkout } }
            steps {
                git branch: 'main', url: GIT_REPO, credentialsId: GIT_CREDENTIALS
            }
        }

        stage('Build & Smoke Test') {
            when { expression { params.Build } }
            steps {
                dir(SERVICE_DIR) {
                    /* 1. 编译 + 单元测试 */
                    sh 'mvn -B clean package'

                    /* 2. 烟雾测试（10 秒内不崩溃即通过） */
                    sh '''
                      set -euxo pipefail
                      JAR=$(ls target/hello-nacos-*.jar | head -n1)
                      echo "[SMOKE] 运行 $JAR"
                      (java -jar "$JAR" --spring.main.web-application-type=NONE >smoke.log 2>&1) &
                      PID=$!
                      sleep 10
                      if ! ps -p $PID >/dev/null; then
                        echo "[SMOKE] ❌ Jar 在 10 秒内退出，日志如下："
                        cat smoke.log
                        exit 1
                      fi
                      kill $PID
                      echo "[SMOKE] ✅ 通过"
                    '''
                }
            }
        }

        stage('Build Image') {
            when { expression { params.BuildImage } }
            steps {
                echo "🔨 构建镜像 ${IMAGE}"
                sh "docker build -t ${IMAGE} -f ${SERVICE_DIR}/Dockerfile ."
            }
        }

        stage('Push Image') {
            when { expression { params.PushImage } }
            steps {
                withCredentials([usernamePassword(credentialsId: DOCKER_CRED,
                                                  usernameVariable: 'USR',
                                                  passwordVariable: 'PSW')]) {
                    sh '''
                      set -euxo pipefail
                      echo "$PSW" | docker login ${REGISTRY_HOST} -u "$USR" --password-stdin

                      # 推送带 build 号的镜像
                      docker push ${IMAGE}

                      # 同步一个 latest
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
                    sh '''
                      set -euxo pipefail
                      # 若 Deployment 首次不存在则创建
                      if ! kubectl get deploy ${SERVICE_DIR} -n default >/dev/null 2>&1; then
                        echo "[K8S] 首次部署，apply YAML"
                        kubectl apply -f hello-nacos-deployment.yaml -n default
                      fi
                      # 滚动更新镜像
                      kubectl set image deployment/${SERVICE_DIR} \
                        ${SERVICE_DIR}=${IMAGE} -n default
                      kubectl rollout status deployment/${SERVICE_DIR} -n default
                    '''
                }
            }
        }
    }

    /* ------------- 结束状态 ------------- */
    post {
        success { echo "✅ ${SERVICE_DIR} 构建 & 部署成功 → ${IMAGE}" }
        failure { echo "❌ 流水线执行失败，请查看日志" }
    }
}