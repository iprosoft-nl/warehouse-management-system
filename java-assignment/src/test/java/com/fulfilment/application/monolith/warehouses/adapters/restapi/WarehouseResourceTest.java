package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class WarehouseResourceTest {

  @Test
  void warehouseCanBeCreatedReadAndArchived() {
    var warehouse = "{\"businessUnitCode\":\"COVERAGE-WH\",\"location\":\"AMSTERDAM-001\",\"capacity\":40,\"stock\":10}";
    var id = given().contentType("application/json").body(warehouse).post("warehouse")
        .then().statusCode(200).extract().path("id");

    given().when().get("warehouse").then().statusCode(200);
    given().when().get("warehouse/" + id).then().statusCode(200)
        .body("businessUnitCode", equalTo("COVERAGE-WH"));
    given().when().delete("warehouse/" + id).then().statusCode(204);
    given().when().delete("warehouse/" + id).then().statusCode(409);
  }

  @Test
  void warehouseApiMapsMissingAndMalformedIdsAndRejectsDuplicateCodes() {
    given().when().get("warehouse/invalid").then().statusCode(404);
    given().when().get("warehouse/999999").then().statusCode(404);
    given().when().delete("warehouse/invalid").then().statusCode(404);
    given().when().delete("warehouse/999999").then().statusCode(404);

    var duplicate = "{\"businessUnitCode\":\"MWH.012\",\"location\":\"AMSTERDAM-001\",\"capacity\":40,\"stock\":10}";
    given().contentType("application/json").body(duplicate).post("warehouse").then().statusCode(409);
  }

  @Test
  void warehouseReplacementValidatesPathAndReplacesTheActiveRecord() {
    var mismatch = "{\"businessUnitCode\":\"OTHER\",\"location\":\"AMSTERDAM-001\",\"capacity\":60,\"stock\":5}";
    given().contentType("application/json").body(mismatch)
        .post("warehouse/MWH.012/replacement").then().statusCode(422);

    var replacement = "{\"businessUnitCode\":\"MWH.012\",\"location\":\"AMSTERDAM-001\",\"capacity\":60,\"stock\":5}";
    given().contentType("application/json").body(replacement)
        .post("warehouse/MWH.012/replacement").then().statusCode(200)
        .body("businessUnitCode", equalTo("MWH.012"));

    var missing = "{\"businessUnitCode\":\"MISSING\",\"location\":\"AMSTERDAM-001\",\"capacity\":60,\"stock\":5}";
    given().contentType("application/json").body(missing)
        .post("warehouse/MISSING/replacement").then().statusCode(404);
  }
}
