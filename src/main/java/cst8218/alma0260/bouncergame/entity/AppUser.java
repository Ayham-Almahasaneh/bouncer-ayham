/**
 * Entity for one user account of the application (re-used from Lab 4 and
 * merged into the Bouncer project). Each AppUser is one row of the APPUSER
 * table. The security setup in JakartaRestConfiguration reads this table
 * to log users in:
 *   userid         = login name (unique)
 *   password_entry = salted PBKDF2 hash, never the real password
 *   groupname      = AdmGroup, JSFGroup, APIGroup or OtherGroup
 * The admin JSF pages in /appUser create, edit and delete these rows.
 */
package cst8218.alma0260.bouncergame.entity;

import jakarta.enterprise.inject.spi.CDI;
import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Collections;

// @Entity: JPA maps this class to a table; one object = one row.
// @Table: the table name APPUSER is used by callerQuery/groupsQuery in
//   JakartaRestConfiguration; the unique constraint stops two users from
//   having the same login name.
// @Access(FIELD): JPA reads and writes the fields directly, not the
//   getters. Important, because getPasswordEntry() returns "" on purpose.
@Entity
@Table(name = "APPUSER", uniqueConstraints = @UniqueConstraint(name = "UK_APPUSER_USERID", columnNames = "userid"))
@Access(AccessType.FIELD)
public class AppUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /** The four groups the application knows. The names must match web.xml roles. */
    public static final String ADMIN_GROUP = "AdmGroup";
    public static final String JSF_GROUP = "JSFGroup";
    public static final String API_GROUP = "APIGroup";
    public static final String OTHER_GROUP = "OtherGroup";

    // Primary key. IDENTITY = the database makes the number, so a new user
    // has id null until it is saved.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Login name. Column "userid" is the ? in callerQuery and groupsQuery.
    @NotBlank(message = "Login name is required")
    @Size(max = 100, message = "Login name must be at most 100 characters")
    @Column(name = "userid", nullable = false, length = 100)
    private String userid;

    // Holds the HASH only (column password_entry, read by callerQuery). 512 characters is enough for PBKDF2 output.
    @Size(max = 512)
    @Column(name = "password_entry", nullable = false, length = 512)
    private String passwordEntry;

    // Group = role. Column "groupname" is read by groupsQuery; the value is
    // one of the four constants above.
    @NotBlank(message = "Group is required")
    @Size(max = 100)
    @Column(name = "groupname", nullable = false, length = 100)
    private String groupname;

    /** Empty constructor: JPA needs it to build objects from table rows. */
    public AppUser() {
    }

    /** The database id (primary key). */
    public Long getId() {
        return id;
    }

    /** Sets the id; normally only JPA does this. */
    public void setId(Long id) {
        this.id = id;
    }

    /** The login name. */
    public String getUserid() {
        return userid;
    }

    /** Sets the login name (from the Create/Edit form). */
    public void setUserid(String userid) {
        this.userid = userid;
    }

    /**
     * The JSF password field reads this getter. It returns an empty string
     * on purpose, so the hash is never sent to the browser. JPA does not use
     * this getter: with AccessType.FIELD it reads the field directly.
     */
    public String getPasswordEntry() {
        return "";
    }

    /**
     * Receives the plain password typed in the form, hashes it with
     * Pbkdf2PasswordHash (random salt each time) and stores only the hash.
     * An empty value means "keep the old password" (used by the Edit page).
     */
    public void setPasswordEntry(String password) {
        if (password == null || password.isEmpty()) {
            return;
        }
        Pbkdf2PasswordHash hash = CDI.current().select(Pbkdf2PasswordHash.class).get();
        hash.initialize(Collections.emptyMap());
        char[] chars = password.toCharArray();
        try {
            this.passwordEntry = hash.generate(chars);
        } finally {
            Arrays.fill(chars, '\0'); // wipe the plain password from memory
        }
    }

    /** The group, e.g. AdmGroup. */
    public String getGroupname() {
        return groupname;
    }

    /** Sets the group (from the drop-down list in the form). */
    public void setGroupname(String groupname) {
        this.groupname = groupname;
    }

    /** Hash based on the id, so it agrees with equals(). */
    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }

    /** Two AppUser objects are the same user if they have the same id. */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof AppUser)) {
            return false;
        }
        AppUser other = (AppUser) obj;
        return id != null && id.equals(other.id);
    }

    /** Short text for logs; never shows the password hash. */
    @Override
    public String toString() {
        return "AppUser[id=" + id + "]";
    }
}
