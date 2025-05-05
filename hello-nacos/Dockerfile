FROM maven:3.8.5-openjdk-17 AS builder
WORKDIR /workspace

# 1) 复制整个项目根（包括父 POM + 子模块目录）
COPY pom.xml ./
COPY hello-nacos ./hello-nacos

# 2) 离线下载依赖（包括父 POM 管理的版本）
RUN mvn -B dependency:go-offline -pl hello-nacos -am

# 3) 打包
RUN mvn -B clean package -pl hello-nacos -am -DskipTests

FROM openjdk:17.0.2-jdk-slim
WORKDIR /app
COPY --from=builder /workspace/hello-nacos/target/hello-nacos-*.jar ./app.jar
ENTRYPOINT ["java","-jar","app.jar"]