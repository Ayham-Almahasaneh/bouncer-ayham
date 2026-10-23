/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cst8218.alma0260.bouncergame.service;

import cst8218.alma0260.bouncergame.entity.Bouncer;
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
 *
 * @author ayham
 */
@Stateless
@Path("cst8218.alma0260.bouncergame.entity.bouncer")
public class BouncerFacadeREST extends AbstractFacade<Bouncer> {

    @PersistenceContext(unitName = "my_persistence_unit")
    private EntityManager em;

    public BouncerFacadeREST() {
        super(Bouncer.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    // Different name because the inherited create method returns void.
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

        // bad request 40o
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

    // No @Path here, so this method handles PUT on the root resource 
    @PUT
    @Produces({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    @Consumes({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    public Response putRoot() {
        return Response.status(Response.Status.METHOD_NOT_ALLOWED).build();
    }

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

    @GET
    @Override
    @Produces({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    public List<Bouncer> findAll() {
        return super.findAll();
    }

    @GET
    @Path("{from}/{to}")
    @Produces({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    public List<Bouncer> findRange(@PathParam("from") Integer from, @PathParam("to") Integer to) {
        return super.findRange(new int[]{from, to});
    }

    @GET
    @Path("count")
    @Produces(MediaType.TEXT_PLAIN)
    public String countREST() {
        return String.valueOf(super.count());
    }

}
