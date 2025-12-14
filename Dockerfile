FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

COPY . .
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew
RUN ./gradlew bootJar


FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/build/libs/*.jar qms.jar
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "qms.jar"]
