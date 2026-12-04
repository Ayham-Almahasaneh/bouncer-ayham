/**
 * Data access class for AppUser rows (re-used from Lab 4). The JSF
 * controller AppUserController creates one with the UserTransaction and
 * EntityManagerFactory that the container injects. Every write runs
 * inside a transaction (begin, work, commit, or rollback on error).
 */
package cst8218.alma0260.bouncergame.entity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Status;
import jakarta.transaction.UserTransaction;
import java.util.List;

public class AppUserJpaController {

    // utx: the container's transaction (begin/commit/rollback).
    // emf: makes EntityManagers for my_persistence_unit.
    // Both are injected into AppUserController and passed in here.
    private final UserTransaction utx;
    private final EntityManagerFactory emf;

    /** Keeps the transaction and the factory that the controller gives us. */
    public AppUserJpaController(UserTransaction utx, EntityManagerFactory emf) {
        this.utx = utx;
        this.emf = emf;
    }

    /** A new EntityManager for each call; the caller must close it. */
    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    /** One unit of work done with an EntityManager inside a transaction. */
    private interface Work {
        void run(EntityManager em) throws Exception;
    }

    /** Runs the work in a JTA transaction; rolls back if anything fails. */
    private void transact(Work work) throws Exception {
        EntityManager em = null;
        try {
            utx.begin();
            em = getEntityManager();
            em.joinTransaction();
            work.run(em);
            utx.commit();
        } catch (Exception ex) {
            try {
                int status = utx.getStatus();
                if (status == Status.STATUS_ACTIVE || status == Status.STATUS_MARKED_ROLLBACK) {
                    utx.rollback();
                }
            } catch (Exception rollback) {
                ex.addSuppressed(rollback);
            }
            throw ex;
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    /** Saves a new user. A new user must not have an id yet. */
    public void create(AppUser user) throws Exception {
        if (user.getId() != null) {
            throw new IllegalArgumentException("A new user cannot have an ID.");
        }
        transact(em -> em.persist(user));
    }

    /** Saves the changes of an existing user. */
    public void edit(AppUser user) throws Exception {
        transact(em -> {
            if (user.getId() == null || em.find(AppUser.class, user.getId()) == null) {
                throw new EntityNotFoundException("This user no longer exists.");
            }
            em.merge(user);
        });
    }

    /** Deletes the user that has this id. */
    public void destroy(Long id) throws Exception {
        transact(em -> {
            AppUser user = em.find(AppUser.class, id);
            if (user == null) {
                throw new EntityNotFoundException("This user no longer exists.");
            }
            em.remove(user);
        });
    }

    /** Reads one user by id (null if not found). Read only: no transaction. */
    public AppUser findAppUser(Long id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(AppUser.class, id);
        } finally {
            em.close();
        }
    }

    /** Reads all users, ordered by id, for the List page. */
    public List<AppUser> findAppUserEntities() {
        EntityManager em = getEntityManager();
        try {
            return em.createQuery("SELECT u FROM AppUser u ORDER BY u.id", AppUser.class).getResultList();
        } finally {
            em.close();
        }
    }
}
