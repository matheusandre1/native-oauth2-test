package io.example;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

@Path("/test")
public class TestResource {
    @GET
    public Response hello() {
        return Response.ok("Test").build();
    }
}
