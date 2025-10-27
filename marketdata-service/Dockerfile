# syntax=docker/dockerfile:1.6

ARG OTEL_JAVA_AGENT_VERSION=2.5.0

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

RUN --mount=type=cache,target=/root/.m2 mvn -pl marketdata-service -am dependency:go-offline

COPY binance-client-starter/src binance-client-starter/src
COPY marketdata-service/src marketdata-service/src

RUN --mount=type=cache,target=/root/.m2 mvn -pl marketdata-service -am -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

ARG OTEL_JAVA_AGENT_VERSION
ADD https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/download/v${OTEL_JAVA_AGENT_VERSION}/opentelemetry-javaagent.jar /app/opentelemetry-javaagent.jar

COPY --from=build /workspace/marketdata-service/target/marketdata-service-*.jar ./service.jar

EXPOSE 8081

ENV JAVA_OPTS="-javaagent:/app/opentelemetry-javaagent.jar"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/service.jar"]
