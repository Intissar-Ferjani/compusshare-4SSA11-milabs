package tn.esprit.exchangeservice.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.exchangeservice.dto.MessageResponse;
import tn.esprit.exchangeservice.entity.Message;

@Component
public class MessageMapper {

    public MessageResponse toResponse(Message m) {
        return new MessageResponse(
                m.getId(),
                m.getConversation().getId(),
                m.getSenderId(),
                m.getContent(),
                m.getSentAt()
        );
    }
}
