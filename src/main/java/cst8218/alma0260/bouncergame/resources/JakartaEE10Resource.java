/** Sample REST resource made by NetBeans. Its ping method shows how to
 * build a Response; the assignment used it as an example. It is not
 * part of the game. */

package cst8218.alma0260.bouncergame.resources;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

/**
 *
 * @author 
 */
@Path("jakartaee10")
public class JakartaEE10Resource {
    
    @GET
    public Response ping(){
        return Response
                .ok("ping Jakarta EE")
                .build();
    }
}
