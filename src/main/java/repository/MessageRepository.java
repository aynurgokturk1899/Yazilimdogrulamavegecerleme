package repository;

import entity.Message;
import java.util.List;

public interface MessageRepository {
    void create(Message message);
    void edit(Message message);
    void remove(Message message);
    Message find(Object id);
    List<Message> findAll();
    List<Message> findByRecipient(Long recipientId);
}
