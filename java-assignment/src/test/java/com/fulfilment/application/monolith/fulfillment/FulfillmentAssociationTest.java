package com.fulfilment.application.monolith.fulfillment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static io.restassured.RestAssured.given;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;

@QuarkusTest
class FulfillmentAssociationTest {

  @Inject EntityManager entityManager;
  @Inject FulfillmentAssociationService associationService;

  @Test
  @TestTransaction
  void enforcesAssociationLimitsAcrossProductsStoresAndWarehouses() {
    var products = new Product[6];
    for (int i = 0; i < products.length; i++) {
      products[i] = new Product("Fulfillment Product " + i);
      entityManager.persist(products[i]);
    }
    var store = new Store("Fulfillment Limit Store");
    var secondStore = new Store("Fulfillment Warehouse Store");
    entityManager.persist(store);
    entityManager.persist(secondStore);
    var warehouses = new DbWarehouse[5];
    for (int i = 0; i < warehouses.length; i++) {
      warehouses[i] = new DbWarehouse();
      warehouses[i].businessUnitCode = "FULFILLMENT-WH-" + i;
      warehouses[i].location = "TEST";
      warehouses[i].capacity = 100;
      warehouses[i].stock = 0;
      entityManager.persist(warehouses[i]);
    }
    entityManager.flush();

    var first = associate(products[0], store, warehouses[0]);
    var second = associate(products[0], store, warehouses[1]);
    assertNotNull(first.id());
    assertNotNull(second.id());
    assertStatus(422, () -> associate(products[0], store, warehouses[2]));
    assertStatus(409, () -> associate(products[0], store, warehouses[0]));

    associate(products[1], store, warehouses[2]);
    assertStatus(422, () -> associate(products[1], store, warehouses[3]));
    assertEquals(3, associationService.listForStore(store.id).size());

    for (int i = 0; i < 5; i++) {
      associate(products[i], secondStore, warehouses[4]);
    }
    assertStatus(422, () -> associate(products[5], secondStore, warehouses[4]));

    var archivedWarehouse = new DbWarehouse();
    archivedWarehouse.businessUnitCode = "FULFILLMENT-WH-ARCHIVED";
    archivedWarehouse.location = "TEST";
    archivedWarehouse.capacity = 100;
    archivedWarehouse.stock = 0;
    archivedWarehouse.archivedAt = java.time.LocalDateTime.now();
    entityManager.persist(archivedWarehouse);
    entityManager.flush();
    assertStatus(409, () -> associate(products[5], secondStore, archivedWarehouse));
    assertStatus(422, () -> associationService.associate(null));
    assertStatus(404, () -> associationService.associate(
        new FulfillmentAssociationRequest(products[0].id, 999999L, warehouses[0].id)));
  }

  @Test
  void exposesCreateAndListEndpointsAndReportsMissingReferences() {
    var request = new FulfillmentAssociationRequest(2L, 1L, 1L);
    var associationId = given().contentType("application/json").body(request)
        .post("fulfillment-associations").then().statusCode(201).extract().path("id");

    given().when().get("fulfillment-associations/store/1").then().statusCode(200)
        .body("size()", org.hamcrest.Matchers.equalTo(1));
    given().contentType("application/json").body(request)
        .post("fulfillment-associations").then().statusCode(409);
    given().when().get("fulfillment-associations/store/999999").then().statusCode(404);
    given().contentType("application/json")
        .body(new FulfillmentAssociationRequest(999999L, 1L, 1L))
        .post("fulfillment-associations").then().statusCode(404);
    given().when().delete("fulfillment-associations/" + associationId).then().statusCode(204);
    given().when().delete("fulfillment-associations/" + associationId).then().statusCode(404);
  }

  private FulfillmentAssociationResponse associate(Product product, Store store, DbWarehouse warehouse) {
    return associationService.associate(
        new FulfillmentAssociationRequest(product.id, store.id, warehouse.id));
  }

  private void assertStatus(int status, Runnable action) {
    var exception = assertThrows(WebApplicationException.class, action::run);
    assertEquals(status, exception.getResponse().getStatus());
  }
}
