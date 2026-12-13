package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import java.time.LocalDateTime;

@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public CreateWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  @Transactional
  public void create(Warehouse warehouse) {
    validateCommonFields(warehouse);
    if (warehouseStore.findByBusinessUnitCode(warehouse.businessUnitCode) != null) {
      throw new WebApplicationException("An active warehouse already uses business unit code '" + warehouse.businessUnitCode + "'.", 409);
    }
    var location = locationResolver.resolveByIdentifier(warehouse.location);
    if (warehouseStore.countActiveAtLocation(warehouse.location) >= location.maxNumberOfWarehouses) {
      throw new WebApplicationException("The maximum number of active warehouses at location '" + warehouse.location + "' has been reached.", 422);
    }
    if ((long) warehouseStore.sumActiveCapacityAtLocation(warehouse.location) + warehouse.capacity > location.maxCapacity) {
      throw new WebApplicationException("Warehouse capacity exceeds the remaining capacity at location '" + warehouse.location + "'.", 422);
    }
    if (warehouse.stock > warehouse.capacity) {
      throw new WebApplicationException("Warehouse capacity must be at least its stock.", 422);
    }
    warehouse.id = null;
    warehouse.createdAt = LocalDateTime.now();
    warehouse.archivedAt = null;
    warehouseStore.create(warehouse);
  }

  static void validateCommonFields(Warehouse warehouse) {
    if (warehouse == null || warehouse.businessUnitCode == null || warehouse.businessUnitCode.isBlank()) {
      throw new WebApplicationException("Business unit code is required.", 422);
    }
    if (warehouse.location == null || warehouse.location.isBlank()) {
      throw new WebApplicationException("Location is required.", 422);
    }
    if (warehouse.capacity == null || warehouse.capacity <= 0) {
      throw new WebApplicationException("Warehouse capacity must be greater than zero.", 422);
    }
    if (warehouse.stock == null || warehouse.stock < 0) {
      throw new WebApplicationException("Warehouse stock cannot be negative.", 422);
    }
  }
}
