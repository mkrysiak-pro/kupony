FROM eclipse-temurin:25-jdk AS build

WORKDIR /workspace

COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
RUN chmod +x ./gradlew

COPY src ./src
RUN ./gradlew bootJar --no-daemon

FROM eclipse-temurin:25-jre

WORKDIR /app

RUN groupadd --system kupony \
    && useradd --system --gid kupony --home-dir /app --shell /usr/sbin/nologin kupony

COPY --from=build /workspace/build/libs/*.jar app.jar

USER kupony

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
