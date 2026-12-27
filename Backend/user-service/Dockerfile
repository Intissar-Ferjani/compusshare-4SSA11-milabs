# Java 17, comme le projet
FROM eclipse-temurin:17-jre

# Port du service dans le conteneur
EXPOSE 8081

# Fichier créé par "mvnw clean install"
ADD target/user-service-0.0.1-SNAPSHOT.jar user-service.jar

ENTRYPOINT ["java", "-jar", "user-service.jar"]
