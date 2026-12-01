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
// HOW the user proves who they are: every request carries the header
// "Authorization: Basic base64(user:password)". realmName is only the
// name shown in the browser's login pop-up.
@BasicAuthenticationMechanismDefinition(realmName = "bouncerRealm")
// WHERE the user name and password are checked: in the database.
@DatabaseIdentityStoreDefinition(
        // Same JNDI name as <jta-data-source> in persistence.xml (one database).
        dataSourceLookup = "java:comp/DefaultDataSource",
        // ? = the user name typed. Returns the stored hash. APPUSER, password_entry
        // and userid must match @Table and @Column names in AppUser.
        callerQuery = "select password_entry from APPUSER where userid = ?",
        // Returns the user's group, e.g. AdmGroup. It must match a role name
        // in web.xml, glassfish-web.xml and @RolesAllowed.
        groupsQuery = "select groupname from APPUSER where userid = ?",
        // Same algorithm AppUser.setPasswordEntry uses to make the hash,
        // so GlassFish can verify the typed password against it.
        hashAlgorithm = Pbkdf2PasswordHash.class,
        // Order if there are several identity stores (lower number runs first).
        priority = 10
)
// @Named + @ApplicationScoped: makes this class a CDI bean that is created
// once at start-up, so the container reads the security annotations above.
@Named
@ApplicationScoped
// Base of every REST URL: /bouncer-ayham/resources/...
// Must match <url-pattern>/resources/*</url-pattern> of Rule 3 in web.xml.
@ApplicationPath("resources")
public class JakartaRestConfiguration extends Application {

}
