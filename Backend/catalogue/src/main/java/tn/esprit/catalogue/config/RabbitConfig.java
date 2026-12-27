package tn.esprit.catalogue.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    // Exchange partagé par tous les microservices Campus Share
    public static final String EXCHANGE = "campusshare.events";

    // Routing keys PRODUITES par Catalogue
    public static final String RK_LISTING_CREATED = "listing.created";
    public static final String RK_ALERT_MATCHED   = "alert.matched";

    // Routing keys CONSOMMÉES par Catalogue (produites par Prêt de matériel)
    public static final String RK_LOAN_STARTED  = "loan.started";
    public static final String RK_LOAN_RETURNED = "loan.returned";

    public static final String QUEUE_LOAN_STARTED  = "catalogue.loan.started";
    public static final String QUEUE_LOAN_RETURNED = "catalogue.loan.returned";

    @Bean
    public TopicExchange campusShareExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue loanStartedQueue() {
        return QueueBuilder.durable(QUEUE_LOAN_STARTED).build();
    }

    @Bean
    public Queue loanReturnedQueue() {
        return QueueBuilder.durable(QUEUE_LOAN_RETURNED).build();
    }

    @Bean
    public Binding loanStartedBinding() {
        return BindingBuilder.bind(loanStartedQueue()).to(campusShareExchange()).with(RK_LOAN_STARTED);
    }

    @Bean
    public Binding loanReturnedBinding() {
        return BindingBuilder.bind(loanReturnedQueue()).to(campusShareExchange()).with(RK_LOAN_RETURNED);
    }

    /** JSON au lieu de la sérialisation Java : lisible et compatible entre services. */
    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(objectMapper);
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        // Le type est déduit du paramètre de la méthode @RabbitListener,
        // pas de l'en-tête __TypeId__ (qui contient le nom de classe du producteur).
        typeMapper.setTypePrecedence(DefaultJackson2JavaTypeMapper.TypePrecedence.INFERRED);
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }
}
