# Le jar est construit au prealable : ./mvnw clean package -DskipTests (a la racine)
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/config-service-1.0.0.jar app.jar
EXPOSE 9999
ENTRYPOINT ["java", "-jar", "app.jar"]
