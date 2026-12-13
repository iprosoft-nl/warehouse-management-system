package com.fulfilment.application.monolith.products;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.core.IsNot.not;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

@QuarkusTest
public class ProductEndpointTest {

  @Test
  public void testCrudProduct() {
    final String path = "product";

    // List all, should have all 3 products the database has initially:
    given()
        .when()
        .get(path)
        .then()
        .statusCode(200)
        .body(containsString("TONSTAD"), containsString("KALLAX"), containsString("BESTÅ"));

    // Delete the TONSTAD:
    given().when().delete(path + "/1").then().statusCode(204);

    // List all, TONSTAD should be missing now:
    given()
        .when()
        .get(path)
        .then()
        .statusCode(200)
        .body(not(containsString("TONSTAD")), containsString("KALLAX"), containsString("BESTÅ"));
  }

  @Test
  public void testProductCreateReadUpdateAndDelete() {
    var product = new Product("Coverage Product");
    product.description = "Created by endpoint test";
    product.price = new BigDecimal("12.50");
    product.stock = 8;

    var created = given().contentType("application/json").body(product).post("product")
        .then().statusCode(201).extract().path("id");

    given().when().get("product/" + created).then().statusCode(200)
        .body("name", equalTo("Coverage Product"));

    var updated = new Product("Updated Coverage Product");
    updated.description = "Updated description";
    updated.price = new BigDecimal("15.00");
    updated.stock = 11;
    given().contentType("application/json").body(updated).put("product/" + created)
        .then().statusCode(200).body("description", equalTo("Updated description"));

    given().when().delete("product/" + created).then().statusCode(204);
  }

  @Test
  public void testProductValidationAndMissingRecords() {
    var productWithId = new Product("Invalid Coverage Product");
    productWithId.id = 99L;
    given().contentType("application/json").body(productWithId).post("product")
        .then().statusCode(422).body("code", equalTo(422));

    var missingName = new Product();
    given().contentType("application/json").body(missingName).put("product/999999")
        .then().statusCode(422).body("code", equalTo(422));

    var named = new Product("Missing Update Product");
    given().contentType("application/json").body(named).put("product/999999")
        .then().statusCode(404).body("code", equalTo(404));

    given().when().get("product/999999").then().statusCode(404).body("code", equalTo(404));
    given().when().delete("product/999999").then().statusCode(404).body("code", equalTo(404));
  }
}
