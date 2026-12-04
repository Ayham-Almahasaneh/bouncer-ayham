/**
 * The RESTful API for Bouncers. It is a stateless EJB in the business
 * layer that clients (like Postman) call directly with HTTP, without the
 * JSF pages. Its root URL is
 * /resources/cst8218.alma0260.bouncergame.entity.bouncer and it reads
 * and sends Bouncers as JSON or XML. It extends AbstractFacade, so it
 * can create, read, update and delete Bouncers in the database, and
 * every method returns a suitable HTTP status code.
 */
package cst8218.alma0260.bouncergame.service;

import cst8218.alma0260.bouncergame.entity.Bouncer;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.validation.Valid;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;

/**
 * SECURITY (Assignment 2, from the Week 9 Security lecture, slides 30-33):
 * The annotation @RolesAllowed({"APIGroup", "AdmGroup"}) protects every method of this
 * EJB at the business layer. This is a second lock behind web.xml:
 *   - web.xml checks the URL /resources/* (outer door),
 *   - RolesAllowed checks the Java method itself (inner door), so even
 *     code that reaches this EJB without the URL cannot use it.
 * Concrete results (tested in Postman):
 *   apiuser/api123 (APIGroup)  -> 200
 *   admin/admin123 (AdmGroup)  -> 200
 *   jsfuser/jsf123 (JSFGroup)  -> 403 Forbidden
 *   no login                   -> 401 Unauthorized
 * The names must match exactly the role names in web.xml and
 * glassfish-web.xml (same spelling, same capital letters).
 *
 * @author ayham
 */
// @Stateless: an EJB; the container gives each call a transaction.
// @RolesAllowed: only these roles may call ANY method (else 403).
// @Path: URL after /resources, so the root is
//   /bouncer-ayham/resources/cst8218.alma0260.bouncergame.entity.bouncer
@Stateless
@RolesAllowed({"APIGroup", "AdmGroup"})
@Path("cst8218.alma0260.bouncergame.entity.bouncer")
public class BouncerFacadeREST extends AbstractFacade<Bouncer> {

    // unitName must match <persistence-unit name> in persistence.xml.
    @PersistenceContext(unitName = "my_persistence_unit")
    private EntityManager em;

    /** Tells AbstractFacade that this facade works with Bouncer objects. */
    public BouncerFacadeREST() {
        super(Bouncer.class);
    }

