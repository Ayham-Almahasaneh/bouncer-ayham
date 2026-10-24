/**
 * Singleton session bean (EJB) that runs the game clock.
 * @Startup makes the container create it when the application is
 * deployed, so the game starts by itself. @Singleton means there is
 * only one game clock for the whole application. It uses the
 * injected BouncerFacade to move every Bouncer once each second and
 * save the new values in the database. It is in the business layer.
 */
package cst8218.alma0260.bouncergame.game;

import cst8218.alma0260.bouncergame.entity.Bouncer;
import cst8218.alma0260.bouncergame.entity.BouncerFacade;
import jakarta.ejb.EJB;
import jakarta.ejb.Singleton;
import jakarta.ejb.LocalBean;
import jakarta.ejb.Schedule;
import jakarta.ejb.Startup;
import java.util.List;

/**
 *
 * @author ayham
 */
@Startup
@Singleton
@LocalBean
public class AdvanceTime {

    @EJB
    private BouncerFacade bouncerFacade;
    private List<Bouncer> bouncers;

   /**
 * Runs automatically every second because of @Schedule. It loads all
 * Bouncers from the database with findAll(), calls timeStep() on each
 * one to move it by one frame, and saves it back with edit().
 */
    
    @Schedule(hour = "*", minute = "*", second = "*", persistent = false)
    public void simulateTimeStep() {
        //update all the Bouncers and save changes to the database
        bouncers = bouncerFacade.findAll();
        for (Bouncer bouncer : bouncers) {
            bouncer.timeStep();
            bouncerFacade.edit(bouncer);
        }
    }

}
