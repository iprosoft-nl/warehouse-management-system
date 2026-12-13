package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.ws.rs.WebApplicationException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReplaceWarehouseUseCaseTest {

  @Test
  void archivesOldTechnicalRecordAndCreatesReplacementWithReusedCode() {
    var store = new Store();
    var old = warehouse(1L, "WH-1", 40, 20);
    store.rows.add(old);
    var replacement = warehouse(null, "WH-1", 50, 20);
    var useCase = new ReplaceWarehouseUseCase(store, id -> new Location(id, 1, 100));

    useCase.replace(replacement);

    assertNotNull(old.archivedAt);
    assertEquals("WH-1", replacement.businessUnitCode);
    assertNotEquals(old.id, replacement.id);
    assertEquals(2, store.rows.size());
    assertEquals(old, store.findWarehouseById(1L));
  }

  @Test
  void rejectsReplacementWhenStockDoesNotMatch() {
    var store = new Store();
    store.rows.add(warehouse(1L, "WH-1", 40, 20));
    var useCase = new ReplaceWarehouseUseCase(store, id -> new Location(id, 1, 100));

    var exception = assertThrows(WebApplicationException.class,
        () -> useCase.replace(warehouse(null, "WH-1", 50, 19)));

    assertEquals(422, exception.getResponse().getStatus());
  }

  @Test
  void rejectsReplacementCapacityBelowExistingStock() {
    var store = new Store();
    store.rows.add(warehouse(1L, "WH-1", 40, 20));
    var useCase = new ReplaceWarehouseUseCase(store, id -> new Location(id, 1, 100));

    var exception = assertThrows(WebApplicationException.class,
        () -> useCase.replace(warehouse(null, "WH-1", 19, 20)));

    assertEquals(422, exception.getResponse().getStatus());
  }

  @Test
  void rejectsReplacementWhenNoActiveWarehouseUsesTheCode() {
    var store = new Store();
    var useCase = new ReplaceWarehouseUseCase(store, id -> new Location(id, 1, 100));

    var exception = assertThrows(WebApplicationException.class,
        () -> useCase.replace(warehouse(null, "WH-MISSING", 50, 20)));

    assertEquals(404, exception.getResponse().getStatus());
  }

  @Test
  void rejectsReplacementAtDifferentLocation() {
    var store = new Store();
    store.rows.add(warehouse(1L, "WH-1", 40, 20));
    var replacement = warehouse(null, "WH-1", 50, 20);
    replacement.location = "OTHER";
    var useCase = new ReplaceWarehouseUseCase(store, id -> new Location(id, 1, 100));

    var exception = assertThrows(WebApplicationException.class, () -> useCase.replace(replacement));

    assertEquals(422, exception.getResponse().getStatus());
  }

  @Test
  void rejectsReplacementExceedingLocationCapacity() {
    var store = new Store();
    store.rows.add(warehouse(1L, "WH-1", 40, 20));
    var useCase = new ReplaceWarehouseUseCase(store, id -> new Location(id, 1, 45));

    var exception = assertThrows(WebApplicationException.class,
        () -> useCase.replace(warehouse(null, "WH-1", 50, 20)));

    assertEquals(422, exception.getResponse().getStatus());
  }

  @Test
  void replacementRemainsWithinExistingLocationCapacity() {
    var store = new Store();
    store.rows.add(warehouse(1L, "WH-1", 40, 20));
    var useCase = new ReplaceWarehouseUseCase(store, id -> new Location(id, 1, 50));
    var replacement = warehouse(null, "WH-1", 45, 20);

    useCase.replace(replacement);

    assertEquals(2, store.rows.size());
    assertNotNull(store.rows.get(0).archivedAt);
    assertEquals(45, replacement.capacity);
  }

  private static Warehouse warehouse(Long id, String code, int capacity, int stock) {
    var warehouse = new Warehouse();
    warehouse.id = id;
    warehouse.businessUnitCode = code;
    warehouse.location = "TEST";
    warehouse.capacity = capacity;
    warehouse.stock = stock;
    return warehouse;
  }

  private static class Store implements WarehouseStore {
    final List<Warehouse> rows = new ArrayList<>();
    @Override public List<Warehouse> getAll() { return rows; }
    @Override public void create(Warehouse warehouse) { warehouse.id = 2L; rows.add(warehouse); }
    @Override public void update(Warehouse warehouse) {}
    @Override public void remove(Warehouse warehouse) { rows.remove(warehouse); }
    @Override public Warehouse findByBusinessUnitCode(String code) {
      return rows.stream().filter(w -> w.businessUnitCode.equals(code) && w.archivedAt == null).findFirst().orElse(null);
    }
    @Override public Warehouse findWarehouseById(Long id) { return rows.stream().filter(w -> id.equals(w.id)).findFirst().orElse(null); }
    @Override public long countActiveAtLocation(String location) {
      return rows.stream().filter(w -> location.equals(w.location) && w.archivedAt == null).count();
    }
    @Override public int sumActiveCapacityAtLocation(String location) {
      return rows.stream().filter(w -> location.equals(w.location) && w.archivedAt == null)
          .mapToInt(w -> w.capacity).sum();
    }
  }
}
