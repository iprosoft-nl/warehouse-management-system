package com.fulfilment.application.monolith.fulfillment;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("fulfillment-associations")
@ApplicationScoped
@Consumes("application/json")
@Produces("application/json")
public class FulfillmentAssociationResource {

  @Inject FulfillmentAssociationService associationService;

  @POST
  public Response associate(FulfillmentAssociationRequest request) {
    return Response.status(Response.Status.CREATED)
        .entity(associationService.associate(request))
        .build();
  }

  @GET
  @Path("store/{storeId}")
  public List<FulfillmentAssociationResponse> listForStore(@PathParam("storeId") Long storeId) {
    return associationService.listForStore(storeId);
  }

  @DELETE
  @Path("{associationId}")
  public Response remove(@PathParam("associationId") Long associationId) {
    associationService.remove(associationId);
    return Response.noContent().build();
  }
}
