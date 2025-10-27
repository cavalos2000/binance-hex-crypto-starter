# syntax=docker/dockerfile:1.6

FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml .
COPY binance-client-starter/pom.xml binance-client-starter/pom.xml
COPY api-gateway/pom.xml api-gateway/pom.xml
COPY eureka-service/pom.xml eureka-service/pom.xml
COPY marketdata-service/pom.xml marketdata-service/pom.xml
COPY order-service/pom.xml order-service/pom.xml
COPY account-service/pom.xml account-service/pom.xml
COPY ai-assistant-service/pom.xml ai-assistant-service/pom.xml
COPY observability/pom.xml observability/pom.xml

RUN --mount=type=cache,target=/root/.m2 mvn -pl eureka-service -am dependency:go-offline

COPY eureka-service/src eureka-service/src

RUN --mount=type=cache,target=/root/.m2 mvn -pl eureka-service -am -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /workspace/eureka-service/target/eureka-service-*.jar ./service.jar

EXPOSE 8761

ENV JAVA_OPTS=""

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/service.jar"]
