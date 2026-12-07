# Le jar est construit au prealable : ./mvnw clean package -DskipTests (a la racine)
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/discovery-service-1.0.0.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java", "-jar", "app.jar"]
