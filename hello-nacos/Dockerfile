# ---------- 第一阶段：构建 ------------------------------------------------
FROM maven:3.8.5-openjdk-17 AS builder
WORKDIR /workspace

# ① 只拷贝父/子 POM，保证依赖层缓存
COPY pom.xml ./
COPY hello-nacos/pom.xml ./hello-nacos/pom.xml
COPY common/pom.xml ./common/pom.xml

# ② 下载依赖（如果 POM 不变，这一层永远复用 ✅）
RUN mvn -B -pl hello-nacos -am dependency:go-offline

# ③ 再拷贝源码；只有源码变才会重新编译
COPY hello-nacos ./hello-nacos

# ④ 编译打包
RUN mvn -B -pl hello-nacos -am clean package -DskipTests

# ---------- 第二阶段：运行 ------------------------------------------------
FROM openjdk:17.0.2-jdk-slim
WORKDIR /app
COPY --from=builder /workspace/hello-nacos/target/hello-nacos-*.jar /app/app.jar
ENTRYPOINT ["sh","-c","exec java $JAVA_OPTS -jar /app/app.jar"]