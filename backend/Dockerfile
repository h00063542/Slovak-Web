# Backend Dockerfile - 分层缓存优化
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# 第一步：只复制 pom.xml 并下载依赖（只有 pom.xml 变化时才重新执行）
COPY pom.xml .
RUN mvn dependency:resolve -B

# 第二步：复制源代码并构建（只有源代码变化时才重新执行）
COPY src ./src
RUN mvn clean package -DskipTests -B

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
