FROM eclipse-temurin:21-jdk AS build

WORKDIR /build

RUN apt-get update && apt-get install -y maven

COPY updatesystem-backend /build/updatesystem-backend
COPY openapi.yaml /build/openapi.yaml

WORKDIR /build/updatesystem-backend
RUN mvn package -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build \
  /build/updatesystem-backend/updatesystem-backend-service/target/*-runner.jar \
  /app/app.jar

EXPOSE 8080

ENTRYPOINT ["java","-jar","/app/app.jar"]
