# Le jar est construit au prealable : ./mvnw clean package -DskipTests (a la racine)
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/customer-service-1.0.0.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
