/*
 * Part B - Manan Patla
 * Purpose: This session-scoped bean manages language selection and localization for the application.
 * Assignment 2 - CST8218
 */

   /**
packages being used 
     */
package cst8218.alma0260.bouncergame.presentation;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.Locale;
   /**
     Starts a new session
     */
@Named("localeBean")
@SessionScoped
public class LocaleBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private Locale locale;


    /**
     Initializes the session
     */
    @PostConstruct
    public void init() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        if (ctx.getViewRoot() != null) {
            locale = ctx.getViewRoot().getLocale();
        } else {
            locale = ctx.getApplication().getViewHandler().calculateLocale(ctx);
        }
    }
     
         /**
     returns the current locale
     */
    public Locale getLocale() {
        return locale;
    }

   /**
     returns the Language selected english or french
     */    public String getLanguage() {
        return locale.getLanguage();
    }

   /**
     updates the selected language and applies it to the application 
     */
    public void setLanguage(String language) {
        locale = Locale.forLanguageTag(language);
        FacesContext.getCurrentInstance().getViewRoot().setLocale(locale);
    }
}