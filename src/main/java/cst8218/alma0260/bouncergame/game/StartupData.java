/**
 * Fills the empty database with test data every time the application is
 * deployed (persistence.xml uses drop-and-create, so the tables start
 * empty). @Startup + @Singleton: GlassFish creates it once at deploy time
 * and runs init() before anyone can use the application.
 *
 * Test users (password hashed by AppUser.setPasswordEntry):
 *   admin   / admin123  AdmGroup   : JSF pages + REST + user admin
 *   jsfuser / jsf123    JSFGroup   : JSF Bouncer pages only
 *   apiuser / api123    APIGroup   : REST API only
 *   guest   / guest123  OtherGroup : index page only
 * Test Bouncers: 3 balls so the first GET returns rows.
 */
package cst8218.alma0260.bouncergame.game;

import cst8218.alma0260.bouncergame.entity.AppUser;
import cst8218.alma0260.bouncergame.entity.Bouncer;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

// @Startup: created when the app is deployed, not on first use.
// @Singleton: only one instance, so the data is added only once.
@Startup
@Singleton
public class StartupData {

    // unitName must match <persistence-unit name> in persistence.xml.
    // The container gives the EntityManager and the transaction.
    @PersistenceContext(unitName = "my_persistence_unit")
    private EntityManager em;

    /** Runs once after deploy; adds rows only if the tables are empty. */
    @PostConstruct
    public void init() {
        Long users = em.createQuery("SELECT COUNT(u) FROM AppUser u", Long.class).getSingleResult();
        if (users == 0) {
            addUser("admin", "admin123", AppUser.ADMIN_GROUP);
            addUser("jsfuser", "jsf123", AppUser.JSF_GROUP);
            addUser("apiuser", "api123", AppUser.API_GROUP);
            addUser("guest", "guest123", AppUser.OTHER_GROUP);
        }
        Long bouncers = em.createQuery("SELECT COUNT(b) FROM Bouncer b", Long.class).getSingleResult();
        if (bouncers == 0) {
            addBouncer(100, 50, 40, 0);
            addBouncer(250, 200, 60, 5);
            addBouncer(400, 350, 30, -10);
        }
    }

    /** Saves one test user; the plain password is turned into a hash. */
    private void addUser(String userid, String password, String group) {
        AppUser user = new AppUser();
        user.setUserid(userid);
        user.setPasswordEntry(password); // stores the PBKDF2 hash
        user.setGroupname(group);
        em.persist(user);
    }

    /** Saves one test Bouncer with these values. */
    private void addBouncer(int x, int y, int size, int ySpeed) {
        Bouncer bouncer = new Bouncer();
        bouncer.setX(x);
        bouncer.setY(y);
        bouncer.setSize(size);
        bouncer.setySpeed(ySpeed);
        em.persist(bouncer);
    }
}
