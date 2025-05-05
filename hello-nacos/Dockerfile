# Dockerfile（位于 hello-nacos/Dockerfile）
FROM maven:3.8.6-openjdk-17 AS builder
WORKDIR /workspace

# 只 copy 当前目录下的 pom.xml
COPY pom.xml ./

# 下载依赖
RUN mvn -B dependency:go-offline

# copy 源码目录
COPY src ./src

# 编译打包
RUN mvn -B clean package -DskipTests

FROM openjdk:11-jre-slim
WORKDIR /app
COPY --from=builder /workspace/target/hello-nacos-*.jar ./app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]