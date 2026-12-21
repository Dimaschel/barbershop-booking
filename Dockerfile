FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM build AS tests
CMD ["mvn", "-B", "test"]

FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app
COPY --from=build /app/target/barbershop-booking-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
