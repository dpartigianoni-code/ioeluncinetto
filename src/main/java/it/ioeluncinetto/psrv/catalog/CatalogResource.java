package it.ioeluncinetto.psrv.catalog;

import it.ioeluncinetto.psrv.catalog.dto.CatalogSearchResponseDto;
import it.ioeluncinetto.psrv.catalog.dto.ProductDetailDto;
import jakarta.inject.Inject;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Risorse EP01, EP02, EP03 (Solution Design, capitolo 3.3-3.4).
 * Nessuna regola di dominio: traduce richiesta/risposta e delega al Service.
 */
@Path("/api/v1/catalog")
@Produces(MediaType.APPLICATION_JSON)
public class CatalogResource {

    @Inject
    CatalogService catalogService;

    @GET
    @Path("/products")
    public Response search(
            @QueryParam("q") String q,
            @QueryParam("category") String category,
            @QueryParam("sort") String sort,
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("0") int size) {
        CatalogSearchResponseDto body = catalogService.search(q, category, sort, page, size);
        return Response.ok(body)
                .header("Cache-Control", "public, max-age=30")
                .build();
    }

    @GET
    @Path("/products/{sku}")
    public Response detail(@PathParam("sku") String sku) {
        ProductDetailDto body = catalogService.getBySku(sku);
        return Response.ok(body)
                .header("Cache-Control", "public, max-age=30")
                .build();
    }
}
