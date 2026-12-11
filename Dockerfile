# ---------- 1-ci mərhələ: build ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Əvvəlcə yalnız Gradle faylları: asılılıqlar ayrıca layer-də keşlənsin
COPY gradlew .
COPY gradle gradle
COPY build.gradle settings.gradle ./
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew && ./gradlew dependencies --no-daemon > /dev/null

COPY src src
RUN ./gradlew bootJar -x test --no-daemon

# ---------- 2-ci mərhələ: runtime ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
