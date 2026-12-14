# Stage 1: Build discovery-server (and any reactor dependencies) using Maven & Java 21
FROM maven:3.9-eclipse-temurin-21-alpine AS builder
WORKDIR /app

# Copy parent and module POMs so Maven validates the full multi-module reactor
COPY pom.xml ./
COPY api-gateway/pom.xml api-gateway/pom.xml
COPY common-lib/pom.xml common-lib/pom.xml
COPY comparison-service/pom.xml comparison-service/pom.xml
COPY discovery-server/pom.xml discovery-server/pom.xml
COPY notification-service/pom.xml notification-service/pom.xml
COPY price-history-service/pom.xml price-history-service/pom.xml
COPY product-service/pom.xml product-service/pom.xml
COPY recommendation-service/pom.xml recommendation-service/pom.xml
COPY retailer-service/pom.xml retailer-service/pom.xml
COPY user-service/pom.xml user-service/pom.xml

# Copy Discovery Server source only (discovery-server has no internal reactor code dependencies)
COPY discovery-server/src discovery-server/src

RUN mvn -B -pl discovery-server -am -DskipTests clean package

# Stage 2: Minimal Java 21 runtime image
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=builder /app/discovery-server/target/discovery-server-1.0.0.jar /app/discovery-server.jar

ENV PORT=8761
EXPOSE 8761

# Bind to 0.0.0.0 and dynamic Render PORT while staying safely within 512MB Free Tier RAM
ENTRYPOINT ["sh", "-c", "exec java ${JAVA_OPTS:--Xms128m -Xmx256m -XX:MaxMetaspaceSize=110m} -XX:+ExitOnOutOfMemoryError -Djava.security.egd=file:/dev/./urandom -Dserver.address=0.0.0.0 -Dserver.port=${PORT:-8761} -jar /app/discovery-server.jar"]
