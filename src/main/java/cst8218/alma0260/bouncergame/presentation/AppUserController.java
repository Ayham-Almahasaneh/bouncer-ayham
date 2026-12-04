/**
 * Backing bean for the user administration pages in /appUser
 * (re-used from Lab 4). Only AdmGroup can open those pages (web.xml).
 * The pages call #{appUserController...}; this bean keeps the selected
 * user and calls AppUserJpaController to create, edit and delete rows
 * in APPUSER. The password typed in the form is hashed by AppUser.
 */
package cst8218.alma0260.bouncergame.presentation;

import cst8218.alma0260.bouncergame.entity.AppUser;
import cst8218.alma0260.bouncergame.entity.AppUserJpaController;
import jakarta.annotation.Resource;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceUnit;
import jakarta.transaction.UserTransaction;
import java.io.Serializable;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

// @Named("appUserController"): the name the XHTML pages use in EL,
//   e.g. appUserController.items in appUser/List.xhtml.
// @SessionScoped: one bean per logged-in admin, kept between pages, so
//   the selected user survives the redirect. Needs Serializable.
@Named("appUserController")
@SessionScoped
public class AppUserController implements Serializable {

    private static final long serialVersionUID = 1L;
    // Writes errors to the GlassFish server log.
    private static final Logger LOG = Logger.getLogger(AppUserController.class.getName());

    // The container injects its JTA transaction here.
    @Resource
    private UserTransaction utx;

    // Same persistence unit as the Bouncer pages: one database for everything
    @PersistenceUnit(unitName = "my_persistence_unit")
    private EntityManagerFactory emf;

    // The user currently shown on the Create/Edit/View page.
    private AppUser selected;

    /** Makes the data access helper with the injected transaction and factory. */
    private AppUserJpaController jpa() {
        return new AppUserJpaController(utx, emf);
    }

    /** The user shown in the Create/Edit/View form. */
    public AppUser getSelected() {
        if (selected == null) {
            selected = new AppUser();
        }
        return selected;
    }

    /** The group names offered in the drop-down list of the form. */
    public String[] getGroups() {
        return new String[]{AppUser.ADMIN_GROUP, AppUser.JSF_GROUP, AppUser.API_GROUP, AppUser.OTHER_GROUP};
    }

    /** All users for the List page. */
    public List<AppUser> getItems() {
        return jpa().findAppUserEntities();
    }

    /** Clears the selection and goes to the List page. */
    public String prepareList() {
        selected = null;
        return go("List");
    }

    /** Starts with an empty user and goes to the Create page. */
    public String prepareCreate() {
        selected = new AppUser();
        return go("Create");
    }

    /** Reloads the user from the database and opens Edit (List if it was deleted). */
    public String prepareEdit(AppUser user) {
        selected = jpa().findAppUser(user.getId());
        return selected == null ? prepareList() : go("Edit");
    }

    /** Reloads the user from the database and opens View (List if it was deleted). */
    public String prepareView(AppUser user) {
        selected = jpa().findAppUser(user.getId());
        return selected == null ? prepareList() : go("View");
    }

    /** Save button on the Create page. */
    public String create() {
        try {
            jpa().create(getSelected());
            message("User created.");
            return prepareList();
        } catch (Exception ex) {
            return failure(ex);
        }
    }

    /** Save button on the Edit page. */
    public String update() {
        try {
            jpa().edit(getSelected());
            message("User updated.");
            return go("View");
        } catch (Exception ex) {
            return failure(ex);
        }
    }

    /** Delete button on the List page. */
    public String destroy(AppUser user) {
        try {
            jpa().destroy(user.getId());
            message("User deleted.");
            return prepareList();
        } catch (Exception ex) {
            return failure(ex);
        }
    }

    /** Builds the redirect to a page in the /appUser folder. */
    private String go(String page) {
        return "/appUser/" + page + "?faces-redirect=true";
    }

    /** Shows a green message that survives the redirect (flash scope). */
    private void message(String text) {
        FacesContext ctx = FacesContext.getCurrentInstance();
        ctx.addMessage(null, new FacesMessage(text));
        ctx.getExternalContext().getFlash().setKeepMessages(true);
    }

    /** Logs the error and shows a red message; stays on the same page. */
    private String failure(Exception ex) {
        LOG.log(Level.WARNING, "User persistence operation failed", ex);
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Unable to save the change. The login name must be unique; the user may also have been deleted.", null));
        return null;
    }
}
