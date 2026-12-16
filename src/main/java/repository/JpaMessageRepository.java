package repository;

import entity.Message;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import java.util.List;

@Repository
@Transactional
public class JpaMessageRepository extends AbstractRepository<Message> implements MessageRepository {

    @Override
    protected EntityManager getEntityManager() {
        return super.getEntityManager();
    }

    public JpaMessageRepository(EntityManager entityManager) {
        super(Message.class, entityManager);
    }

    @Override
    public List<Message> findByRecipient(Long recipientId) {
        return getEntityManager().createQuery(
                        "SELECT m FROM Message m WHERE m.recipient.id = :recipientId ORDER BY m.sentAt DESC",
                        Message.class)
                .setParameter("recipientId", recipientId)
                .getResultList();
    }
}
