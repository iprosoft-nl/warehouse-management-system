package com.fulfilment.application.monolith.stores;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class StoreEndpointTest {

  @Test
  void storeCanBeCreatedReadUpdatedPatchedAndDeleted() {
    var id = given().contentType("application/json")
        .body("{\"name\":\"Coverage Store\",\"quantityProductsInStock\":12}")
        .post("store").then().statusCode(201).extract().path("id");

    given().when().get("store").then().statusCode(200);
    given().when().get("store/" + id).then().statusCode(200)
        .body("name", equalTo("Coverage Store"));

    given().contentType("application/json")
        .body("{\"name\":\"Updated Coverage Store\",\"quantityProductsInStock\":18}")
        .put("store/" + id).then().statusCode(200)
        .body("quantityProductsInStock", equalTo(18));

    given().contentType("application/json")
        .body("{\"name\":\"Patched Coverage Store\",\"quantityProductsInStock\":25}")
        .patch("store/" + id).then().statusCode(200)
        .body("name", equalTo("Patched Coverage Store"));

    given().when().delete("store/" + id).then().statusCode(204);
  }

  @Test
  void storeEndpointsReturnErrorsForInvalidAndMissingRecords() {
    given().contentType("application/json").body("{\"id\":99,\"name\":\"Invalid\"}")
        .post("store").then().statusCode(422).body("code", equalTo(422));

    given().contentType("application/json").body("{}").put("store/999999")
        .then().statusCode(422).body("code", equalTo(422));
    given().contentType("application/json").body("{}").patch("store/999999")
        .then().statusCode(422).body("code", equalTo(422));
    given().contentType("application/json").body("{\"name\":\"Missing\"}")
        .put("store/999999").then().statusCode(404).body("code", equalTo(404));
    given().contentType("application/json").body("{\"name\":\"Missing\"}")
        .patch("store/999999").then().statusCode(404).body("code", equalTo(404));
    given().when().get("store/999999").then().statusCode(404).body("code", equalTo(404));
    given().when().delete("store/999999").then().statusCode(404).body("code", equalTo(404));
  }
}
