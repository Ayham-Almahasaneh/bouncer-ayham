/**
 * Stateless session bean (EJB) that gives CRUD operations for
 * Bouncer entities. It extends AbstractFacade and passes it
 * Bouncer.class, so all the create, edit, remove, find and count
 * methods work on Bouncers. The container injects the
 * EntityManager for my_persistence_unit, which connects it to the
 * database, and manages the transactions. AdvanceTime uses it to
 * load and save the Bouncers every second.
 */
package cst8218.alma0260.bouncergame.entity;

import jakarta.ejb.Stateless;
import jakarta.ejb.LocalBean;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 *
 * @author ayham
 */
@Stateless
@LocalBean
public class BouncerFacade extends AbstractFacade<Bouncer> {

    @PersistenceContext(unitName = "my_persistence_unit")
    private EntityManager em;

    public BouncerFacade() {
        super(Bouncer.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    // Add business logic below. (Right-click in editor and choose
    // "Insert Code > Add Business Method")
}
