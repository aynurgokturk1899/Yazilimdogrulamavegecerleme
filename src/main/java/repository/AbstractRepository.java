package repository;

import jakarta.persistence.EntityManager;

import jakarta.persistence.criteria.CriteriaQuery;
import java.util.List;

@org.springframework.transaction.annotation.Transactional
public abstract class AbstractRepository<T> {

    private final EntityManager em;

    private final Class<T> entityClass;

    public AbstractRepository(Class<T> entityClass, EntityManager em) {
        this.em = em;
        this.entityClass = entityClass;
    }

    protected EntityManager getEntityManager() {
        return em;
    }

    public void create(T entity) {
        getEntityManager().persist(entity);
    }

    public void edit(T entity) {
        getEntityManager().merge(entity);
    }

    public void remove(T entity) {
        getEntityManager().remove(getEntityManager().merge(entity));
    }

    public T find(Object id) {
        return getEntityManager().find(entityClass, id);
    }

    public List<T> findAll() {
        CriteriaQuery cq = getEntityManager().getCriteriaBuilder().createQuery();
        cq.select(cq.from(entityClass));
        return getEntityManager().createQuery(cq).getResultList();
    }
}
