FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

COPY demo/ ./
RUN sed -i 's/\r$//' gradlew && sh ./gradlew --no-daemon bootJar
RUN mkdir /output && find build/libs -maxdepth 1 -name '*.jar' ! -name '*-plain.jar' -exec cp {} /output/app.jar \; && test -f /output/app.jar

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /output/app.jar ./app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
