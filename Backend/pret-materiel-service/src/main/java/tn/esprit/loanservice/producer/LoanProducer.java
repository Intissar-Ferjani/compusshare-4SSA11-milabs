package tn.esprit.loanservice.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
@Service
public class LoanProducer {
    private final RabbitTemplate rabbitTemplate;
    public LoanProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }
    public void envoyerNotification(String message) {
        rabbitTemplate.convertAndSend("LOANQueue", message);
        System.out.println("Notification envoyée à RabbitMQ : " + message);
    }
}