package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.ws.rs.WebApplicationException;
import java.util.List;
import org.junit.jupiter.api.Test;

class ArchiveWarehouseUseCaseTest {

  @Test
  void archivesWithoutDeletingTheWarehouse() {
    var store = new Store();
    var warehouse = new Warehouse();
    warehouse.id = 1L;
    var useCase = new ArchiveWarehouseUseCase(store);

    useCase.archive(warehouse);

    assertNotNull(warehouse.archivedAt);
    assertEquals(warehouse, store.updated);
  }

  @Test
  void rejectsRepeatedArchive() {
    var store = new Store();
    var warehouse = new Warehouse();
    warehouse.archivedAt = java.time.LocalDateTime.now();
    var useCase = new ArchiveWarehouseUseCase(store);

    var exception = assertThrows(WebApplicationException.class, () -> useCase.archive(warehouse));

    assertEquals(409, exception.getResponse().getStatus());
  }

  private static class Store implements WarehouseStore {
    Warehouse updated;
    @Override public List<Warehouse> getAll() { return List.of(); }
    @Override public void create(Warehouse warehouse) {}
    @Override public void update(Warehouse warehouse) { updated = warehouse; }
    @Override public void remove(Warehouse warehouse) {}
    @Override public Warehouse findByBusinessUnitCode(String code) { return null; }
    @Override public Warehouse findWarehouseById(Long id) { return null; }
    @Override public long countActiveAtLocation(String location) { return 0; }
    @Override public int sumActiveCapacityAtLocation(String location) { return 0; }
  }
}
