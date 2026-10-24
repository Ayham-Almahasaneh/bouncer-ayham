/**
 * Generic base class that holds the common CRUD methods (create,
 * edit, remove, find, findAll, findRange, count) for any entity
 * type T. It is abstract because it does not have its own
 * EntityManager: each subclass, like BouncerFacade, gives it one
 * through getEntityManager() and tells it which entity class to use.
 */

package cst8218.alma0260.bouncergame.entity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.util.List;

/** Persistence operations shared by generated-style REST facades. */
public abstract class AbstractFacade<T> {
    private final Class<T> entityClass;
    protected AbstractFacade(Class<T> entityClass) { this.entityClass = entityClass; }
    protected abstract EntityManager getEntityManager();
    public void create(T entity) { getEntityManager().persist(entity); }
    public void edit(T entity) { getEntityManager().merge(entity); }
    public void remove(T entity) { getEntityManager().remove(getEntityManager().merge(entity)); }
    public T find(Object id) { return getEntityManager().find(entityClass, id); }
    private CriteriaQuery<T> allQuery() {
        CriteriaQuery<T> q = getEntityManager().getCriteriaBuilder().createQuery(entityClass);
        Root<T> row = q.from(entityClass);
        q.select(row).orderBy(getEntityManager().getCriteriaBuilder().asc(row.get("id")));
        return q;
    }
    public List<T> findAll() { return getEntityManager().createQuery(allQuery()).getResultList(); }
    public List<T> findRange(int[] range) {
        return getEntityManager().createQuery(allQuery()).setFirstResult(range[0])
                .setMaxResults(range[1] - range[0] + 1).getResultList();
    }
    public int count() {
        CriteriaQuery<Long> q = getEntityManager().getCriteriaBuilder().createQuery(Long.class);
        q.select(getEntityManager().getCriteriaBuilder().count(q.from(entityClass)));
        return Math.toIntExact(getEntityManager().createQuery(q).getSingleResult());
    }
}
