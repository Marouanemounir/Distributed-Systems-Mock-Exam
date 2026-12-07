# Le jar est construit au prealable : ./mvnw clean package -DskipTests (a la racine)
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/inventory-service-1.0.0.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
