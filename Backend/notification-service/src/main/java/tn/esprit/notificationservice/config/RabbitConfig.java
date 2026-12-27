package tn.esprit.notificationservice.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    // Même exchange que dans les autres services (la déclaration est idempotente)
    public static final String EXCHANGE = "campusshare.events";

    public static final String RK_ALERT_MATCHED = "alert.matched";
    public static final String QUEUE_ALERT_MATCHED = "notification.alert.matched";

    @Bean
    public TopicExchange campusShareExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue alertMatchedQueue() {
        return QueueBuilder.durable(QUEUE_ALERT_MATCHED).build();
    }

    @Bean
    public Binding alertMatchedBinding() {
        return BindingBuilder.bind(alertMatchedQueue()).to(campusShareExchange()).with(RK_ALERT_MATCHED);
    }

    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(objectMapper);
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        // Type déduit du paramètre du listener, pas de l'en-tête du producteur
        typeMapper.setTypePrecedence(DefaultJackson2JavaTypeMapper.TypePrecedence.INFERRED);
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }
}
