/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/J2EE/EJB40/SingletonEjbClass.java to edit this template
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

    @Schedule(hour = "*", minute = "*", second = "*", persistent = false)
    public void simulateTimeStep() {
        //update all the Bouncers and save changes to the database
        bouncers = bouncerFacade.findAll();
        for (Bouncer bouncer : bouncers) {
            bouncer.timeStep();
            bouncerFacade.edit(bouncer);
        }
    }

    // Add business logic below. (Right-click in editor and choose
    // "Insert Code > Add Business Method")
}
