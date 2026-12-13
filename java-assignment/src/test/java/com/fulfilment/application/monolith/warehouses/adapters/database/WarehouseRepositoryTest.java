package com.fulfilment.application.monolith.warehouses.adapters.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;

@QuarkusTest
class WarehouseRepositoryTest {

  @Inject WarehouseRepository repository;

  @Test
  @TestTransaction
  void supportsCreateReadSearchAggregateUpdateAndRemoval() {
    var warehouse = warehouse("COVERAGE-WH", "COVERAGE-LOCATION", 20, 7);
    repository.create(warehouse);

    assertNotNull(warehouse.id);
    assertEquals("COVERAGE-WH", repository.findByBusinessUnitCode("COVERAGE-WH").businessUnitCode);
    assertEquals(warehouse.id, repository.findWarehouseById(warehouse.id).id);
    assertEquals(1, repository.countActiveAtLocation("COVERAGE-LOCATION"));
    assertEquals(20, repository.sumActiveCapacityAtLocation("COVERAGE-LOCATION"));
    assertEquals(4, repository.getAll().size());

    warehouse.archivedAt = java.time.LocalDateTime.now();
    repository.update(warehouse);

    assertNull(repository.findByBusinessUnitCode("COVERAGE-WH"));
    assertEquals(0, repository.countActiveAtLocation("COVERAGE-LOCATION"));
    assertEquals(0, repository.sumActiveCapacityAtLocation("COVERAGE-LOCATION"));
    assertEquals(3, repository.getAll().size());

    repository.remove(warehouse);
    assertNull(repository.findWarehouseById(warehouse.id));
    repository.remove(new Warehouse());
  }

  @Test
  @TestTransaction
  void handlesMissingEntitiesAndMissingTechnicalIds() {
    var withoutId = warehouse("NO-ID", "COVERAGE-LOCATION", 1, 0);
    assertThrows(IllegalArgumentException.class, () -> repository.update(withoutId));

    var missing = warehouse("MISSING", "COVERAGE-LOCATION", 1, 0);
    missing.id = 999999L;
    var exception = assertThrows(WebApplicationException.class, () -> repository.update(missing));

    assertEquals(404, exception.getResponse().getStatus());
    assertNull(repository.findWarehouseById(999999L));
    assertNull(repository.findByBusinessUnitCode("MISSING"));
  }

  @Test
  @TestTransaction
  void countsNullCapacityAsZero() {
    var warehouse = warehouse("NULL-CAPACITY", "CAPACITY-LOCATION", 0, 0);
    warehouse.capacity = null;
    repository.create(warehouse);

    assertEquals(0, repository.sumActiveCapacityAtLocation("CAPACITY-LOCATION"));
  }

  private static Warehouse warehouse(String code, String location, Integer capacity, Integer stock) {
    var warehouse = new Warehouse();
    warehouse.businessUnitCode = code;
    warehouse.location = location;
    warehouse.capacity = capacity;
    warehouse.stock = stock;
    return warehouse;
  }
}
