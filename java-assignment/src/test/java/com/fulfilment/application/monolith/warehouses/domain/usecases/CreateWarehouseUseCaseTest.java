package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.ws.rs.WebApplicationException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class CreateWarehouseUseCaseTest {

  @Test
  void createsWarehouseWhenLocationAndCapacityAreValid() {
    var store = new InMemoryWarehouseStore();
    var useCase = new CreateWarehouseUseCase(store, id -> new Location(id, 2, 100));
    var warehouse = warehouse("WH-1", 60, 25);

    useCase.create(warehouse);

    assertEquals(1, store.created.size());
    assertEquals(1L, warehouse.id);
    assertEquals(25, warehouse.stock);
    org.junit.jupiter.api.Assertions.assertNotNull(warehouse.createdAt);
  }

  @Test
  void rejectsDuplicateActiveBusinessUnitCode() {
    var store = new InMemoryWarehouseStore();
    store.created.add(warehouse("WH-1", 40, 10));
    var useCase = new CreateWarehouseUseCase(store, id -> new Location(id, 2, 100));

    var exception = assertThrows(WebApplicationException.class,
        () -> useCase.create(warehouse("WH-1", 40, 10)));

    assertEquals(409, exception.getResponse().getStatus());
  }

  @Test
  void rejectsCapacityAboveLocationMaximum() {
    var store = new InMemoryWarehouseStore();
    var useCase = new CreateWarehouseUseCase(store, id -> new Location(id, 2, 40));

    var exception = assertThrows(WebApplicationException.class,
        () -> useCase.create(warehouse("WH-1", 41, 10)));

    assertEquals(422, exception.getResponse().getStatus());
  }

  @Test
  void rejectsStockThatCannotFitInWarehouse() {
    var store = new InMemoryWarehouseStore();
    var useCase = new CreateWarehouseUseCase(store, id -> new Location(id, 2, 100));

    var exception = assertThrows(WebApplicationException.class,
        () -> useCase.create(warehouse("WH-1", 20, 21)));

    assertEquals(422, exception.getResponse().getStatus());
  }

  private static Warehouse warehouse(String code, int capacity, int stock) {
    var warehouse = new Warehouse();
    warehouse.businessUnitCode = code;
    warehouse.location = "TEST";
    warehouse.capacity = capacity;
    warehouse.stock = stock;
    return warehouse;
  }

  private static class InMemoryWarehouseStore implements WarehouseStore {
    final List<Warehouse> created = new ArrayList<>();

    @Override public List<Warehouse> getAll() { return List.copyOf(created); }
    @Override public void create(Warehouse warehouse) { warehouse.id = (long) created.size() + 1; created.add(warehouse); }
    @Override public void update(Warehouse warehouse) {}
    @Override public void remove(Warehouse warehouse) { created.remove(warehouse); }
    @Override public Warehouse findByBusinessUnitCode(String code) {
      return created.stream().filter(w -> w.businessUnitCode.equals(code) && w.archivedAt == null).findFirst().orElse(null);
    }
    @Override public Warehouse findWarehouseById(Long id) { return created.stream().filter(w -> id.equals(w.id)).findFirst().orElse(null); }
    @Override public long countActiveAtLocation(String location) {
      return created.stream().filter(w -> location.equals(w.location) && w.archivedAt == null).count();
    }
    @Override public int sumActiveCapacityAtLocation(String location) {
      return created.stream().filter(w -> location.equals(w.location) && w.archivedAt == null)
          .mapToInt(w -> w.capacity).sum();
    }
  }
}
