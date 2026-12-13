package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import java.time.LocalDateTime;
import java.util.Objects;

@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public ReplaceWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  @Transactional
  public void replace(Warehouse newWarehouse) {
    CreateWarehouseUseCase.validateCommonFields(newWarehouse);
    var current = warehouseStore.findByBusinessUnitCode(newWarehouse.businessUnitCode);
    if (current == null) {
      throw new WebApplicationException("Active warehouse with business unit code '" + newWarehouse.businessUnitCode + "' does not exist.", 404);
    }
    if (!current.location.equals(newWarehouse.location)) {
      throw new WebApplicationException("A replacement warehouse must remain at the same location.", 422);
    }
    if (!Objects.equals(current.stock, newWarehouse.stock)) {
      throw new WebApplicationException("Replacement warehouse stock must match the current warehouse stock.", 422);
    }
    if (newWarehouse.capacity < current.stock) {
      throw new WebApplicationException("Replacement capacity cannot accommodate the existing stock.", 422);
    }
    var location = locationResolver.resolveByIdentifier(newWarehouse.location);
    long otherWarehouses = warehouseStore.countActiveAtLocation(newWarehouse.location) - 1;
    int currentCapacity = current.capacity == null ? 0 : current.capacity;
    int otherCapacity = warehouseStore.sumActiveCapacityAtLocation(newWarehouse.location) - currentCapacity;
    if (otherWarehouses + 1 > location.maxNumberOfWarehouses
        || (long) otherCapacity + newWarehouse.capacity > location.maxCapacity) {
      throw new WebApplicationException("Replacement exceeds the warehouse limits for location '" + newWarehouse.location + "'.", 422);
    }

    current.archivedAt = LocalDateTime.now();
    warehouseStore.update(current);
    newWarehouse.id = null;
    newWarehouse.createdAt = LocalDateTime.now();
    newWarehouse.archivedAt = null;
    warehouseStore.create(newWarehouse);
  }
}
