package tn.esprit.exchangeservice.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
@Service
public class ExchangeProducer {
    private final RabbitTemplate rabbitTemplate;
    public ExchangeProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }
    public void envoyerNotification(String message) {
        rabbitTemplate.convertAndSend("exchangeQueue", message);
        System.out.println("Notification envoyée à RabbitMQ : " + message);
    }
}
