# Image du microservice de prêt de matériel.
# Le .jar doit d'abord être généré : mvn clean install
FROM eclipse-temurin:17-jre

# Heure locale : les retards sont détectés à 8 h, les rappels envoyés à 9 h
ENV TZ=Africa/Tunis

EXPOSE 8087

ADD target/pret-materiel-service-0.0.1-SNAPSHOT.jar app.jar

ENTRYPOINT ["java", "-jar", "/app.jar"]
