package com.fulfilment.application.monolith.warehouses.adapters.database;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class DbWarehouseTest {

  @Test
  void mapsEveryFieldBetweenDatabaseAndDomainModels() {
    var createdAt = LocalDateTime.of(2025, 1, 2, 3, 4);
    var archivedAt = LocalDateTime.of(2025, 2, 3, 4, 5);
    var domain = new Warehouse();
    domain.id = 42L;
    domain.businessUnitCode = "WH-42";
    domain.location = "AMSTERDAM-001";
    domain.capacity = 80;
    domain.stock = 35;
    domain.createdAt = createdAt;
    domain.archivedAt = archivedAt;

    var entity = DbWarehouse.fromWarehouse(domain);
    var mapped = entity.toWarehouse();

    assertEquals(domain.id, mapped.id);
    assertEquals(domain.businessUnitCode, mapped.businessUnitCode);
    assertEquals(domain.location, mapped.location);
    assertEquals(domain.capacity, mapped.capacity);
    assertEquals(domain.stock, mapped.stock);
    assertEquals(createdAt, mapped.createdAt);
    assertEquals(archivedAt, mapped.archivedAt);
  }
}
