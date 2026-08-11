package it.ioeluncinetto.psrv.cart;

import it.ioeluncinetto.psrv.cart.dto.AddItemRequest;
import it.ioeluncinetto.psrv.cart.dto.CartDto;
import it.ioeluncinetto.psrv.cart.dto.CreateCartResponseDto;
import it.ioeluncinetto.psrv.cart.dto.UpdateQuantityRequest;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Risorse tecniche e EP04-EP07 (Solution Design, capitolo 3.5).
 * Il carrello non contiene dati personali: la protezione è il solo possesso del cartId.
 */
@Path("/api/v1/carts")
@Produces(MediaType.APPLICATION_JSON)
public class CartResource {

    @Inject
    CartService cartService;

    @POST
    public Response create() {
        CreateCartResponseDto body = cartService.createCart();
        return Response.status(Response.Status.CREATED)
                .entity(body)
                .header("Cache-Control", "no-store")
                .build();
    }

    @GET
    @Path("/{cartId}")
    public Response get(@PathParam("cartId") String cartId) {
        CartDto body = cartService.getCart(cartId);
        return Response.ok(body).header("Cache-Control", "no-store").build();
    }

    @POST
    @Path("/{cartId}/items")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response addItem(@PathParam("cartId") String cartId, @Valid AddItemRequest request) {
        CartDto body = cartService.addItem(cartId, request.sku(), request.quantity());
        return Response.ok(body).header("Cache-Control", "no-store").build();
    }

    @PUT
    @Path("/{cartId}/items/{sku}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateItem(
            @PathParam("cartId") String cartId,
            @PathParam("sku") String sku,
            @Valid UpdateQuantityRequest request) {
        CartDto body = cartService.updateItem(cartId, sku, request.quantity());
        return Response.ok(body).header("Cache-Control", "no-store").build();
    }

    @DELETE
    @Path("/{cartId}/items/{sku}")
    public Response removeItem(@PathParam("cartId") String cartId, @PathParam("sku") String sku) {
        CartDto body = cartService.removeItem(cartId, sku);
        return Response.ok(body).header("Cache-Control", "no-store").build();
    }
}
