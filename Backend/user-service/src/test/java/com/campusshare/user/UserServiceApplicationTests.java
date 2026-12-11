package com.campusshare.user;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Test de démarrage du contexte Spring.
 *
 * La datasource réelle est remplacée par H2 en mémoire pour ce test,
 * ce qui évite d'exiger une connexion PostgreSQL dans l'environnement CI/CD.
 *
 * Pour les tests d'intégration complets (avec PostgreSQL), utiliser un profil
 * dédié ou un conteneur Testcontainers.
 */
@SpringBootTest
@TestPropertySource(properties = {
        // Base de données embarquée H2 — remplace PostgreSQL pour ce test uniquement
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        // Désactive Eureka pour ne pas bloquer le démarrage en l'absence du serveur
        "eureka.client.enabled=false",
        "spring.cloud.discovery.enabled=false",
        // Désactive l'envoi de mail
        "spring.mail.host=localhost",
        "spring.mail.port=3025",
        "spring.mail.username=test@test.com",
        "spring.mail.password=test",
        // JWT fixe pour les tests
        "jwt.secret=TestSecretKeyForJwtThatIsAtLeast256BitsLongXYZ",
        "jwt.expiration=86400000",
        // Désactive le listener RabbitMQ pour les tests sans broker
        "spring.rabbitmq.listener.simple.auto-startup=false"
})
class UserServiceApplicationTests {

    @Test
    void contextLoads() {
        // Vérifie que le contexte Spring démarre sans erreur
    }
}
