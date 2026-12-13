package com.fulfilment.application.monolith.location;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;

public class LocationGatewayTest {

  @Test
  public void testWhenResolveExistingLocationShouldReturn() {
    Location location = new LocationGateway().resolveByIdentifier("ZWOLLE-001");
    assertEquals("ZWOLLE-001", location.identification);
    assertEquals(1, location.maxNumberOfWarehouses);
    assertEquals(40, location.maxCapacity);
  }

  @Test
  public void testWhenResolveMissingLocationShouldReturnNotFound() {
    WebApplicationException exception = assertThrows(WebApplicationException.class,
        () -> new LocationGateway().resolveByIdentifier("MISSING"));
    assertEquals(404, exception.getResponse().getStatus());
  }
}
