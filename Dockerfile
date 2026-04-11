FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

COPY gradlew .
COPY gradle gradle
COPY settings.gradle.kts .

RUN chmod +x ./gradlew

COPY order-common/build.gradle.kts order-common/
COPY order-processor/build.gradle.kts order-processor/
COPY order-api/build.gradle.kts order-api/

RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew :order-processor:dependencies --no-daemon

COPY order-common order-common
COPY order-processor order-processor
COPY order-api order-api

RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew :order-processor:bootJar --no-daemon

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/order-processor/build/libs/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]