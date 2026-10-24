/** Turns on Jakarta REST for this application. @ApplicationPath("resources")
 * makes every REST URL start with /resources. */
package cst8218.alma0260.bouncergame;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Configures Jakarta RESTful Web Services for the application.
 * @author Juneau
 */
@ApplicationPath("resources")
public class JakartaRestConfiguration extends Application {
    
}
