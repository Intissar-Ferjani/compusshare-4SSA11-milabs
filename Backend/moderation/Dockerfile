FROM eclipse-temurin:17
EXPOSE 8088
ENV SPRING_PROFILES_ACTIVE=h2
ADD target/CampusShare-0.0.1-SNAPSHOT.jar moderation.jar
ENTRYPOINT ["java", "-jar", "moderation.jar"]
