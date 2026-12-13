package com.fulfilment.application.monolith.products;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;

class ProductErrorMapperTest {

  @Test
  void mapsHttpErrorsAndPreservesStatusAndMessage() {
    var mapper = new ProductResource.ErrorMapper();
    mapper.objectMapper = new ObjectMapper();

    var response = mapper.toResponse(new WebApplicationException("Missing product", 404));
    var body = (ObjectNode) response.getEntity();

    assertEquals(404, response.getStatus());
    assertEquals("jakarta.ws.rs.WebApplicationException", body.get("exceptionType").asText());
    assertEquals(404, body.get("code").asInt());
    assertEquals("Missing product", body.get("error").asText());
  }

  @Test
  void mapsUnexpectedErrorsToServerErrorAndOmitsNullMessages() {
    var mapper = new ProductResource.ErrorMapper();
    mapper.objectMapper = new ObjectMapper();

    var response = mapper.toResponse(new RuntimeException());
    var body = (ObjectNode) response.getEntity();

    assertEquals(500, response.getStatus());
    assertEquals("java.lang.RuntimeException", body.get("exceptionType").asText());
    assertEquals(500, body.get("code").asInt());
    assertFalse(body.has("error"));
  }
}
