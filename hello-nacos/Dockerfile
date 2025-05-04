FROM maven:3.8.6-openjdk-11 AS builder
WORKDIR /workspace
COPY pom.xml ./
COPY hello-nacos/pom.xml ./
RUN mvn -B -pl hello-nacos -am dependency\:go-offline
COPY hello-nacos/src ./hello-nacos/src
RUN mvn -B -pl hello-nacos -am clean package -DskipTests

FROM openjdk:11-jre-slim
WORKDIR /app
COPY --from=builder /workspace/hello-nacos/target/hello-nacos-*.jar ./app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]