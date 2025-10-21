package com.example;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FruitResource {

    private static final List<Fruit> fruits = new CopyOnWriteArrayList<>(
            Arrays.asList(
                    new Fruit("apple", "red"),
                    new Fruit("banana", "yellow"),
                    new Fruit("cherry", "red"),
                    new Fruit("orange", "orange"),
                    new Fruit("pineapple", "brown"),
                    new Fruit("strawberry", "red"),
                    new Fruit("watermelon", "green")));

    // Public endpoint (no token required)
    @GET
    @Path("/")
    public List<Fruit> listPublic() {
        return fruits;
    }

    // Protected endpoint: needs JWT with "user" role
    @GET
    @RolesAllowed("user")
    @Path("/secure")
    public List<Fruit> listSecure() {
        return fruits;
    }

    // Add fruit (needs "admin" role)
    @POST
    @RolesAllowed("admin")
    public Fruit add(Fruit fruit) {
        fruits.add(fruit);
        return fruit;
    }

    // Delete fruit (needs "admin" role)
    @DELETE
    @Path("/{name}")
    @RolesAllowed("admin")
    public void delete(@PathParam("name") String name) {
        fruits.removeIf(f -> f.name.equalsIgnoreCase(name));
    }
}