    /** Gives AbstractFacade the injected EntityManager. */
    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    /**
     * POST on the root: creates a new Bouncer from the request body. The body
     * must not have an id, because the database makes it; if it has one, or if
     * a value is out of range, the answer is 400 Bad Request. If size is
     * missing it gets INITIAL_SIZE. On success it returns 201 Created with the
     * new Bouncer (with its new id) in the body and its URL in the Location
     * header.
     */
    @POST
    @Consumes({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    @Produces({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    public Response createPost(@Valid Bouncer entity, @Context UriInfo uriInfo) {
        if (entity == null || entity.getId() != null) {
            throw new BadRequestException("POST needs a Bouncer without an id");
        }
        if (entity.getSize() == null) {
            entity.setSize(Bouncer.INITIAL_SIZE);
        }
        super.create(entity);
        em.flush(); // Ensure the generated id exists before constructing Location.
        URI location = uriInfo.getAbsolutePathBuilder().path(entity.getId().toString()).build();
        return Response.created(location).entity(entity).build();
    }

    /**
     * PUT on /{id}: replaces the whole Bouncer that has this id. 404 Not Found
     * if no Bouncer has this id. 400 Bad Request if the body has a different
     * id, or a value is out of range. Fields that are not sent do not keep
     * their old value; they get a default (size = INITIAL_SIZE, x, y and ySpeed
     * = 0). Returns 200 OK with the saved Bouncer.
     */
    @PUT
    @Produces({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    @Path("{id}")
    @Consumes({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    public Response edit(@PathParam("id") Long id, @Valid Bouncer entity) {

        if (super.find(id) == null) {

            return Response.status(Response.Status.NOT_FOUND).build();
        }

        if (entity.getId() != null && !entity.getId().equals(id)) {
            throw new BadRequestException("The id in the body must match the id in the URL");
        }
        entity.setId(id);

        if (entity.getX() == null) {
            entity.setX(0);
        }
        if (entity.getY() == null) {
            entity.setY(0);
        }
        if (entity.getySpeed() == null) {
            entity.setySpeed(0);
        }
        if (entity.getSize() == null) {
            entity.setSize(Bouncer.INITIAL_SIZE);
        }
        super.edit(entity); // save after test the value
        return Response.ok(entity).build();
    }

    /**
     * PATCH on /{id}: changes only the fields that are sent (not null) and
     * keeps the old values of all the other fields. 404 if the id is not in the
     * database, 400 if the body id does not match the URL id or a value is out
     * of range. Returns 200 OK with the updated Bouncer.
     */
    @PATCH
    @Produces({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    @Path("{id}")
    @Consumes({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    public Response patch(@PathParam("id") Long id, @Valid Bouncer entity) {
        Bouncer existing = super.find(id);
        if (existing == null) {
            // No Bouncer with this id: 404 Not Found
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        // Body id differs from URL id: 400 Bad Request
        if (entity.getId() != null && !entity.getId().equals(id)) {
            throw new BadRequestException("The id in the body must match the id in the URL");
        }

        if (entity.getX() != null) {
            existing.setX(entity.getX());
        }
        if (entity.getY() != null) {
            existing.setY(entity.getY());
        }
        if (entity.getSize() != null) {
            existing.setSize(entity.getSize());
        }
        if (entity.getySpeed() != null) {
            existing.setySpeed(entity.getySpeed());
        }
        // to edit parent
        super.edit(existing);
        return Response.ok(existing).build();
    }

    /**
     * PUT on the root resource is not allowed. Replacing the whole Bouncer
     * table in one request is not safe, so this method always returns 405
     * Method Not Allowed.
     */
    @PUT
    @Produces({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    @Consumes({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    public Response putRoot() {
        return Response.status(Response.Status.METHOD_NOT_ALLOWED).build();
    }

    /**
     * DELETE on /{id}: deletes the Bouncer with this id and returns 204 No
     * Content, because the delete worked and there is nothing left to send
     * back. Returns 404 Not Found if no Bouncer has this id.
     */
    @DELETE
    @Path("{id}")
    public Response remove(@PathParam("id") Long id) {
        Bouncer existing = super.find(id);
        if (existing == null) {
            // No Bouncer with this id: 404 Not Found
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        super.remove(existing);
        return Response.noContent().build();
    }

    /**
     * GET on /{id}: returns the one Bouncer that has this id as JSON or XML
     * with 200 OK, or 404 Not Found if there is no Bouncer with this id.
     */
    @GET
    @Path("{id}")
    @Produces({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    public Response find(@PathParam("id") Long id) {
        Bouncer existing = super.find(id);
        if (existing == null) {
            // No Bouncer with this id: 404 Not Found
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(existing).build();
    }

    /**
     * GET on the root resource: returns all the Bouncers in the database as a
     * list in JSON or XML, with 200 OK.
     */
    @GET
    @Override
    @Produces({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    public List<Bouncer> findAll() {
        return super.findAll();
    }

    /**
     * GET on /{from}/{to}: returns a page of Bouncers, from row number {from}
     * to row number {to} in the list (not by id). The server answers 200 OK
     * with the list as JSON or XML.
     */
    @GET
    @Path("{from}/{to}")
    @Produces({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    public List<Bouncer> findRange(@PathParam("from") Integer from, @PathParam("to") Integer to) {
        return super.findRange(new int[]{from, to});
    }

    /**
     * GET on /count: returns how many Bouncers are in the database, as plain
     * text with 200 OK. This is the resource the specification asks for to
     * count the sprites.
     */
    @GET
    @Path("count")
    @Produces(MediaType.TEXT_PLAIN)
    public String countREST() {
        return String.valueOf(super.count());
    }

}
