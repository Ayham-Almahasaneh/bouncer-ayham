/**
 * Turns on Jakarta REST for the application and, since Assignment 2,
 * holds the security setup for the whole application.
 *
 * 1. @ApplicationPath("resources") makes every REST URL start with
 *    /resources (same as Assignment 1).
 * 2. @BasicAuthenticationMechanismDefinition: the browser, Postman, React
 *    and the Swing client send the user name and password in the
 *    "Authorization: Basic ..." header of each request.
 * 3. @DatabaseIdentityStoreDefinition: GlassFish checks that user name and
 *    password against the APPUSER table (the same table the admin pages
 *    manage). callerQuery returns the stored PBKDF2 hash for the user;
 *    groupsQuery returns the user's group (AdmGroup, JSFGroup, APIGroup...).
 *    The group becomes the role used by the rules in web.xml.
 *
 * Why this class? The annotations must be on a CDI bean that the
 * container finds at start-up. This class is always loaded and is
 * @ApplicationScoped, so it is a good single place for them.
 */
package cst8218.alma0260.bouncergame;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;
import jakarta.security.enterprise.authentication.mechanism.http.BasicAuthenticationMechanismDefinition;
import jakarta.security.enterprise.identitystore.DatabaseIdentityStoreDefinition;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/*
 * FORM AUTHENTICATION (tested, then switched back, as the spec asks).
 * Same code as the Week 9 Security lecture, slides 36-37.
 *
 * To try it:
 *   1. Put // before @BasicAuthenticationMechanismDefinition below.
 *   2. Remove the * at the start of the 4 lines below so they become code.
 *   3. Add these 2 imports:
 *        import jakarta.security.enterprise.authentication.mechanism.http.FormAuthenticationMechanismDefinition;
 *        import jakarta.security.enterprise.authentication.mechanism.http.LoginToContinue;
 *   4. Clean and Build, Run, open /bouncer-ayham/faces/bouncer/bouncer/List.xhtml
 *      -> GlassFish shows login.xhtml; jsfuser/jsf123 -> the list,
 *         wrong password -> login-error.xhtml.
 *   5. Undo steps 1-3 (back to Basic), because Postman, React and the
 *      Swing client send the "Authorization: Basic" header and do not
 *      work with a login form.
 *
 * Note: the pages start with /faces/ because JSF pages only work through
 * the FacesServlet (mapped to /faces/* in web.xml). Without /faces/ the
 * browser would get the raw .xhtml file and the form would not render.
 *
 * @FormAuthenticationMechanismDefinition(
 *         loginToContinue = @LoginToContinue(
 *                 loginPage = "/faces/login.xhtml",
 *                 errorPage = "/faces/login-error.xhtml"))
 */
@BasicAuthenticationMechanismDefinition(realmName = "bouncerRealm")
@DatabaseIdentityStoreDefinition(
        dataSourceLookup = "java:comp/DefaultDataSource",
        callerQuery = "select password_entry from APPUSER where userid = ?",
        groupsQuery = "select groupname from APPUSER where userid = ?",
        hashAlgorithm = Pbkdf2PasswordHash.class,
        priority = 10
)
@Named
@ApplicationScoped
@ApplicationPath("resources")
public class JakartaRestConfiguration extends Application {

}
