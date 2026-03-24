package com.smartgrocery.service;

import com.smartgrocery.dto.request.MessageRequest;
import com.smartgrocery.entity.Message;
import com.smartgrocery.entity.User;
import com.smartgrocery.repository.MessageRepository;
import com.smartgrocery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    public List<Message> getInbox(Long userId) {
        return messageRepository.findByReceiverIdOrderBySentAtDesc(userId);
    }

    public List<Message> getSent(Long userId) {
        return messageRepository.findBySenderIdOrderBySentAtDesc(userId);
    }

    @Transactional
    public Message sendMessage(User sender, MessageRequest request) {
        User receiver = userRepository.findById(request.getReceiverId())
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        Message message = Message.builder()
                .sender(sender)
                .receiver(receiver)
                .subject(request.getSubject())
                .body(request.getBody())
                .refType(request.getRefType())
                .refId(request.getRefId())
                .read(false)
                .build();

        return messageRepository.save(message);
    }

    @Transactional
    public Message markAsRead(Long messageId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));
        message.setRead(true);
        return messageRepository.save(message);
    }

    public long countUnread(Long userId) {
        return messageRepository.countByReceiverIdAndReadFalse(userId);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        messageRepository.markAllAsReadByReceiverId(userId);
    }
}
