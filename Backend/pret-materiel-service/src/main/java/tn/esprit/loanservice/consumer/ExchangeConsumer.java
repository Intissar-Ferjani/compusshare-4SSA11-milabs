package tn.esprit.loanservice.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.loanservice.config.RabbitMQConfig;

@Service
public class ExchangeConsumer {
    @RabbitListener(queues = RabbitMQConfig.EXCHANGE_QUEUE)
    public void recevoirNotification(String message) {
        System.out.println("===========================");
        System.out.println(" NOUVELLE NOTIFICATION ");
        System.out.println("===========================");
        System.out.println(message);
        System.out.println("===========================");
    }
}