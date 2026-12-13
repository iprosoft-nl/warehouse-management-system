package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class WarehouseRepository implements WarehouseStore, PanacheRepository<DbWarehouse> {

  @Override
  public List<Warehouse> getAll() {
    return this.list("archivedAt is null").stream().map(DbWarehouse::toWarehouse).toList();
  }

  @Override
  public void create(Warehouse warehouse) {
    var entity = DbWarehouse.fromWarehouse(warehouse);
    entity.id = null;
    persist(entity);
    warehouse.id = entity.id;
  }

  @Override
  public void update(Warehouse warehouse) {
    if (warehouse.id == null) {
      throw new IllegalArgumentException("Warehouse technical id is required for update.");
    }
    var entity = findById(warehouse.id);
    if (entity == null) {
      throw new jakarta.ws.rs.WebApplicationException("Warehouse with id '" + warehouse.id + "' does not exist.", 404);
    }
    entity.businessUnitCode = warehouse.businessUnitCode;
    entity.location = warehouse.location;
    entity.capacity = warehouse.capacity;
    entity.stock = warehouse.stock;
    entity.createdAt = warehouse.createdAt;
    entity.archivedAt = warehouse.archivedAt;
  }

  @Override
  public void remove(Warehouse warehouse) {
    if (warehouse.id != null) {
      deleteById(warehouse.id);
    }
  }

  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    return find("businessUnitCode = ?1 and archivedAt is null", buCode).firstResultOptional()
        .map(DbWarehouse::toWarehouse).orElse(null);
  }

  @Override
  public Warehouse findWarehouseById(Long id) {
    var entity = findById(id);
    return entity == null ? null : entity.toWarehouse();
  }

  @Override
  public long countActiveAtLocation(String location) {
    return count("location = ?1 and archivedAt is null", location);
  }

  @Override
  public int sumActiveCapacityAtLocation(String location) {
    return list("location = ?1 and archivedAt is null", location).stream()
        .map(entity -> entity.capacity == null ? 0 : entity.capacity).mapToInt(Integer::intValue).sum();
  }
}
